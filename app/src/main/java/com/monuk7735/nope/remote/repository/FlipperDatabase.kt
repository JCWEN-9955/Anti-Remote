package com.monuk7735.nope.remote.repository

import com.monuk7735.nope.remote.infrared.FlipperIrParser
import com.monuk7735.nope.remote.service.RepoDownloadManager.RepositoryInfo
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** Lucaslhm/Flipper-IRDB and flipperdevices/IRDB: folders of `.ir` files as `type/brand/model`. */
class FlipperDatabase(override val info: RepositoryInfo, private val directory: File) :
    IrDatabase {

    private val root = when (info) {
        RepositoryInfo.FLIPPER_DEVICES_IRDB -> File(directory, "IRDB-dev/database/categories")
        else -> File(directory, "Flipper-IRDB-main")
    }

    override fun isInstalled(): Boolean = root.isDirectory

    override suspend fun types(): List<String> = withContext(Dispatchers.IO) {
        root.subdirectories()
            .filterNot { it.name in IGNORED_DIRECTORIES }
            .map { displayName(it) }
            .sortedBy { it.lowercase() }
    }

    override suspend fun brands(type: String): List<String> = withContext(Dispatchers.IO) {
        typeDirectory(type)?.subdirectories().orEmpty().map { it.name }.sortedBy { it.lowercase() }
    }

    override suspend fun remotes(
        type: String,
        brand: String,
        onProgress: ProgressListener,
    ): List<IrRemote> = withContext(Dispatchers.IO) {
        val brandDirectory = typeDirectory(type)?.subdirectories()?.firstOrNull { it.name == brand }
            ?: return@withContext emptyList()
        val files = brandDirectory.filesWithExtension("ir") +
            brandDirectory.subdirectories().flatMap { it.filesWithExtension("ir") } +
            convertedFiles(brand)

        files.mapIndexedNotNull { index, file ->
            ensureActive()
            onProgress(index + 1, files.size)
            val buttons = runCatching { FlipperIrParser.parse(file.readText()) }
                .getOrDefault(emptyMap())
            if (buttons.isEmpty()) {
                null
            } else {
                IrRemote(type, brand, file.nameWithoutExtension, buttons)
            }
        }
    }

    private fun typeDirectory(type: String): File? =
        root.subdirectories().firstOrNull { displayName(it) == type }

    /** Flipper-IRDB also ships converted Pronto files, sorted by the first letter of the brand. */
    private fun convertedFiles(brand: String): List<File> {
        val initial = brand.firstOrNull() ?: return emptyList()
        val group = if (initial.isDigit()) "0-9" else initial.uppercase()
        return File(root, "_Converted_/Pronto/$group/$brand").filesWithExtension("ir")
    }

    private fun displayName(directory: File) = directory.name.replace('_', ' ')

    private companion object {
        /** Air conditioners need protocols that carry their whole state, not single keys. */
        val IGNORED_DIRECTORIES = setOf("_Converted_", "ACs")
    }
}
