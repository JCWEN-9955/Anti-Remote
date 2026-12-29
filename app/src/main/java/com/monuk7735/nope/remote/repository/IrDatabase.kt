package com.monuk7735.nope.remote.repository

import android.content.Context
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.service.RepoDownloadManager.RepositoryInfo
import java.io.File

/** One remote found in a community database. */
data class IrRemote(
    val type: String,
    val brand: String,
    val model: String,
    val buttons: Map<String, IRPattern>,
)

/** Reports how many of the total items were read. */
typealias ProgressListener = (current: Int, total: Int) -> Unit

/** A community IR database that was downloaded to this phone. */
interface IrDatabase {
    val info: RepositoryInfo

    /** Cheap enough to call from any thread. */
    fun isInstalled(): Boolean

    suspend fun types(): List<String>
    suspend fun brands(type: String): List<String>
    suspend fun remotes(
        type: String,
        brand: String,
        onProgress: ProgressListener = { _, _ -> },
    ): List<IrRemote>

    companion object {
        fun directory(context: Context, info: RepositoryInfo): File =
            File(context.filesDir, "repos/${info.directoryName}")

        fun create(context: Context, info: RepositoryInfo): IrDatabase {
            val directory = directory(context, info)
            return when (info) {
                RepositoryInfo.PROBONOPD -> ProbonopdDatabase(directory)
                RepositoryInfo.IREXT -> IrextDatabase(directory)
                RepositoryInfo.MI_REMOTE -> MiRemoteDatabase(directory)
                RepositoryInfo.FLIPPER_IRDB,
                RepositoryInfo.FLIPPER_DEVICES_IRDB,
                -> FlipperDatabase(info, directory)
            }
        }

        fun all(context: Context): List<IrDatabase> =
            RepositoryInfo.entries.map { create(context.applicationContext, it) }
    }
}

internal fun File.subdirectories(): List<File> =
    listFiles { file -> file.isDirectory && !file.name.startsWith(".") }.orEmpty().toList()

internal fun File.filesWithExtension(extension: String): List<File> =
    listFiles { file -> file.isFile && file.extension.equals(extension, ignoreCase = true) }
        .orEmpty()
        .sortedBy { it.name }
