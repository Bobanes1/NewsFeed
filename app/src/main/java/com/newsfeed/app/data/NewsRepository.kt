package com.newsfeed.app.data

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

data class FetchResult(
    val articles: List<Article>,
    /** Namen der Quellen, die nicht geladen werden konnten. */
    val failed: List<String>,
)

class NewsRepository(context: Context) {

    private val cacheFile = File(context.filesDir, "articles_cache.json")

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    /** Lädt alle Feeds parallel (max. 6 gleichzeitig). */
    suspend fun fetchAll(sources: List<Source>): FetchResult = coroutineScope {
        val gate = Semaphore(6)
        val results = sources.map { source ->
            async {
                gate.withPermit {
                    try {
                        source to Result.success<List<Article>>(fetch(source))
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        source to Result.failure<List<Article>>(e)
                    }
                }
            }
        }.awaitAll()

        FetchResult(
            articles = results.flatMap { (_, r) -> r.getOrDefault(emptyList()) },
            failed = results.filter { it.second.isFailure }.map { it.first.name },
        )
    }

    private suspend fun fetch(source: Source): List<Article> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(source.feedUrl)
            .header("User-Agent", "Mozilla/5.0 (Android) NewsFeed/1.0")
            .header("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, */*")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val body = response.body ?: throw IOException("Leere Antwort")
            FeedParser.parse(body.byteStream(), source)
        }
    }

    /** Neue Artikel vorne einsortieren, Duplikate entfernen, pro Quelle begrenzen. */
    fun merge(old: List<Article>, fresh: List<Article>): List<Article> =
        (fresh + old)
            .distinctBy { it.id }
            .groupBy { it.sourceId }
            .flatMap { (_, list) -> list.sortedByDescending { it.publishedAt }.take(MAX_PER_SOURCE) }
            .sortedByDescending { it.publishedAt }

    suspend fun loadCache(): List<Article> = withContext(Dispatchers.IO) {
        if (cacheFile.exists()) parseArticles(runCatching { cacheFile.readText() }.getOrNull()) else emptyList()
    }

    suspend fun saveCache(articles: List<Article>) = withContext(Dispatchers.IO) {
        runCatching { cacheFile.writeText(articles.toJsonString()) }
        Unit
    }

    private companion object {
        const val MAX_PER_SOURCE = 40
    }
}
