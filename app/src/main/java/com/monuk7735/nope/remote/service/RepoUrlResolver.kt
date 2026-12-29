package com.monuk7735.nope.remote.service

import java.io.IOException
import okhttp3.OkHttpClient
import okhttp3.Request

/** IREXT publishes its database under a new, dated name each time. This finds the latest one. */
object RepoUrlResolver {

    private const val GITHUB_API_IREXT_DB_URL =
        "https://api.github.com/repos/irext/database/contents/db"
    private const val GITHUB_TREE_IREXT_DB_URL =
        "https://github.com/irext/database/tree/master/db"
    private const val RAW_IREXT_DB_BASE_URL =
        "https://github.com/irext/database/raw/master/db/"

    private val SQLITE_DB_REGEX = Regex("""irext_db_[0-9A-Za-z_]+_sqlite3\.db""")

    fun resolveLatestIrextDbUrl(
        client: OkHttpClient,
        fallbackUrl: String = RepoDownloadManager.RepositoryInfo.IREXT.url,
    ): String = resolveFrom(client, GITHUB_API_IREXT_DB_URL, "application/vnd.github.v3+json")
        ?: resolveFrom(client, GITHUB_TREE_IREXT_DB_URL, "text/html")
        ?: fallbackUrl

    internal fun parseDatabaseNames(text: String): List<String> = SQLITE_DB_REGEX.findAll(text)
        .map { it.value }
        .distinct()
        .sortedDescending()
        .toList()

    private fun resolveFrom(client: OkHttpClient, url: String, accept: String): String? = try {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", RepoDownloadService.USER_AGENT)
            .header("Accept", accept)
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            parseDatabaseNames(response.body.string()).firstOrNull()
                ?.let { RAW_IREXT_DB_BASE_URL + it }
        }
    } catch (_: IOException) {
        null
    }
}
