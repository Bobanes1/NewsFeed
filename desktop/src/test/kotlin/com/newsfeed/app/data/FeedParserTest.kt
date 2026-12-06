package com.newsfeed.app.data

import okhttp3.HttpUrl.Companion.toHttpUrl
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FeedParserTest {

    private val source = Source("test", "Test", "https://example.com/feed", "Test", 0xFF000000)

    private fun parse(xml: String) = FeedParser.parse(xml.byteInputStream(), source, now = 1_000_000L)

    @Test
    fun rss2WithMediaAndCdata() {
        val items = parse(
            """<?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0" xmlns:media="http://search.yahoo.com/mrss/" xmlns:content="http://purl.org/rss/1.0/modules/content/">
              <channel><title>Feed</title>
                <item>
                  <title>Erste &amp; beste Meldung</title>
                  <link>http://example.com/a</link>
                  <description><![CDATA[<p>Kurz <b>fett</b></p>]]></description>
                  <content:encoded><![CDATA[<p>Absatz eins.</p><p>Absatz zwei.</p>]]></content:encoded>
                  <pubDate>Fri, 05 Dec 2025 10:15:00 +0100</pubDate>
                  <media:content url="https://example.com/a.jpg" medium="image"/>
                </item>
                <item>
                  <title>Zweite</title>
                  <link>https://example.com/b</link>
                  <description>&lt;img src="//cdn.example.com/b.png?x=1&amp;amp;y=2"&gt;Text</description>
                  <enclosure url="https://example.com/b.mp3" type="audio/mpeg"/>
                </item>
              </channel>
            </rss>"""
        )
        assertEquals(2, items.size)
        val a = items[0]
        assertEquals("Erste & beste Meldung", a.title)
        assertEquals("https://example.com/a", a.link, "http wird zu https")
        assertEquals("Kurz fett", a.summary)
        assertEquals("Absatz eins.\n\nAbsatz zwei.", a.content)
        assertEquals("https://example.com/a.jpg", a.imageUrl)
        assertEquals(1764926100000L, a.publishedAt)

        val b = items[1]
        assertEquals("https://cdn.example.com/b.png?x=1&y=2", b.imageUrl)
        assertEquals("Text", b.summary)
        assertTrue(b.publishedAt < 1_000_000L, "ohne Datum: Fallback-Zeit")
    }

    @Test
    fun atomFeed() {
        val items = parse(
            """<?xml version="1.0" encoding="utf-8"?>
            <feed xmlns="http://www.w3.org/2005/Atom">
              <title>Atom</title>
              <entry>
                <title type="html">Atom &lt;em&gt;Titel&lt;/em&gt;</title>
                <link rel="replies" href="https://example.com/x#comments"/>
                <link rel="alternate" type="text/html" href="https://example.com/x"/>
                <id>tag:example.com,2025:x</id>
                <published>2025-12-05T09:00:00Z</published>
                <updated>2025-12-05T11:00:00+01:00</updated>
                <summary>Zusammenfassung</summary>
                <content type="xhtml"><div xmlns="http://www.w3.org/1999/xhtml"><p>Voller Text</p></div></content>
              </entry>
            </feed>"""
        )
        assertEquals(1, items.size)
        val e = items[0]
        assertEquals("Atom Titel", e.title)
        assertEquals("https://example.com/x", e.link)
        assertEquals("Zusammenfassung", e.summary)
        assertEquals("Voller Text", e.content)
        assertEquals(1764925200000L, e.publishedAt)
    }

    @Test
    fun rdfFeedWithDcDate() {
        val items = parse(
            """<?xml version="1.0"?>
            <rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#" xmlns="http://purl.org/rss/1.0/" xmlns:dc="http://purl.org/dc/elements/1.1/">
              <channel rdf:about="https://example.com"><title>RDF</title></channel>
              <item rdf:about="https://example.com/r">
                <title>RDF-Artikel</title>
                <link>https://example.com/r</link>
                <dc:date>2025-12-05T08:00:00+00:00</dc:date>
              </item>
            </rdf:RDF>"""
        )
        assertEquals(1, items.size)
        assertEquals("RDF-Artikel", items[0].title)
        assertEquals(1764921600000L, items[0].publishedAt)
    }

    @Test
    fun skipsItemsWithoutTitleOrLink() {
        val items = parse(
            """<rss><channel>
                 <item><title></title><link>https://example.com/1</link></item>
                 <item><title>Ohne Link</title></item>
                 <item><title>Mit GUID</title><guid>https://example.com/3</guid></item>
               </channel></rss>"""
        )
        assertEquals(listOf("Mit GUID"), items.map { it.title })
    }

    @Test
    fun autodiscoveryFindsFeedInHtml() {
        val repo = NewsRepository(Files.createTempDirectory("nf").toFile())
        val html = """<!DOCTYPE html><html><head>
            <link rel="stylesheet" href="/s.css">
            <link rel="alternate" type="application/rss+xml" title="Kommentare" href="/comments/feed/">
            <link rel="alternate" type="application/rss+xml" title="News" href="/feed/?a=1&amp;b=2">
            </head><body></body></html>"""
        assertTrue(repo.looksLikeHtml(html.toByteArray()))
        assertFalse(repo.looksLikeHtml("<?xml version=\"1.0\"?><rss></rss>".toByteArray()))
        assertEquals(
            "https://www.example.ch/feed/?a=1&b=2",
            repo.findFeedLink(html, "http://www.example.ch/news/".toHttpUrl()),
        )
        assertNull(repo.findFeedLink("<html><head></head></html>", "https://example.ch/".toHttpUrl()))
    }
}
