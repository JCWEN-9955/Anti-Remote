package com.monuk7735.nope.remote.service

import com.monuk7735.nope.remote.integrated.UpdateChannel
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONException

/** Asks GitHub for the latest release. Runs only when the user requests it. */
object UpdateChecker {
    private const val REPOSITORY = "JCWEN-9955/Anti-Remote"
    const val RELEASES_PAGE = "https://github.com/$REPOSITORY/releases"
    private const val API = "https://api.github.com/repos/$REPOSITORY/releases?per_page=10"

    sealed class Result {
        object UpToDate : Result()
        object Failed : Result()
        data class Available(val version: String) : Result()
    }

    suspend fun check(
        currentVersion: String,
        channel: UpdateChannel,
        client: OkHttpClient = OkHttpClient.Builder().callTimeout(15, TimeUnit.SECONDS).build(),
    ): Result = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(API)
                .header("User-Agent", RepoDownloadService.USER_AGENT)
                .header("Accept", "application/vnd.github+json")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext Result.Failed
                evaluate(response.body.string(), currentVersion, channel)
            }
        } catch (_: IOException) {
            Result.Failed
        } catch (_: JSONException) {
            Result.Failed
        }
    }

    internal fun evaluate(json: String, currentVersion: String, channel: UpdateChannel): Result {
        val releases = JSONArray(json)
        val latest = (0 until releases.length())
            .map { releases.getJSONObject(it) }
            .filterNot { it.optBoolean("draft") }
            .filter { channel == UpdateChannel.BETA || !it.optBoolean("prerelease") }
            .map { it.optString("tag_name").removePrefix("v") }
            .maxWithOrNull(::compareVersions)
        return if (latest != null && compareVersions(latest, currentVersion) > 0) {
            Result.Available(latest)
        } else {
            Result.UpToDate
        }
    }

    /** Orders `1.2.0-beta` before `1.2.0`, and `1.9` before `1.10`. */
    internal fun compareVersions(a: String, b: String): Int {
        fun numbers(version: String) =
            version.substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }

        val left = numbers(a)
        val right = numbers(b)
        for (index in 0 until maxOf(left.size, right.size)) {
            val difference = left.getOrElse(index) { 0 }.compareTo(right.getOrElse(index) { 0 })
            if (difference != 0) return difference
        }
        val aIsPre = '-' in a
        val bIsPre = '-' in b
        return when {
            aIsPre && bIsPre -> a.substringAfter('-').compareTo(b.substringAfter('-'))
            aIsPre -> -1
            bIsPre -> 1
            else -> 0
        }
    }
}
