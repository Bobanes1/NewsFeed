package com.newsfeed.app.data

/** Vorinstallierte Nachrichtenportale, aus denen der Nutzer wählen kann. */
object SourceCatalog {

    const val NEWS = "Nachrichten"
    const val BUSINESS = "Wirtschaft"
    const val TECH = "Technik"
    const val SPORT = "Sport"
    const val WORLD = "International"
    const val SCIENCE = "Wissen"
    const val CUSTOM = "Eigene Feeds"

    val categories = listOf(NEWS, BUSINESS, TECH, SPORT, WORLD, SCIENCE)

    /** Beim ersten Start vorausgewählt. */
    val defaultSelection = setOf("tagesschau", "spiegel", "zeit", "heise", "bbc")

    val sources: List<Source> = listOf(
        // Nachrichten (DE)
        Source("tagesschau", "tagesschau", "https://www.tagesschau.de/index~rss2.xml", NEWS, 0xFF0B3C7D),
        Source("spiegel", "DER SPIEGEL", "https://www.spiegel.de/schlagzeilen/index.rss", NEWS, 0xFFE64415),
        Source("zeit", "ZEIT ONLINE", "https://newsfeed.zeit.de/index", NEWS, 0xFF222222),
        Source("faz", "FAZ", "https://www.faz.net/rss/aktuell/", NEWS, 0xFF1F3A5F),
        Source("sz", "Süddeutsche Zeitung", "https://rss.sueddeutsche.de/rss/Topthemen", NEWS, 0xFF3E7C3A),
        Source("welt", "WELT", "https://www.welt.de/feeds/latest.rss", NEWS, 0xFF00467F),
        Source("focus", "FOCUS Online", "https://rss.focus.de/fol/XML/rss_folnews.xml", NEWS, 0xFFC8102E),
        Source("ntv", "n-tv", "https://www.n-tv.de/rss", NEWS, 0xFFE4002B),
        Source("zdf", "ZDFheute", "https://www.zdf.de/rss/zdf/nachrichten", NEWS, 0xFFF26B21),
        Source("stern", "stern.de", "https://www.stern.de/feed/standard/alle-nachrichten/", NEWS, 0xFFB00020),
        Source("taz", "taz", "https://taz.de/!p4608;rss/", NEWS, 0xFFD6001C),
        Source("tagesspiegel", "Tagesspiegel", "https://www.tagesspiegel.de/contentexport/feed/home", NEWS, 0xFF005CA9),
        Source("dlf", "Deutschlandfunk", "https://www.deutschlandfunk.de/nachrichten-100.rss", NEWS, 0xFF0069B4),

        // Wirtschaft
        Source("handelsblatt", "Handelsblatt", "https://www.handelsblatt.com/contentexport/feed/top-themen", BUSINESS, 0xFFF39200),

        // Technik
        Source("heise", "heise online", "https://www.heise.de/rss/heise-atom.xml", TECH, 0xFF2A2A2A),
        Source("golem", "Golem.de", "https://rss.golem.de/rss.php?feed=RSS2.0", TECH, 0xFF00805A),
        Source("t3n", "t3n", "https://t3n.de/rss.xml", TECH, 0xFFE2001A),
        Source("netzpolitik", "netzpolitik.org", "https://netzpolitik.org/feed/", TECH, 0xFF6A1B9A),
        Source("techcrunch", "TechCrunch", "https://techcrunch.com/feed/", TECH, 0xFF0A9E4F),
        Source("verge", "The Verge", "https://www.theverge.com/rss/index.xml", TECH, 0xFF5200FF),
        Source("ars", "Ars Technica", "https://feeds.arstechnica.com/arstechnica/index", TECH, 0xFFFF4E00),

        // Sport
        Source("kicker", "kicker", "https://rss.kicker.de/news/aktuell", SPORT, 0xFFD50000),
        Source("sportschau", "Sportschau", "https://www.sportschau.de/index~rss2.xml", SPORT, 0xFF003D7C),

        // International
        Source("bbc", "BBC News", "https://feeds.bbci.co.uk/news/world/rss.xml", WORLD, 0xFFBB1919),
        Source("guardian", "The Guardian", "https://www.theguardian.com/world/rss", WORLD, 0xFF052962),
        Source("nyt", "New York Times", "https://rss.nytimes.com/services/xml/rss/nyt/HomePage.xml", WORLD, 0xFF121212),
        Source("aljazeera", "Al Jazeera", "https://www.aljazeera.com/xml/rss/all.xml", WORLD, 0xFFB8860B),
        Source("dw", "Deutsche Welle", "https://rss.dw.com/rdf/rss-de-all", WORLD, 0xFF00A5FF),

        // Wissen
        Source("spektrum", "Spektrum.de", "https://www.spektrum.de/alias/rss/spektrum-de-rss-feed/996406", SCIENCE, 0xFF0F6CBD),
    )
}
