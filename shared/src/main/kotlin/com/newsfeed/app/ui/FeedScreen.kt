package com.newsfeed.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.newsfeed.app.NewsViewModel
import com.newsfeed.app.UiState
import com.newsfeed.app.data.Article
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private sealed interface FeedItem {
    data class Header(val title: String) : FeedItem
    data class Entry(val article: Article, val hero: Boolean) : FeedItem
}

private fun dayLabel(millis: Long): String {
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
    val today = LocalDate.now(zone)
    return when (date) {
        today -> "Heute"
        today.minusDays(1) -> "Gestern"
        else -> DateTimeFormatter.ofPattern("EEEE, d. MMMM", Locale.GERMAN).format(date)
    }
}

private fun buildItems(feed: List<Article>): List<FeedItem> {
    val items = ArrayList<FeedItem>()
    var lastLabel: String? = null
    feed.forEachIndexed { index, article ->
        val label = dayLabel(article.publishedAt)
        if (label != lastLabel) {
            items.add(FeedItem.Header(label))
            lastLabel = label
        }
        items.add(FeedItem.Entry(article, hero = index == 0 && article.imageUrl != null))
    }
    return items
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    state: UiState,
    vm: NewsViewModel,
    listState: LazyListState,
    onOpenSources: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbar = remember { SnackbarHostState() }
    val largeBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val pinnedBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val behavior = if (state.searching) pinnedBehavior else largeBehavior

    val feed = remember(state.articles, state.selectedIds, state.filterSourceId, state.query) { state.feed() }
    val feedItems = remember(feed) { buildItems(feed) }
    val sourceMap = remember(state.customSources) { state.allSources.associateBy { it.id } }
    val bookmarkIds = remember(state.bookmarks) { state.bookmarks.map { it.id }.toSet() }

    LaunchedEffect(state.refreshTick) {
        if (state.refreshTick > 0 && state.failedSources.isNotEmpty()) {
            val names = state.failedSources.take(3).joinToString(", ")
            val more = if (state.failedSources.size > 3) " u. a." else ""
            snackbar.showSnackbar("Nicht geladen: $names$more")
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(behavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            if (state.searching) {
                SearchBar(
                    query = state.query,
                    onQuery = vm::setQuery,
                    onClose = { vm.setSearching(false) },
                    scrollBehavior = pinnedBehavior,
                )
            } else {
                LargeTopAppBar(
                    title = { Text("Dein Feed") },
                    actions = {
                        IconButton(onClick = { vm.setSearching(true) }) {
                            Icon(Icons.Rounded.Search, contentDescription = "Suchen")
                        }
                        IconButton(onClick = { vm.refresh() }, enabled = !state.isRefreshing) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Aktualisieren")
                        }
                        IconButton(onClick = vm::markAllRead) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = "Alle als gelesen markieren")
                        }
                    },
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.background,
                    ),
                    scrollBehavior = largeBehavior,
                )
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            if (state.selectedSources.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "all") {
                        FilterChip(
                            selected = state.filterSourceId == null,
                            onClick = { vm.setFilter(null) },
                            label = { Text("Alle") },
                        )
                    }
                    items(state.selectedSources, key = { it.id }) { source ->
                        FilterChip(
                            selected = state.filterSourceId == source.id,
                            onClick = { vm.setFilter(if (state.filterSourceId == source.id) null else source.id) },
                            label = { Text(source.name) },
                            leadingIcon = { SourceAvatar(source, 18.dp) },
                        )
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { vm.refresh() },
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when {
                        feedItems.isNotEmpty() -> {
                            items(
                                items = feedItems,
                                key = { item ->
                                    when (item) {
                                        is FeedItem.Header -> "h:" + item.title
                                        is FeedItem.Entry -> item.article.id
                                    }
                                },
                            ) { item ->
                                when (item) {
                                    is FeedItem.Header -> Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 4.dp, top = 8.dp),
                                    )
                                    is FeedItem.Entry -> {
                                        val a = item.article
                                        val source = sourceMap[a.sourceId]
                                        val read = a.id in state.readIds
                                        val saved = a.id in bookmarkIds
                                        if (item.hero) {
                                            HeroCard(a, source, read, saved, { vm.openArticle(a) }, { vm.toggleBookmark(a) })
                                        } else {
                                            CompactCard(a, source, read, saved, { vm.openArticle(a) }, { vm.toggleBookmark(a) })
                                        }
                                    }
                                }
                            }
                        }
                        state.isRefreshing -> items(5) { SkeletonCard() }
                        else -> item {
                            EmptyFeed(
                                noSources = state.selectedSources.isEmpty(),
                                searching = state.query.isNotBlank(),
                                onOpenSources = onOpenSources,
                                onRetry = { vm.refresh() },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyFeed(
    noSources: Boolean,
    searching: Boolean,
    onOpenSources: () -> Unit,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val (title, text) = when {
            noSources -> "Keine Quellen ausgewählt" to "Wähle unter „Quellen“ Nachrichtenportale aus, um deinen Feed zu füllen."
            searching -> "Keine Treffer" to "Zu deiner Suche wurde nichts gefunden."
            else -> "Noch keine Artikel" to "Ziehe zum Aktualisieren nach unten oder prüfe deine Internetverbindung."
        }
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (noSources) {
            Button(onClick = onOpenSources) { Text("Quellen wählen") }
        } else if (!searching) {
            Button(onClick = onRetry) { Text("Erneut versuchen") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBar(
    query: String,
    onQuery: (String) -> Unit,
    onClose: () -> Unit,
    scrollBehavior: androidx.compose.material3.TopAppBarScrollBehavior,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    TopAppBar(
        navigationIcon = {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Suche schließen")
            }
        },
        title = {
            TextField(
                value = query,
                onValueChange = onQuery,
                placeholder = { Text("Im Feed suchen …") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focus),
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background,
        ),
        scrollBehavior = scrollBehavior,
    )
}
