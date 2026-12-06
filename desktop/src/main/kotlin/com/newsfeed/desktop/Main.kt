package com.newsfeed.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.newsfeed.app.NewsViewModel
import com.newsfeed.app.data.Article
import com.newsfeed.app.ui.LocalPlatform
import com.newsfeed.app.ui.NewsApp
import com.newsfeed.app.ui.PlatformActions
import com.newsfeed.app.ui.theme.NewsFeedTheme
import java.awt.Desktop
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File
import java.net.URI

private object DesktopPlatform : PlatformActions {
    override val isDesktop = true

    override fun openUrl(url: String) {
        val viaAwt = runCatching {
            val desktop = Desktop.getDesktop()
            if (Desktop.isDesktopSupported() && desktop.isSupported(Desktop.Action.BROWSE)) {
                desktop.browse(URI(url))
                true
            } else {
                false
            }
        }.getOrDefault(false)
        if (!viaAwt) runCatching { ProcessBuilder("xdg-open", url).start() }
    }

    override fun share(article: Article) {
        runCatching {
            Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(article.link), null)
        }
    }
}

/** Windows: %APPDATA%\NewsFeed, Linux: ~/.local/share/NewsFeed */
private fun appDataDir(): File {
    val os = System.getProperty("os.name").orEmpty().lowercase()
    val base = when {
        os.contains("win") -> System.getenv("APPDATA")?.let(::File)
            ?: File(System.getProperty("user.home"), "AppData/Roaming")
        else -> System.getenv("XDG_DATA_HOME")?.let(::File)
            ?: File(System.getProperty("user.home"), ".local/share")
    }
    return File(base, "NewsFeed").apply { mkdirs() }
}

fun main() {
    val dataDir = appDataDir()
    application {
        val vm = remember { NewsViewModel(dataDir) }
        val state by vm.state.collectAsState()
        val windowState = rememberWindowState(size = DpSize(1100.dp, 860.dp))

        Window(
            onCloseRequest = {
                vm.dispose()
                exitApplication()
            },
            title = "NewsFeed",
            icon = painterResource("icon.png"),
            state = windowState,
            onPreviewKeyEvent = { event ->
                if (event.key == Key.Escape && event.type == KeyEventType.KeyDown) {
                    when {
                        state.openArticle != null -> { vm.closeArticle(); true }
                        state.searching -> { vm.setSearching(false); true }
                        else -> false
                    }
                } else {
                    false
                }
            },
        ) {
            CompositionLocalProvider(LocalPlatform provides DesktopPlatform) {
                NewsFeedTheme(mode = state.themeMode) {
                    // Inhalt mittig mit lesefreundlicher Breite
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(Modifier.widthIn(max = 920.dp).fillMaxHeight()) {
                            NewsApp(state = state, vm = vm)
                        }
                    }
                }
            }
        }
    }
}
