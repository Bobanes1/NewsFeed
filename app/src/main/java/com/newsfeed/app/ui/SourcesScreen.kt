package com.newsfeed.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ScaffoldDefaults
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.newsfeed.app.NewsViewModel
import com.newsfeed.app.UiState
import com.newsfeed.app.data.Source
import com.newsfeed.app.data.SourceCatalog
import com.newsfeed.app.data.ThemeMode

/**
 * Quellenauswahl. Wird beim ersten Start als Willkommensseite ([onboarding] = true)
 * und danach als Tab „Quellen“ verwendet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourcesScreen(
    state: UiState,
    vm: NewsViewModel,
    onboarding: Boolean,
    modifier: Modifier = Modifier,
) {
    var categoryFilter by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val categories = SourceCatalog.categories + if (state.customSources.isNotEmpty()) listOf(SourceCatalog.CUSTOM) else emptyList()
    val allSources = state.allSources
    val visible = allSources.filter { categoryFilter == null || it.category == categoryFilter }
    val grouped = visible.groupBy { it.category }
    val order = categories.filter { it in grouped.keys }

    Scaffold(
        modifier = if (onboarding) modifier else modifier.nestedScroll(behavior.nestedScrollConnection),
        contentWindowInsets = if (onboarding) {
            ScaffoldDefaults.contentWindowInsets
        } else {
            WindowInsets(0.dp, 0.dp, 0.dp, 0.dp)
        },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (!onboarding) {
                LargeTopAppBar(
                    title = { Text("Quellen") },
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.background,
                    ),
                    scrollBehavior = behavior,
                )
            }
        },
        bottomBar = {
            if (onboarding) {
                Surface(color = MaterialTheme.colorScheme.background, tonalElevation = 3.dp) {
                    Button(
                        onClick = vm::completeOnboarding,
                        enabled = state.selectedIds.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(16.dp),
                    ) {
                        Text(
                            if (state.selectedIds.isEmpty()) "Wähle mindestens eine Quelle"
                            else "Los geht’s (${state.selectedIds.size} gewählt)"
                        )
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            if (onboarding) {
                item(key = "welcome") {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Willkommen bei NewsFeed", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Wähle die Nachrichtenportale, die du verfolgen möchtest. " +
                                "Ihre Artikel erscheinen gemeinsam in einem Feed.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item(key = "categories") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        FilterChip(
                            selected = categoryFilter == null,
                            onClick = { categoryFilter = null },
                            label = { Text("Alle") },
                        )
                    }
                    items(categories) { category ->
                        FilterChip(
                            selected = categoryFilter == category,
                            onClick = { categoryFilter = if (categoryFilter == category) null else category },
                            label = { Text(category) },
                        )
                    }
                }
            }

            item(key = "add") {
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Eigenen RSS-Feed hinzufügen")
                }
            }

            for (category in order) {
                val list = grouped.getValue(category)
                item(key = "header:$category") {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 4.dp),
                    )
                }
                items(list, key = { it.id }) { source ->
                    SourceRow(
                        source = source,
                        selected = source.id in state.selectedIds,
                        onToggle = { vm.toggleSource(source.id) },
                        onDelete = if (source.custom) ({ vm.removeCustomSource(source.id) }) else null,
                    )
                }
            }

            if (!onboarding) {
                item(key = "theme") {
                    Column(
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            "Darstellung",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.themeMode == mode,
                                    onClick = { vm.setThemeMode(mode) },
                                    label = {
                                        Text(
                                            when (mode) {
                                                ThemeMode.SYSTEM -> "System"
                                                ThemeMode.LIGHT -> "Hell"
                                                ThemeMode.DARK -> "Dunkel"
                                            }
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddFeedDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, url ->
                val error = vm.addCustomSource(name, url)
                if (error == null) showAddDialog = false
                error
            },
        )
    }
}

@Composable
private fun SourceRow(
    source: Source,
    selected: Boolean,
    onToggle: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 24.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SourceAvatar(source, 40.dp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(source.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                source.host,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (onDelete != null) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Feed entfernen")
            }
        }
        Switch(checked = selected, onCheckedChange = { onToggle() })
    }
}

@Composable
private fun AddFeedDialog(
    onDismiss: () -> Unit,
    /** Gibt eine Fehlermeldung zurück oder `null`, wenn der Feed hinzugefügt wurde. */
    onAdd: (name: String, url: String) -> String?,
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("RSS-Feed hinzufügen") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it; error = null },
                    label = { Text("Feed- oder Webseiten-URL") },
                    placeholder = { Text("https://beispiel.de/rss.xml") },
                    singleLine = true,
                    isError = error != null,
                    supportingText = error?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name (optional)") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { error = onAdd(name, url) }) { Text("Hinzufügen") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Abbrechen") }
        },
    )
}
