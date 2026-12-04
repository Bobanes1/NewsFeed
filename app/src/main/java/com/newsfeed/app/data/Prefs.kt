package com.newsfeed.app.data

import android.content.Context

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Persistente Einstellungen: Quellen, Lesezeichen, Gelesen-Status, Design. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("newsfeed", Context.MODE_PRIVATE)

    var onboardingDone: Boolean
        get() = sp.getBoolean("onboarding_done", false)
        set(value) = sp.edit().putBoolean("onboarding_done", value).apply()

    /** `null`, solange der Nutzer noch nie eine Auswahl gespeichert hat. */
    var selectedIds: Set<String>?
        get() = sp.getStringSet("selected", null)?.toSet()
        set(value) = sp.edit().putStringSet("selected", value).apply()

    var customSources: List<Source>
        get() = parseSources(sp.getString("custom_sources", null))
        set(value) = sp.edit().putString("custom_sources", value.toJsonString()).apply()

    var bookmarks: List<Article>
        get() = parseArticles(sp.getString("bookmarks", null))
        set(value) = sp.edit().putString("bookmarks", value.toJsonString()).apply()

    var readIds: Set<String>
        get() = sp.getString("read", "")!!.split('\n').filter { it.isNotEmpty() }.toCollection(LinkedHashSet())
        set(value) = sp.edit().putString("read", value.toList().takeLast(MAX_READ).joinToString("\n")).apply()

    var themeMode: ThemeMode
        get() = runCatching { ThemeMode.valueOf(sp.getString("theme", "SYSTEM")!!) }.getOrDefault(ThemeMode.SYSTEM)
        set(value) = sp.edit().putString("theme", value.name).apply()

    private companion object {
        const val MAX_READ = 3000
    }
}
