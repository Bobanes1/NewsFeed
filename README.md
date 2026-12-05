# NewsFeed

Ein moderner News-Reader für Android im Stil von Feedly: Du wählst deine Nachrichtenportale aus,
und die Artikel aller Portale erscheinen gemeinsam in einem chronologischen Feed.

## Funktionen

- **Quellenauswahl** – 66 vorinstallierte Portale, nach Kategorien filterbar und jederzeit per Schalter an- und abwählbar:
  - **Schweiz:** SRF, NZZ, 20 Minuten, Blick, Tages-Anzeiger, watson, swissinfo, Republik, Nau.ch, Luzerner Zeitung,
    Aargauer Zeitung, Der Bund, Berner Zeitung, Basler Zeitung, Infosperber, WOZ, RTS, Le Temps
  - **Deutschland:** tagesschau, SPIEGEL, ZEIT, FAZ, SZ, WELT, …
  - **Unabhängig:** 404 Media, The Markup, Rest of World, ProPublica, The Intercept, Bellingcat, Platformer, CORRECTIV, …
  - außerdem Wirtschaft, Technik, Sport, International, Wissen
- **Eigene RSS/Atom-Feeds** hinzufügen (Quellen-Tab → „Eigenen RSS-Feed hinzufügen“) – die Adresse der Webseite genügt,
  der Feed wird automatisch gefunden
- **Ein gemeinsamer Feed** – nach Tagen gruppiert (Heute / Gestern / …), große Bildkarte für den neuesten Artikel
- **Filter-Chips** pro Portal, **Suche**, **Pull-to-Refresh**, „Alle als gelesen markieren“
- **Gelesen-Status**, **Lesezeichen** („Gespeichert“-Tab) und **Offline-Cache** der zuletzt geladenen Artikel
- **Artikelansicht** mit Teilen-Funktion; der Volltext öffnet sich in Chrome Custom Tabs
- **Material 3 Design** – Edge-to-Edge, helles/dunkles Theme (umschaltbar unter „Quellen“)

## Technik

Kotlin · Jetpack Compose · Material 3 · OkHttp · Coil · eigener RSS-/Atom-Parser (`XmlPullParser`).
Keine Datenbank, kein Account, keine Tracker – Quellen, Lesezeichen und Gelesen-Status liegen lokal in `SharedPreferences`.

```
app/src/main/java/com/newsfeed/app/
├── data/      Source, Article, SourceCatalog, FeedParser, NewsRepository, Prefs
├── ui/        FeedScreen, SourcesScreen, SavedScreen, ArticleScreen, Components, theme/
├── NewsViewModel.kt
└── MainActivity.kt
```

## Bauen

**Android Studio:** Ordner öffnen → Gradle-Sync → ▶ Run (JDK 17, Android SDK 35).

**Kommandozeile:**

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

**GitHub Actions:** Der Workflow `.github/workflows/build.yml` baut bei jedem Push die Debug-APK
und stellt sie unter *Actions → Run → Artifacts* zum Download bereit.

## Neue Portale ergänzen

In `data/SourceCatalog.kt` eine Zeile mit Name, Feed-URL, Kategorie und Farbe hinzufügen.
Statt einer Feed-URL kann auch die Startseite angegeben werden: Liefert die URL HTML, sucht die App den dort
verlinkten RSS/Atom-Feed (`<link rel="alternate">`). Feed-URLs ändern sich bei Verlagen gelegentlich – schlägt ein Feed fehl, zeigt die App einen Hinweis
(„Nicht geladen: …“), die übrigen Quellen werden trotzdem angezeigt.
