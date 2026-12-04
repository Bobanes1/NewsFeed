package com.newsfeed.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.newsfeed.app.NewsViewModel
import com.newsfeed.app.UiState
import com.newsfeed.app.data.Article

private enum class Tab(val label: String, val icon: ImageVector) {
    FEED("Feed", Icons.Rounded.Home),
    SOURCES("Quellen", Icons.Rounded.RssFeed),
    SAVED("Gespeichert", Icons.Rounded.Bookmark),
}

@Composable
fun NewsApp(state: UiState, vm: NewsViewModel) {
    if (!state.onboardingDone) {
        SourcesScreen(state = state, vm = vm, onboarding = true, modifier = Modifier.fillMaxSize())
        return
    }

    var tab by rememberSaveable { mutableStateOf(Tab.FEED) }
    val feedListState = rememberLazyListState()

    BackHandler(enabled = state.openArticle != null) { vm.closeArticle() }
    BackHandler(enabled = state.openArticle == null && state.searching) { vm.setSearching(false) }
    BackHandler(enabled = state.openArticle == null && !state.searching && tab != Tab.FEED) { tab = Tab.FEED }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    Tab.entries.forEach { t ->
                        NavigationBarItem(
                            selected = tab == t,
                            onClick = { tab = t },
                            icon = { Icon(t.icon, contentDescription = null) },
                            label = { Text(t.label) },
                        )
                    }
                }
            },
        ) { padding ->
            val content = Modifier.padding(bottom = padding.calculateBottomPadding())
            when (tab) {
                Tab.FEED -> FeedScreen(
                    state = state,
                    vm = vm,
                    listState = feedListState,
                    onOpenSources = { tab = Tab.SOURCES },
                    modifier = content,
                )
                Tab.SOURCES -> SourcesScreen(state = state, vm = vm, onboarding = false, modifier = content)
                Tab.SAVED -> SavedScreen(state = state, vm = vm, modifier = content)
            }
        }

        // Artikelansicht liegt als Overlay über den Tabs, damit deren Scrollposition erhalten bleibt.
        var lastArticle by remember { mutableStateOf<Article?>(null) }
        val shown = state.openArticle ?: lastArticle
        SideEffect { if (state.openArticle != null) lastArticle = state.openArticle }

        AnimatedVisibility(
            visible = state.openArticle != null,
            enter = slideInHorizontally { it / 3 } + fadeIn(),
            exit = slideOutHorizontally { it / 3 } + fadeOut(),
        ) {
            if (shown != null) {
                val sourceMap = remember(state.customSources) { state.allSources.associateBy { it.id } }
                ArticleScreen(
                    article = shown,
                    source = sourceMap[shown.sourceId],
                    bookmarked = state.bookmarks.any { it.id == shown.id },
                    onBack = vm::closeArticle,
                    onBookmark = { vm.toggleBookmark(shown) },
                )
            }
        }
    }
}
