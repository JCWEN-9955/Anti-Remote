package com.monuk7735.nope.remote

import com.monuk7735.nope.remote.integrated.UpdateChannel
import com.monuk7735.nope.remote.service.ArchiveExtractor
import com.monuk7735.nope.remote.service.UpdateChecker
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DownloadsTest {

    @Rule
    @JvmField
    val folder = TemporaryFolder()

    private fun zip(vararg files: Pair<String, ByteArray>) = ByteArrayInputStream(
        ByteArrayOutputStream().also { bytes ->
            ZipOutputStream(bytes).use { zip ->
                for ((name, content) in files) {
                    zip.putNextEntry(ZipEntry(name))
                    zip.write(content)
                }
            }
        }.toByteArray(),
    )

    @Test
    fun extractsOnlyWantedFiles() {
        val target = folder.newFolder("target")
        val extractor = ArchiveExtractor(target, filter = { it.endsWith(".ir") })
        extractor.unzip(zip("a/b/tv.ir" to byteArrayOf(1), "a/readme.md" to byteArrayOf(2)))
        assertTrue(File(target, "a/b/tv.ir").isFile)
        assertFalse(File(target, "a/readme.md").exists())
        assertEquals(1, extractor.fileCount)
    }

    @Test
    fun refusesEntriesOutsideOfTheTarget() {
        val target = folder.newFolder("safe")
        for (name in listOf("../evil.ir", "a/../../evil.ir", "/evil.ir", "a\\..\\..\\evil.ir")) {
            assertThrows(name, IOException::class.java) {
                ArchiveExtractor(target).unzip(zip(name to byteArrayOf(1)))
            }
        }
        assertFalse(File(folder.root, "evil.ir").exists())
    }

    @Test
    fun stopsArchivesThatGrowTooLarge() {
        val bomb = zip("big.ir" to ByteArray(200_000))
        assertThrows(IOException::class.java) {
            ArchiveExtractor(folder.newFolder("bomb"), maxTotalBytes = 100_000).unzip(bomb)
        }
        val many = zip(*Array(20) { "$it.ir" to byteArrayOf(1) })
        assertThrows(IOException::class.java) {
            ArchiveExtractor(folder.newFolder("many"), maxFiles = 10).unzip(many)
        }
    }

    @Test
    fun versionsAreComparedNumerically() {
        assertTrue(UpdateChecker.compareVersions("1.10.0", "1.9.3") > 0)
        assertTrue(UpdateChecker.compareVersions("1.2.0-beta1", "1.2.0") < 0)
        assertEquals(0, UpdateChecker.compareVersions("1.2", "1.2.0"))
    }

    @Test
    fun updateCheckHonoursTheChannel() {
        val json = """[{"tag_name":"v2.0.0-beta1","prerelease":true,"draft":false},
            {"tag_name":"v9.9.9","prerelease":false,"draft":true},
            {"tag_name":"v1.2.0","prerelease":false,"draft":false}]"""
        fun check(version: String, channel: UpdateChannel) =
            UpdateChecker.evaluate(json, version, channel)
        assertEquals(
            UpdateChecker.Result.Available("1.2.0"),
            check("1.1.0", UpdateChannel.STABLE),
        )
        assertEquals(
            UpdateChecker.Result.Available("2.0.0-beta1"),
            check("1.2.0", UpdateChannel.BETA),
        )
        assertEquals(UpdateChecker.Result.UpToDate, check("1.2.0", UpdateChannel.STABLE))
    }
}
