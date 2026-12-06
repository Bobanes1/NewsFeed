package com.newsfeed.app.data

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode
import org.jsoup.select.NodeTraversor
import org.jsoup.select.NodeVisitor
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException
import org.xmlpull.v1.XmlPullParserFactory
import java.io.InputStream
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.Locale

/** Einfacher, tolerant arbeitender Parser für RSS 2.0, RSS 1.0 (RDF) und Atom. */
object FeedParser {

    private val IMG_REGEX = Regex("""<img[^>]+src\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private const val MAX_SUMMARY = 400

    private val RFC_PATTERNS = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z",
        "EEE, dd MMM yyyy HH:mm:ss zzz",
        "EEE, d MMM yyyy HH:mm:ss Z",
        "EEE, d MMM yyyy HH:mm:ss zzz",
        "dd MMM yyyy HH:mm:ss Z",
        "EEE, dd MMM yyyy HH:mm Z",
        "EEE, dd MMM yyyy HH:mm:ss",
    )

    fun parse(input: InputStream, source: Source, now: Long = System.currentTimeMillis()): List<Article> {
        // Android liefert den Parser mit, auf dem Desktop kommt er aus kxml2.
        val factory = XmlPullParserFactory.newInstance()
        factory.isNamespaceAware = false
        val parser = factory.newPullParser()
        parser.setInput(input, null)

        val result = ArrayList<Article>()
        try {
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && (parser.name == "item" || parser.name == "entry")) {
                    // Artikel ohne Datum bekommen eine absteigende Fallback-Zeit, damit die Reihenfolge stabil bleibt.
                    val fallback = now - result.size * 1000L
                    readEntry(parser, source, fallback)?.let { result.add(it) }
                }
                event = parser.next()
            }
        } catch (e: XmlPullParserException) {
            // Kaputtes XML mitten im Feed: bereits gelesene Artikel behalten.
            if (result.isEmpty()) throw e
        }
        return result
    }

    private fun readEntry(p: XmlPullParser, source: Source, fallbackDate: Long): Article? {
        val endName = p.name
        var title = ""
        var link = ""
        var guid = ""
        var desc = ""
        var content = ""
        var published = ""
        var updated = ""
        var image: String? = null
        var haveAtomLink = false

        while (true) {
            val ev = p.next()
            if (ev == XmlPullParser.END_DOCUMENT) break
            if (ev == XmlPullParser.END_TAG && p.name == endName) break
            if (ev != XmlPullParser.START_TAG) continue

            when (p.name) {
                "title" -> title = p.readInner()
                "link" -> {
                    val href = p.getAttributeValue(null, "href")
                    val rel = p.getAttributeValue(null, "rel")
                    val type = p.getAttributeValue(null, "type")
                    val text = p.readInner().trim()
                    if (href != null) {
                        if (rel == "enclosure" && type?.startsWith("image") == true) {
                            if (image == null) image = href
                        } else if ((rel == null || rel == "alternate") && !haveAtomLink) {
                            link = href
                            haveAtomLink = true
                        }
                    } else if (text.isNotEmpty() && link.isEmpty()) {
                        link = text
                    }
                }
                "guid", "id" -> guid = p.readInner().trim()
                "description", "summary" -> desc = p.readInner()
                "content:encoded", "content" -> content = p.readInner()
                "pubDate", "published", "dc:date" -> if (published.isEmpty()) published = p.readInner().trim()
                "updated" -> if (updated.isEmpty()) updated = p.readInner().trim()
                "enclosure" -> {
                    val url = p.getAttributeValue(null, "url")
                    val type = p.getAttributeValue(null, "type") ?: ""
                    if (url != null && image == null && (type.startsWith("image") || looksLikeImage(url))) {
                        image = url
                    }
                }
                "media:content", "media:thumbnail" -> {
                    val url = p.getAttributeValue(null, "url")
                    val type = p.getAttributeValue(null, "type")
                    val medium = p.getAttributeValue(null, "medium")
                    val isThumb = p.name == "media:thumbnail"
                    val isImage = isThumb || medium == "image" || type?.startsWith("image") == true ||
                        (type == null && medium == null && url != null && looksLikeImage(url))
                    if (url != null && image == null && isImage) image = url
                }
            }
        }

        if (link.isEmpty() && guid.startsWith("http")) link = guid
        val cleanLink = normalizeUrl(link) ?: return null
        val cleanTitle = htmlToText(title, collapse = true)
        if (cleanTitle.isBlank()) return null

        val imageUrl = normalizeUrl(image) ?: firstImage(content) ?: firstImage(desc)
        val summary = htmlToText(desc.ifBlank { content }, collapse = true).take(MAX_SUMMARY)
        val body = if (content.isNotBlank()) htmlToText(content, collapse = false) else ""
        val date = parseDate(published.ifEmpty { updated }) ?: fallbackDate

        return Article(
            id = cleanLink,
            sourceId = source.id,
            sourceName = source.name,
            title = cleanTitle,
            summary = summary,
            content = body,
            link = cleanLink,
            imageUrl = imageUrl,
            publishedAt = date,
        )
    }

    /** Liest den gesamten Text bis zum schließenden Tag (inkl. verschachtelter Elemente). */
    private fun XmlPullParser.readInner(): String {
        val sb = StringBuilder()
        var depth = 1
        while (depth > 0) {
            when (next()) {
                XmlPullParser.START_TAG -> depth++
                XmlPullParser.END_TAG -> depth--
                XmlPullParser.TEXT, XmlPullParser.CDSECT -> sb.append(text)
                XmlPullParser.END_DOCUMENT -> return sb.toString()
            }
        }
        return sb.toString()
    }

    private fun looksLikeImage(url: String): Boolean {
        val u = url.substringBefore('?').lowercase(Locale.ROOT)
        return u.endsWith(".jpg") || u.endsWith(".jpeg") || u.endsWith(".png") ||
            u.endsWith(".webp") || u.endsWith(".gif")
    }

    private fun firstImage(html: String): String? {
        if (html.isBlank()) return null
        val raw = IMG_REGEX.find(html)?.groupValues?.get(1) ?: return null
        return normalizeUrl(raw.replace("&amp;", "&"))
    }

    private fun normalizeUrl(url: String?): String? {
        val u = url?.trim().orEmpty()
        if (u.isEmpty()) return null
        return when {
            u.startsWith("https://") -> u
            u.startsWith("http://") -> "https://" + u.removePrefix("http://")
            u.startsWith("//") -> "https:$u"
            else -> null
        }
    }

    private val BLOCK_TAGS = setOf(
        "p", "div", "li", "ul", "ol", "h1", "h2", "h3", "h4", "h5", "h6",
        "blockquote", "tr", "section", "article", "figure", "figcaption", "pre", "table",
    )

    /** Wandelt HTML in lesbaren Text um (plattformunabhängig mit jsoup). */
    fun htmlToText(html: String, collapse: Boolean): String {
        if (html.isBlank()) return ""
        val body = Jsoup.parseBodyFragment(html).body()
        body.select("script, style, iframe, noscript").remove()

        var text = if (collapse) {
            body.text()
        } else {
            val sb = StringBuilder()
            NodeTraversor.traverse(object : NodeVisitor {
                override fun head(node: Node, depth: Int) {
                    when {
                        node is TextNode -> sb.append(node.text())
                        node is Element && node.normalName() == "br" -> sb.append('\n')
                        node is Element && node.normalName() in BLOCK_TAGS -> sb.append("\n\n")
                    }
                }

                override fun tail(node: Node, depth: Int) {
                    if (node is Element && node.normalName() in BLOCK_TAGS) sb.append("\n\n")
                }
            }, body)
            sb.toString()
        }
        text = text.replace('\u00A0', ' ')
        text = if (collapse) {
            text.replace(Regex("\\s+"), " ")
        } else {
            text.replace(Regex("[ \\t]+"), " ")
                .replace(Regex(" ?\\n ?"), "\n")
                .replace(Regex("\\n{3,}"), "\n\n")
        }
        return text.trim()
    }

    private fun parseDate(raw: String): Long? {
        val s = raw.trim()
        if (s.isEmpty()) return null
        runCatching { return OffsetDateTime.parse(s).toInstant().toEpochMilli() }
        runCatching { return Instant.parse(s).toEpochMilli() }
        runCatching { return LocalDateTime.parse(s).toInstant(ZoneOffset.UTC).toEpochMilli() }
        for (pattern in RFC_PATTERNS) {
            val parsed = runCatching { SimpleDateFormat(pattern, Locale.ENGLISH).parse(s)?.time }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }
}
