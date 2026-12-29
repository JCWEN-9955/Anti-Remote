package com.monuk7735.nope.remote.repository

import android.util.Base64
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.infrared.patterns.IRPatternType
import com.monuk7735.nope.remote.service.RepoDownloadManager.RepositoryInfo
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.GZIPInputStream
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** ysard/mi_remote_database: JSON files as `number_type/brand_number.json`. */
class MiRemoteDatabase(private val directory: File) : IrDatabase {
    override val info = RepositoryInfo.MI_REMOTE

    private val root: File
        get() = File(directory, "database_dump").takeIf { it.isDirectory } ?: directory

    override fun isInstalled(): Boolean = root.subdirectories().isNotEmpty()

    override suspend fun types(): List<String> = withContext(Dispatchers.IO) {
        root.subdirectories().map { typeName(it) }.distinct().sortedBy { it.lowercase() }
    }

    override suspend fun brands(type: String): List<String> = withContext(Dispatchers.IO) {
        filesOf(type).map { brandName(it) }.distinct().sortedBy { it.lowercase() }
    }

    override suspend fun remotes(
        type: String,
        brand: String,
        onProgress: ProgressListener,
    ): List<IrRemote> = withContext(Dispatchers.IO) {
        val files = filesOf(type).filter { brandName(it).equals(brand, ignoreCase = true) }
        val entries = files.flatMap { file ->
            val others = runCatching {
                JSONObject(file.readText()).optJSONObject("data")?.optJSONArray("others")
            }.getOrNull() ?: JSONArray()
            (0 until others.length()).mapNotNull { others.optJSONObject(it) }
        }
        val cipher = Cipher.getInstance("AES/ECB/NoPadding").apply {
            init(Cipher.DECRYPT_MODE, FORMAT_KEY)
        }
        entries.mapIndexedNotNull { index, entry ->
            ensureActive()
            onProgress(index + 1, entries.size)
            val buttons = readButtons(entry, cipher)
            if (buttons.isEmpty()) {
                null
            } else {
                val model = entry.optString("name").ifBlank { entry.optString("model") }
                IrRemote(type, brand, model.ifBlank { brand }, buttons)
            }
        }
    }

    private fun readButtons(entry: JSONObject, cipher: Cipher): Map<String, IRPattern> {
        val keys = entry.optJSONObject("key") ?: return emptyMap()
        val frequency = entry.optInt("frequency", DEFAULT_FREQUENCY)
            .takeIf { it > 0 } ?: DEFAULT_FREQUENCY
        return buildMap {
            for (name in keys.keys()) {
                val timings = runCatching { decodeTimings(keys.getString(name), cipher) }
                    .getOrDefault(emptyList())
                if (timings.isNotEmpty()) {
                    put(
                        name.uppercase(),
                        IRPattern(IRPatternType.Intervals, frequency, timings.toIntArray()),
                    )
                }
            }
        }
    }

    private fun filesOf(type: String): List<File> =
        root.subdirectories().filter { typeName(it) == type }
            .flatMap { it.filesWithExtension("json") }

    /** `10_Cable _ Satellite box` becomes `Cable Satellite box`. */
    private fun typeName(directory: File): String =
        directory.name.substringAfter('_').split('_', ' ').filter { it.isNotEmpty() }
            .joinToString(" ")

    /** `Xiaomi_153` becomes `Xiaomi`. */
    private fun brandName(file: File): String {
        val name = file.nameWithoutExtension
        val suffix = name.substringAfterLast('_', "")
        val isNumbered = suffix.isNotEmpty() && suffix.all { it.isDigit() }
        return if (isNumbered) name.substringBeforeLast('_') else name
    }

    private fun decodeTimings(value: String, cipher: Cipher): List<Int> {
        if (value.isBlank()) return emptyList()
        // Plain text such as "7&&4453,4453,539,1629"
        if (',' in value) {
            val timings =
                value.substringAfterLast('&').split(',').mapNotNull { it.trim().toIntOrNull() }
            if (timings.size >= 4) return timings
        }
        return decodeHexFrame(value) ?: decrypt(value, cipher)
    }

    /** Short frames such as `064DB2FD0200FF`: a length byte followed by the payload. */
    private fun decodeHexFrame(value: String): List<Int>? {
        val isHex = value.length >= 4 &&
            value.length % 2 == 0 &&
            value.all { it.isDigit() || it in 'A'..'F' || it in 'a'..'f' }
        if (!isHex) return null
        val bytes = value.chunked(2).map { it.toInt(16) }
        val length = bytes.first()
        if (length == 0 || length >= bytes.size) return null
        return buildList {
            add(4453)
            add(4453)
            for (byte in bytes.subList(1, 1 + length)) {
                for (bit in 0 until 8) {
                    add(540)
                    add(if ((byte shr bit) and 1 == 1) 1620 else 540)
                }
            }
            add(540)
            add(5000)
        }
    }

    private fun decrypt(value: String, cipher: Cipher): List<Int> {
        val compressed = cipher.doFinal(Base64.decode(value, Base64.DEFAULT))
        val json = GZIPInputStream(ByteArrayInputStream(compressed)).bufferedReader().use {
            val buffer = CharArray(MAX_SIGNAL_CHARS)
            var length = 0
            while (length < buffer.size) {
                val read = it.read(buffer, length, buffer.size - length)
                if (read < 0) break
                length += read
            }
            String(buffer, 0, length)
        }
        val array = JSONArray(json)
        return List(array.length()) { array.getInt(it) }
    }

    private companion object {
        const val DEFAULT_FREQUENCY = 38000
        const val MAX_SIGNAL_CHARS = 64 * 1024

        /** Part of the public file format, not a secret. See SECURITY.md. */
        val FORMAT_KEY = SecretKeySpec("fd7e915003168929c1a9b0ec32a60788".toByteArray(), "AES")
    }
}
