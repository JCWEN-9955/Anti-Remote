package com.monuk7735.nope.remote.repository

import com.monuk7735.nope.remote.infrared.IrCsvParser
import com.monuk7735.nope.remote.infrared.patterns.IRPatternDecoder
import com.monuk7735.nope.remote.service.RepoDownloadManager.RepositoryInfo
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** probonopd/irdb: CSV files listed in an index as `brand/type/device,subdevice.csv`. */
class ProbonopdDatabase(directory: File) : IrDatabase {
    override val info = RepositoryInfo.PROBONOPD

    private val codes = listOf(File(directory, "irdb-master/codes"), File(directory, "codes"))
        .let { candidates -> candidates.firstOrNull { it.isDirectory } ?: candidates.first() }

    /** File names by type, then brand. */
    private val index: Map<String, Map<String, List<String>>> by lazy { readIndex() }

    override fun isInstalled(): Boolean = File(codes, "index").isFile

    private fun readIndex(): Map<String, Map<String, List<String>>> {
        if (!isInstalled()) return emptyMap()
        val result = HashMap<String, HashMap<String, MutableList<String>>>()
        File(codes, "index").forEachLine { line ->
            val parts = line.trim().split('/')
            if (parts.size >= 3 && parts[0].isNotBlank()) {
                result.getOrPut(parts[1]) { HashMap() }
                    .getOrPut(parts[0]) { ArrayList() }
                    .add(line.trim())
            }
        }
        return result
    }

    override suspend fun types(): List<String> = withContext(Dispatchers.IO) {
        index.keys.sortedBy { it.lowercase() }
    }

    override suspend fun brands(type: String): List<String> = withContext(Dispatchers.IO) {
        index[type]?.keys.orEmpty().sortedBy { it.lowercase() }
    }

    override suspend fun remotes(
        type: String,
        brand: String,
        onProgress: ProgressListener,
    ): List<IrRemote> = withContext(Dispatchers.IO) {
        val files = index[type]?.get(brand).orEmpty()
        var unsupported: IrCsvParser.UnsupportedProtocolException? = null
        val remotes = files.mapIndexedNotNull { position, path ->
            ensureActive()
            onProgress(position + 1, files.size)
            val hexCodes = try {
                IrCsvParser.parseCsvAndGenerateHex(File(codes, path).readText())
            } catch (e: IrCsvParser.UnsupportedProtocolException) {
                unsupported = e
                emptyMap()
            } catch (_: java.io.IOException) {
                emptyMap()
            }
            val buttons = hexCodes.toButtons()
            if (buttons.isEmpty()) {
                null
            } else {
                IrRemote(type, brand, File(path).nameWithoutExtension, buttons)
            }
        }
        if (remotes.isEmpty()) unsupported?.let { throw it }
        remotes
    }

    private fun Map<String, String>.toButtons() = buildMap {
        for ((name, hex) in this@toButtons) {
            if (name.isBlank()) continue
            IRPatternDecoder.decodeOrNull(hex)?.let { put(name.uppercase(), it) }
        }
    }
}
