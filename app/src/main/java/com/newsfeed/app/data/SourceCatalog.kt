package com.newsfeed.app.data

/** Vorinstallierte Nachrichtenportale, aus denen der Nutzer wählen kann. */
object SourceCatalog {

    const val SWISS = "Schweiz"
    const val NEWS = "Deutschland"
    const val BUSINESS = "Wirtschaft"
    const val TECH = "Technik"
    const val INDIE = "Unabhängig"
    const val SPORT = "Sport"
    const val WORLD = "International"
    const val SCIENCE = "Wissen"
    const val CUSTOM = "Eigene Feeds"

    val categories = listOf(SWISS, NEWS, BUSINESS, TECH, INDIE, SPORT, WORLD, SCIENCE)

    /** Beim ersten Start vorausgewählt. */
    val defaultSelection = setOf("srf", "nzz", "20min", "watson", "heise", "404media")

    // Hinweis: Ist eine URL eine Webseite statt eines Feeds, sucht NewsRepository den dort verlinkten Feed.
    val sources: List<Source> = listOf(
        // Schweiz
        Source("srf", "SRF News", "https://www.srf.ch/news/bnf/rss/1646", SWISS, 0xFFAF001E),
        Source("nzz", "NZZ", "https://www.nzz.ch/recent.rss", SWISS, 0xFF1A1A1A),
        Source("20min", "20 Minuten", "https://partner-feeds.20min.ch/rss/20minuten", SWISS, 0xFF0D2880),
        Source("blick", "Blick", "https://www.blick.ch/rss.xml", SWISS, 0xFFE20613),
        Source("tagi", "Tages-Anzeiger", "https://www.tagesanzeiger.ch/rss.html", SWISS, 0xFF0A2D5F),
        Source("watson", "watson", "https://www.watson.ch/api/2.0/rss/index.xml?tag=Front", SWISS, 0xFFE6007E),
        Source("swissinfo", "swissinfo.ch", "https://www.swissinfo.ch/ger/", SWISS, 0xFFD8232A),
        Source("republik", "Republik", "https://www.republik.ch/", SWISS, 0xFF000000),
        Source("nau", "Nau.ch", "https://www.nau.ch/", SWISS, 0xFF00A0DC),
        Source("luzerner", "Luzerner Zeitung", "https://www.luzernerzeitung.ch/schweiz.rss", SWISS, 0xFF00589C),
        Source("aargauer", "Aargauer Zeitung", "https://www.aargauerzeitung.ch/schweiz.rss", SWISS, 0xFF005A9C),
        Source("bund", "Der Bund", "https://www.derbund.ch/rss.html", SWISS, 0xFF2B4C7E),
        Source("bz", "Berner Zeitung", "https://www.bernerzeitung.ch/rss.html", SWISS, 0xFF004B87),
        Source("baz", "Basler Zeitung", "https://www.bazonline.ch/rss.html", SWISS, 0xFF003E7E),
        Source("infosperber", "Infosperber", "https://www.infosperber.ch/feed/", SWISS, 0xFFB71C1C),
        Source("woz", "WOZ", "https://www.woz.ch/", SWISS, 0xFFE30613),
        Source("rts", "RTS Info", "https://www.rts.ch/info/?format=rss/news", SWISS, 0xFFD52B1E),
        Source("letemps", "Le Temps", "https://www.letemps.ch/articles.rss", SWISS, 0xFF8B0000),

        // Deutschland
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
        Source("handelszeitung", "Handelszeitung", "https://www.handelszeitung.ch/rss.xml", BUSINESS, 0xFF003366),
        Source("finews", "finews.ch", "https://www.finews.ch/news?format=feed&type=rss", BUSINESS, 0xFF00467F),
        Source("handelsblatt", "Handelsblatt", "https://www.handelsblatt.com/contentexport/feed/top-themen", BUSINESS, 0xFFF39200),

        // Technik
        Source("heise", "heise online", "https://www.heise.de/rss/heise-atom.xml", TECH, 0xFF2A2A2A),
        Source("golem", "Golem.de", "https://rss.golem.de/rss.php?feed=RSS2.0", TECH, 0xFF00805A),
        Source("t3n", "t3n", "https://t3n.de/rss.xml", TECH, 0xFFE2001A),
        Source("netzpolitik", "netzpolitik.org", "https://netzpolitik.org/feed/", TECH, 0xFF6A1B9A),
        Source("techcrunch", "TechCrunch", "https://techcrunch.com/feed/", TECH, 0xFF0A9E4F),
        Source("verge", "The Verge", "https://www.theverge.com/rss/index.xml", TECH, 0xFF5200FF),
        Source("ars", "Ars Technica", "https://feeds.arstechnica.com/arstechnica/index", TECH, 0xFFFF4E00),
        Source("insideit", "Inside IT", "https://www.inside-it.ch/", TECH, 0xFF00A99D),
        Source("wired", "WIRED", "https://www.wired.com/feed/rss", TECH, 0xFF000000),
        Source("mittr", "MIT Technology Review", "https://www.technologyreview.com/feed/", TECH, 0xFF0E0E0E),
        Source("register", "The Register", "https://www.theregister.com/headlines.atom", TECH, 0xFFCC0000),
        Source("engadget", "Engadget", "https://www.engadget.com/rss.xml", TECH, 0xFF6001D2),
        Source("hn", "Hacker News", "https://hnrss.org/frontpage", TECH, 0xFFFF6600),

        // Unabhängiger & investigativer Journalismus
        Source("404media", "404 Media", "https://www.404media.co/rss/", INDIE, 0xFF5B21B6),
        Source("markup", "The Markup", "https://themarkup.org/feeds/rss.xml", INDIE, 0xFF2D2D2D),
        Source("restofworld", "Rest of World", "https://restofworld.org/feed/latest/", INDIE, 0xFF1F6FEB),
        Source("propublica", "ProPublica", "https://feeds.propublica.org/propublica/main", INDIE, 0xFF333333),
        Source("intercept", "The Intercept", "https://theintercept.com/feed/?lang=en", INDIE, 0xFF000000),
        Source("bellingcat", "Bellingcat", "https://www.bellingcat.com/feed/", INDIE, 0xFFE4002B),
        Source("platformer", "Platformer", "https://www.platformer.news/rss/", INDIE, 0xFF3D5AFE),
        Source("krebs", "Krebs on Security", "https://krebsonsecurity.com/feed/", INDIE, 0xFF8B0000),
        Source("eff", "EFF Deeplinks", "https://www.eff.org/rss/updates.xml", INDIE, 0xFFD52B1E),
        Source("correctiv", "CORRECTIV", "https://correctiv.org/feed/", INDIE, 0xFF00A1A1),
        Source("uebermedien", "Übermedien", "https://uebermedien.de/feed/", INDIE, 0xFFE94E1B),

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
