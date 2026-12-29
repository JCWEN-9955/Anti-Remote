package com.monuk7735.nope.remote.repository

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.util.Log
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.infrared.patterns.IRPatternType
import com.monuk7735.nope.remote.service.RepoDownloadManager.RepositoryInfo
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** irext/database: a single SQLite file. */
class IrextDatabase(private val directory: File) : IrDatabase {
    override val info = RepositoryInfo.IREXT

    private fun databaseFile(): File? = directory.listFiles().orEmpty().firstOrNull {
        it.extension in setOf("db", "sqlite") && it.length() >= MIN_DATABASE_BYTES
    }

    override fun isInstalled(): Boolean = databaseFile() != null

    /** Opened for each query, because the file may be replaced by an update at any time. */
    private suspend fun <T> query(default: T, block: (SQLiteDatabase) -> T): T =
        withContext(Dispatchers.IO) {
            val file = databaseFile() ?: return@withContext default
            try {
                SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY)
                    .use(block)
            } catch (e: SQLiteException) {
                Log.w("IrextDatabase", "Cannot read the database", e)
                default
            }
        }

    private fun SQLiteDatabase.strings(sql: String, vararg args: String): List<String> =
        rawQuery(sql, args).use { cursor ->
            buildList { while (cursor.moveToNext()) cursor.getString(0)?.let { add(it) } }
        }

    override suspend fun types(): List<String> = query(emptyList()) {
        it.strings(
            "SELECT DISTINCT name_en FROM category WHERE name_en != 'AC' ORDER BY name_en",
        )
    }

    override suspend fun brands(type: String): List<String> = query(emptyList()) {
        it.strings(
            """
            SELECT DISTINCT b.name_en FROM brand b JOIN category c ON b.category_id = c.id
            WHERE c.name_en = ? AND length(b.name_en) > 0 ORDER BY b.name_en
            """,
            type,
        )
    }

    override suspend fun remotes(
        type: String,
        brand: String,
        onProgress: ProgressListener,
    ): List<IrRemote> {
        val context = kotlin.coroutines.coroutineContext
        return query(emptyList()) { db ->
            val buttonsByRemote = LinkedHashMap<String, MutableMap<String, IRPattern>>()
            db.rawQuery(REMOTES_QUERY, arrayOf(type, brand)).use { cursor ->
                val total = cursor.count
                while (cursor.moveToNext()) {
                    if (cursor.position % PROGRESS_STEP == 0) {
                        context.ensureActive()
                        onProgress(cursor.position, total)
                    }
                    val remote = cursor.getString(0) ?: continue
                    val key = cursor.getString(1) ?: continue
                    val timings = cursor.getString(2).orEmpty()
                        .split(',')
                        .mapNotNull { it.trim().toIntOrNull() }
                    if (timings.isEmpty()) continue
                    buttonsByRemote.getOrPut(remote) { LinkedHashMap() }[key.uppercase()] =
                        IRPattern(IRPatternType.Intervals, FREQUENCY, timings.toIntArray())
                }
            }
            buttonsByRemote.map { (model, buttons) -> IrRemote(type, brand, model, buttons) }
        }
    }

    private companion object {
        const val MIN_DATABASE_BYTES = 10 * 1024L
        const val PROGRESS_STEP = 50
        const val FREQUENCY = 38000
        const val REMOTES_QUERY = """
            SELECT ri.remote, dr.key_name, dr.key_value
            FROM decode_remote dr
            JOIN remote_index ri ON dr.remote_index_id = ri.id
            JOIN brand b ON ri.brand_id = b.id
            JOIN category c ON ri.category_id = c.id
            WHERE c.name_en = ? AND b.name_en = ? AND length(dr.key_name) > 0
            ORDER BY ri.remote
            """
    }
}
