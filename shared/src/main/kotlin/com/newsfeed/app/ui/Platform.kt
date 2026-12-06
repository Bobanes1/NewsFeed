package com.newsfeed.app.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.newsfeed.app.data.Article

/** Was je nach Plattform (Android / Desktop) unterschiedlich umgesetzt wird. */
interface PlatformActions {
    /** `true` auf Windows/Linux. */
    val isDesktop: Boolean

    fun openUrl(url: String)

    /** Android: Teilen-Dialog. Desktop: Link in die Zwischenablage kopieren. */
    fun share(article: Article)
}

val LocalPlatform = staticCompositionLocalOf<PlatformActions> {
    error("LocalPlatform wurde nicht bereitgestellt")
}

// Zusätzlich stellt jede Plattform bereit (gleiche Signatur, eigene Datei je Modul):
//   @Composable fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)
