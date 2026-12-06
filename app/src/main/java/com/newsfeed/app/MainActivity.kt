package com.newsfeed.app

import android.app.Application
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.newsfeed.app.ui.AndroidPlatform
import com.newsfeed.app.ui.LocalPlatform
import com.newsfeed.app.ui.NewsApp
import com.newsfeed.app.ui.theme.NewsFeedTheme
import com.newsfeed.app.ui.theme.isDark

/** Hält das plattformunabhängige [NewsViewModel] über Konfigurationsänderungen hinweg. */
class NewsHolder(app: Application) : AndroidViewModel(app) {
    val news = NewsViewModel(app.filesDir)

    override fun onCleared() = news.dispose()
}

class MainActivity : ComponentActivity() {

    private val holder: NewsHolder by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = holder.news
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val dark = isDark(state.themeMode)
            val platform = remember { AndroidPlatform(this) }

            // Symbole der System-Leisten passend zum gewählten Design einfärben.
            DisposableEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }

            CompositionLocalProvider(LocalPlatform provides platform) {
                NewsFeedTheme(mode = state.themeMode) {
                    NewsApp(state = state, vm = viewModel)
                }
            }
        }
    }
}
