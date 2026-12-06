package com.newsfeed.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.newsfeed.app.NewsViewModel
import com.newsfeed.app.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
    state: UiState,
    vm: NewsViewModel,
    modifier: Modifier = Modifier,
) {
    val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val sourceMap = remember(state.customSources) { state.allSources.associateBy { it.id } }

    Scaffold(
        modifier = modifier.nestedScroll(behavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LargeTopAppBar(
                title = { Text("Gespeichert") },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background,
                ),
                scrollBehavior = behavior,
            )
        },
    ) { padding ->
        if (state.bookmarks.isEmpty()) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("Noch nichts gespeichert", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                Text(
                    "Tippe bei einem Artikel auf das Lesezeichen, um ihn hier aufzubewahren.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.bookmarks, key = { it.id }) { article ->
                    CompactCard(
                        article = article,
                        source = sourceMap[article.sourceId],
                        read = article.id in state.readIds,
                        bookmarked = true,
                        onClick = { vm.openArticle(article) },
                        onBookmark = { vm.toggleBookmark(article) },
                    )
                }
            }
        }
    }
}
