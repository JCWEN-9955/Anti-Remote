package com.monuk7735.nope.remote.service

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.zip.ZipInputStream
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.xz.XZCompressorInputStream

/**
 * Extracts archives into [target] without trusting them: entries cannot leave the directory, links
 * are ignored, and both the number of files and their total size are limited.
 */
class ArchiveExtractor(
    private val target: File,
    private val filter: (String) -> Boolean = { true },
    private val maxTotalBytes: Long = MAX_TOTAL_BYTES,
    private val maxFiles: Int = MAX_FILES,
    private val checkCancelled: () -> Unit = {},
) {
    private val buffer = ByteArray(BUFFER_BYTES)
    private val createdDirectories = HashSet<File>()
    private var totalBytes = 0L

    var fileCount = 0
        private set

    fun unzip(input: InputStream) = ZipInputStream(input.buffered(BUFFER_BYTES)).use { zip ->
        generateSequence { zip.nextEntry }.forEach { entry ->
            if (!entry.isDirectory) extract(entry.name, zip)
        }
    }

    fun untarXz(input: InputStream) {
        val xz = XZCompressorInputStream(input.buffered(BUFFER_BYTES), false, XZ_MEMORY_LIMIT_KIB)
        TarArchiveInputStream(xz).use { tar ->
            generateSequence { tar.nextEntry }.forEach { entry ->
                if (entry.isFile && !entry.isSymbolicLink && !entry.isLink) {
                    extract(entry.name, tar)
                }
            }
        }
    }

    private fun extract(name: String, input: InputStream) {
        checkCancelled()
        val file = resolve(name)
        if (!filter(name)) return
        if (++fileCount > maxFiles) throw IOException("The archive contains too many files")

        file.parentFile?.let { if (createdDirectories.add(it)) it.mkdirs() }
        file.outputStream().use { output ->
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                totalBytes += read
                if (totalBytes > maxTotalBytes) throw IOException("The archive is too large")
                output.write(buffer, 0, read)
            }
        }
    }

    /** Checks the path itself, so nothing has to be looked up on disk for every entry. */
    private fun resolve(name: String): File {
        val segments = name.split('/', '\\')
        if (name.startsWith("/") || segments.any { it == ".." } || name.contains('\u0000')) {
            throw IOException("Entry outside of the target directory: $name")
        }
        return File(target, segments.filter { it.isNotEmpty() && it != "." }.joinToString("/"))
    }

    companion object {
        private const val BUFFER_BYTES = 64 * 1024
        private const val XZ_MEMORY_LIMIT_KIB = 128 * 1024
        const val MAX_TOTAL_BYTES = 2_000_000_000L
        const val MAX_FILES = 500_000
    }
}
