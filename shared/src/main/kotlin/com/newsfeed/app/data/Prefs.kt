package com.newsfeed.app.data

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * Persistente Einstellungen: Quellen, Lesezeichen, Gelesen-Status, Design.
 * Gespeichert als JSON-Datei, damit derselbe Code auf Android und dem Desktop läuft.
 */
class Prefs(dataDir: File) {
    private val file = File(dataDir, "settings.json")
    private val json: JSONObject = load()

    private fun load(): JSONObject =
        runCatching { if (file.exists()) JSONObject(file.readText()) else JSONObject() }.getOrDefault(JSONObject())

    private fun save() {
        runCatching {
            file.parentFile?.mkdirs()
            val tmp = File(file.parentFile, file.name + ".tmp")
            tmp.writeText(json.toString())
            if (!tmp.renameTo(file)) {
                file.writeText(json.toString())
                tmp.delete()
            }
        }
    }

    private fun put(key: String, value: Any?) = synchronized(json) {
        json.put(key, value ?: JSONObject.NULL)
        save()
    }

    private fun stringList(key: String): List<String>? {
        val arr = json.optJSONArray(key) ?: return null
        return (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotEmpty() }
    }

    var onboardingDone: Boolean
        get() = json.optBoolean("onboarding_done", false)
        set(value) = put("onboarding_done", value)

    /** `null`, solange der Nutzer noch nie eine Auswahl gespeichert hat. */
    var selectedIds: Set<String>?
        get() = stringList("selected")?.toSet()
        set(value) = put("selected", value?.let { JSONArray(it.toList()) })

    var customSources: List<Source>
        get() = parseSources(json.optJSONArray("custom_sources")?.toString())
        set(value) = put("custom_sources", JSONArray(value.toJsonString()))

    var bookmarks: List<Article>
        get() = parseArticles(json.optJSONArray("bookmarks")?.toString())
        set(value) = put("bookmarks", JSONArray(value.toJsonString()))

    var readIds: Set<String>
        get() = stringList("read")?.toCollection(LinkedHashSet()) ?: emptySet()
        set(value) = put("read", JSONArray(value.toList().takeLast(MAX_READ)))

    var themeMode: ThemeMode
        get() = runCatching { ThemeMode.valueOf(json.optString("theme", "SYSTEM")) }.getOrDefault(ThemeMode.SYSTEM)
        set(value) = put("theme", value.name)

    private companion object {
        const val MAX_READ = 3000
    }
}
