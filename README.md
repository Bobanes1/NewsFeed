# NewsFeed

Ein moderner News-Reader für **Android, Windows und Linux** im Stil von Feedly: Du wählst deine Nachrichtenportale aus,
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

## Downloads

Unter **Releases** (bzw. *Actions → Build → Artifacts* für jeden Push):

| Plattform | Datei |
|---|---|
| Android | `NewsFeed-…-android.apk` (Installation aus unbekannten Quellen erlauben) |
| Windows | `NewsFeed-…-windows-x64.msi` (Installer) oder `…-windows-x64-portable.zip` |
| Linux | `NewsFeed-…-linux-amd64.deb` (`sudo apt install ./NewsFeed-….deb`) oder `…-linux-x64.tar.gz` (entpacken, `NewsFeed/bin/NewsFeed` starten) |

Die Desktop-Versionen bringen ihre Java-Laufzeit mit – es muss nichts zusätzlich installiert werden.

## Technik

Kotlin · Jetpack Compose / Compose Multiplatform · Material 3 · OkHttp · Coil 3 · jsoup · eigener RSS-/Atom-Parser (`XmlPullParser`).
Keine Datenbank, kein Account, keine Tracker – Einstellungen, Lesezeichen und Cache liegen lokal als JSON-Dateien
(Android: App-Speicher, Windows: `%APPDATA%\NewsFeed`, Linux: `~/.local/share/NewsFeed`).

```
shared/src/main/kotlin/com/newsfeed/app/   gemeinsamer Code für alle Plattformen
├── data/      Source, Article, SourceCatalog, FeedParser, NewsRepository, Prefs
├── ui/        FeedScreen, SourcesScreen, SavedScreen, ArticleScreen, Components, theme/
└── NewsViewModel.kt
app/       Android (MainActivity, Custom Tabs, Teilen, Zurück-Taste)
desktop/   Windows & Linux (Fenster, Browser, Zwischenablage, Esc-Taste) + Tests
```

## Bauen

Voraussetzung: JDK 17. Für Android zusätzlich das Android SDK 35.

```bash
./gradlew :app:assembleDebug                         # Android-APK
./gradlew -PdesktopOnly=true :desktop:run            # Desktop-App direkt starten
./gradlew -PdesktopOnly=true :desktop:packageMsi     # Windows-Installer (auf Windows)
./gradlew -PdesktopOnly=true :desktop:packageDeb     # Linux-DEB (auf Linux)
./gradlew -PdesktopOnly=true :desktop:test           # Tests (Parser, Autodiscovery)
```

`-PdesktopOnly=true` lässt das Android-Modul weg, dann wird kein Android SDK benötigt.

**GitHub Actions:** `.github/workflows/build.yml` baut bei jedem Push alle Pakete (Android auf Linux,
MSI auf Windows, DEB auf Linux). Wird auf GitHub ein Release veröffentlicht, hängt der Workflow
alle Dateien automatisch an das Release an.

## Neue Portale ergänzen

In `data/SourceCatalog.kt` eine Zeile mit Name, Feed-URL, Kategorie und Farbe hinzufügen.
Statt einer Feed-URL kann auch die Startseite angegeben werden: Liefert die URL HTML, sucht die App den dort
verlinkten RSS/Atom-Feed (`<link rel="alternate">`). Feed-URLs ändern sich bei Verlagen gelegentlich – schlägt ein Feed fehl, zeigt die App einen Hinweis
(„Nicht geladen: …“), die übrigen Quellen werden trotzdem angezeigt.
