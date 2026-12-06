package com.newsfeed.app.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class FetchResult(
    val articles: List<Article>,
    /** Namen der Quellen, die nicht geladen werden konnten. */
    val failed: List<String>,
)

class NewsRepository(dataDir: File) {

    private val cacheFile = File(dataDir, "articles_cache.json")

    /** Per Autodiscovery gefundene Feed-URLs (Original-URL -> Feed-URL). */
    private val discovered = ConcurrentHashMap<String, String>()

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    /** Lädt alle Feeds parallel (max. 6 gleichzeitig). */
    suspend fun fetchAll(sources: List<Source>): FetchResult = coroutineScope {
        val gate = Semaphore(6)
        val results = sources.map { source ->
            async {
                gate.withPermit {
                    try {
                        source to Result.success<List<Article>>(fetch(source))
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        source to Result.failure<List<Article>>(e)
                    }
                }
            }
        }.awaitAll()

        FetchResult(
            articles = results.flatMap { (_, r) -> r.getOrDefault(emptyList()) },
            failed = results.filter { it.second.isFailure }.map { it.first.name },
        )
    }

    private suspend fun fetch(source: Source): List<Article> = withContext(Dispatchers.IO) {
        val url = discovered[source.feedUrl] ?: source.feedUrl
        val (finalUrl, bytes) = download(url)
        if (!looksLikeHtml(bytes)) return@withContext parse(bytes, source)

        // Webseite statt Feed: verlinkten RSS/Atom-Feed suchen (Autodiscovery).
        val feedUrl = findFeedLink(String(bytes, Charsets.UTF_8), finalUrl)
            ?: throw IOException("Kein Feed gefunden")
        val (_, feedBytes) = download(feedUrl)
        if (looksLikeHtml(feedBytes)) throw IOException("Kein Feed gefunden")
        discovered[source.feedUrl] = feedUrl
        parse(feedBytes, source)
    }

    private fun download(url: String): Pair<HttpUrl, ByteArray> {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Android) NewsFeed/1.0")
            .header("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, text/html;q=0.8, */*;q=0.5")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val body = response.body ?: throw IOException("Leere Antwort")
            return response.request.url to body.bytes()
        }
    }

    private fun parse(bytes: ByteArray, source: Source): List<Article> =
        FeedParser.parse(ByteArrayInputStream(bytes), source)

    internal fun looksLikeHtml(bytes: ByteArray): Boolean {
        val head = String(bytes, 0, minOf(bytes.size, 2048), Charsets.ISO_8859_1).lowercase()
        val isFeed = "<rss" in head || "<feed" in head || "<rdf:rdf" in head
        return !isFeed && ("<html" in head || "<!doctype html" in head)
    }

    internal fun findFeedLink(html: String, base: HttpUrl): String? {
        val candidates = LINK_TAG.findAll(html).map { it.value }.filter { tag ->
            val t = tag.lowercase()
            "alternate" in t && ("application/rss+xml" in t || "application/atom+xml" in t)
        }
        for (tag in candidates) {
            val href = HREF.find(tag)?.groupValues?.get(1)?.replace("&amp;", "&") ?: continue
            val resolved = base.resolve(href) ?: continue
            // Kommentar-Feeds überspringen
            if ("comments" in resolved.encodedPath) continue
            return resolved.newBuilder().scheme("https").build().toString()
        }
        return null
    }

    /** Neue Artikel vorne einsortieren, Duplikate entfernen, pro Quelle begrenzen. */
    fun merge(old: List<Article>, fresh: List<Article>): List<Article> =
        (fresh + old)
            .distinctBy { it.id }
            .groupBy { it.sourceId }
            .flatMap { (_, list) -> list.sortedByDescending { it.publishedAt }.take(MAX_PER_SOURCE) }
            .sortedByDescending { it.publishedAt }

    suspend fun loadCache(): List<Article> = withContext(Dispatchers.IO) {
        if (cacheFile.exists()) parseArticles(runCatching { cacheFile.readText() }.getOrNull()) else emptyList()
    }

    suspend fun saveCache(articles: List<Article>) = withContext(Dispatchers.IO) {
        runCatching {
            cacheFile.parentFile?.mkdirs()
            cacheFile.writeText(articles.toJsonString())
        }
        Unit
    }

    private companion object {
        const val MAX_PER_SOURCE = 40
        val LINK_TAG = Regex("""<link\b[^>]*>""", RegexOption.IGNORE_CASE)
        val HREF = Regex("""href\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    }
}
