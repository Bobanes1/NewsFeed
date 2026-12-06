package com.newsfeed.app.data

import org.json.JSONArray
import org.json.JSONObject

/** Ein Nachrichtenportal bzw. ein RSS/Atom-Feed. */
data class Source(
    val id: String,
    val name: String,
    val feedUrl: String,
    val category: String,
    /** ARGB-Farbe für den Avatar. */
    val color: Long,
    val custom: Boolean = false,
) {
    val host: String
        get() = runCatching { java.net.URI(feedUrl).host?.removePrefix("www.") }.getOrNull() ?: feedUrl

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("feedUrl", feedUrl)
        .put("category", category)
        .put("color", color)

    companion object {
        fun fromJson(o: JSONObject) = Source(
            id = o.getString("id"),
            name = o.getString("name"),
            feedUrl = o.getString("feedUrl"),
            category = o.optString("category", "Eigene"),
            color = o.optLong("color", 0xFF607D8B),
            custom = true,
        )
    }
}

/** Ein einzelner Artikel aus einem Feed. */
data class Article(
    /** Eindeutig: der Link des Artikels. */
    val id: String,
    val sourceId: String,
    val sourceName: String,
    val title: String,
    val summary: String,
    val content: String,
    val link: String,
    val imageUrl: String?,
    val publishedAt: Long,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("sourceId", sourceId)
        .put("sourceName", sourceName)
        .put("title", title)
        .put("summary", summary)
        .put("content", content)
        .put("link", link)
        .put("imageUrl", imageUrl ?: JSONObject.NULL)
        .put("publishedAt", publishedAt)

    companion object {
        fun fromJson(o: JSONObject) = Article(
            id = o.getString("id"),
            sourceId = o.getString("sourceId"),
            sourceName = o.getString("sourceName"),
            title = o.getString("title"),
            summary = o.optString("summary", ""),
            content = o.optString("content", ""),
            link = o.getString("link"),
            imageUrl = if (o.isNull("imageUrl")) null else o.optString("imageUrl"),
            publishedAt = o.optLong("publishedAt", 0L),
        )
    }
}

@JvmName("articlesToJson")
fun List<Article>.toJsonString(): String {
    val arr = JSONArray()
    forEach { arr.put(it.toJson()) }
    return arr.toString()
}

fun parseArticles(json: String?): List<Article> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
        val arr = JSONArray(json)
        (0 until arr.length()).mapNotNull { i -> runCatching { Article.fromJson(arr.getJSONObject(i)) }.getOrNull() }
    }.getOrDefault(emptyList())
}

@JvmName("sourcesToJson")
fun List<Source>.toJsonString(): String {
    val arr = JSONArray()
    forEach { arr.put(it.toJson()) }
    return arr.toString()
}

fun parseSources(json: String?): List<Source> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
        val arr = JSONArray(json)
        (0 until arr.length()).mapNotNull { i -> runCatching { Source.fromJson(arr.getJSONObject(i)) }.getOrNull() }
    }.getOrDefault(emptyList())
}
