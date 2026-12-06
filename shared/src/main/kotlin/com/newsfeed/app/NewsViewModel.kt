package com.newsfeed.app

import com.newsfeed.app.data.Article
import com.newsfeed.app.data.NewsRepository
import com.newsfeed.app.data.Prefs
import com.newsfeed.app.data.Source
import com.newsfeed.app.data.SourceCatalog
import com.newsfeed.app.data.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.io.File

data class UiState(
    val onboardingDone: Boolean = false,
    val customSources: List<Source> = emptyList(),
    val selectedIds: Set<String> = emptySet(),
    val articles: List<Article> = emptyList(),
    val bookmarks: List<Article> = emptyList(),
    val readIds: Set<String> = emptySet(),
    val filterSourceId: String? = null,
    val query: String = "",
    val searching: Boolean = false,
    val openArticle: Article? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val loadingCount: Int = 0,
    val failedSources: List<String> = emptyList(),
    /** Zählt abgeschlossene Aktualisierungen; löst Hinweise (Snackbar) aus. */
    val refreshTick: Int = 0,
) {
    val allSources: List<Source> get() = SourceCatalog.sources + customSources
    val selectedSources: List<Source> get() = allSources.filter { it.id in selectedIds }
    val isRefreshing: Boolean get() = loadingCount > 0

    /** Der aktuell sichtbare Feed (Auswahl, Filter und Suche angewendet). */
    fun feed(): List<Article> {
        val q = query.trim()
        return articles.filter { a ->
            a.sourceId in selectedIds &&
                (filterSourceId == null || a.sourceId == filterSourceId) &&
                (q.isEmpty() || a.title.contains(q, ignoreCase = true) || a.summary.contains(q, ignoreCase = true))
        }
    }
}

/**
 * Zustand und Logik der App, plattformunabhängig.
 * Android hält die Instanz in einem `ViewModel`, der Desktop direkt in `main()`.
 */
class NewsViewModel(dataDir: File) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val prefs = Prefs(dataDir)
    private val repo = NewsRepository(dataDir)

    private val _state = MutableStateFlow(
        UiState(
            onboardingDone = prefs.onboardingDone,
            customSources = prefs.customSources,
            selectedIds = prefs.selectedIds ?: SourceCatalog.defaultSelection,
            bookmarks = prefs.bookmarks,
            readIds = prefs.readIds,
            themeMode = prefs.themeMode,
        )
    )
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        scope.launch {
            val cached = repo.loadCache()
            _state.update { it.copy(articles = cached) }
            if (_state.value.onboardingDone) refresh()
        }
    }

    // ---- Feed laden -------------------------------------------------------------------------

    fun refresh(only: List<Source>? = null) {
        val targets = only ?: _state.value.selectedSources
        if (targets.isEmpty()) return
        scope.launch {
            _state.update { it.copy(loadingCount = it.loadingCount + 1) }
            val result = repo.fetchAll(targets)
            _state.update {
                it.copy(
                    articles = repo.merge(it.articles, result.articles),
                    loadingCount = it.loadingCount - 1,
                    failedSources = result.failed,
                    refreshTick = it.refreshTick + 1,
                )
            }
            repo.saveCache(_state.value.articles)
        }
    }

    // ---- Quellen ----------------------------------------------------------------------------

    fun toggleSource(id: String) {
        val current = _state.value
        val adding = id !in current.selectedIds
        val newSelection = if (adding) current.selectedIds + id else current.selectedIds - id
        prefs.selectedIds = newSelection
        _state.update {
            it.copy(
                selectedIds = newSelection,
                filterSourceId = if (!adding && it.filterSourceId == id) null else it.filterSourceId,
            )
        }
        if (adding && current.onboardingDone) {
            current.allSources.firstOrNull { it.id == id }?.let { refresh(listOf(it)) }
        }
    }

    /** @return eine Fehlermeldung oder `null` bei Erfolg. */
    fun addCustomSource(name: String, url: String): String? {
        var fixed = url.trim()
        if (fixed.isEmpty()) return "Bitte eine Feed-URL eingeben."
        if (!fixed.startsWith("http://") && !fixed.startsWith("https://")) fixed = "https://$fixed"
        if (fixed.startsWith("http://")) fixed = "https://" + fixed.removePrefix("http://")
        val parsed = fixed.toHttpUrlOrNull() ?: return "Das ist keine gültige URL."

        val id = "custom_" + fixed.hashCode().toUInt().toString(16)
        if (_state.value.allSources.any { it.id == id }) return "Dieser Feed ist bereits vorhanden."

        val source = Source(
            id = id,
            name = name.trim().ifEmpty { parsed.host.removePrefix("www.") },
            feedUrl = fixed,
            category = SourceCatalog.CUSTOM,
            color = 0xFF546E7A,
            custom = true,
        )
        val customs = _state.value.customSources + source
        val selection = _state.value.selectedIds + id
        prefs.customSources = customs
        prefs.selectedIds = selection
        _state.update { it.copy(customSources = customs, selectedIds = selection) }
        if (_state.value.onboardingDone) refresh(listOf(source))
        return null
    }

    fun removeCustomSource(id: String) {
        val customs = _state.value.customSources.filterNot { it.id == id }
        val selection = _state.value.selectedIds - id
        prefs.customSources = customs
        prefs.selectedIds = selection
        _state.update {
            it.copy(
                customSources = customs,
                selectedIds = selection,
                articles = it.articles.filterNot { a -> a.sourceId == id },
                filterSourceId = if (it.filterSourceId == id) null else it.filterSourceId,
            )
        }
    }

    fun completeOnboarding() {
        prefs.onboardingDone = true
        _state.update { it.copy(onboardingDone = true) }
        refresh()
    }

    // ---- Filter & Suche ---------------------------------------------------------------------

    fun setFilter(sourceId: String?) = _state.update { it.copy(filterSourceId = sourceId) }

    fun setQuery(query: String) = _state.update { it.copy(query = query) }

    fun setSearching(on: Boolean) = _state.update { it.copy(searching = on, query = if (on) it.query else "") }

    // ---- Artikel ----------------------------------------------------------------------------

    fun openArticle(article: Article) {
        val read = _state.value.readIds + article.id
        prefs.readIds = read
        _state.update { it.copy(openArticle = article, readIds = read) }
    }

    fun closeArticle() = _state.update { it.copy(openArticle = null) }

    fun toggleBookmark(article: Article) {
        val current = _state.value.bookmarks
        val updated = if (current.any { it.id == article.id }) {
            current.filterNot { it.id == article.id }
        } else {
            listOf(article) + current
        }
        prefs.bookmarks = updated
        _state.update { it.copy(bookmarks = updated) }
    }

    fun markAllRead() {
        val read = _state.value.readIds + _state.value.feed().map { it.id }
        prefs.readIds = read
        _state.update { it.copy(readIds = read) }
    }

    fun dispose() = scope.cancel()

    fun setThemeMode(mode: ThemeMode) {
        prefs.themeMode = mode
        _state.update { it.copy(themeMode = mode) }
    }
}
