package com.monuk7735.nope.remote.service

import android.content.Context
import android.util.Log
import com.monuk7735.nope.remote.repository.IrDatabase
import java.io.File
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class DownloadState {
    IDLE,
    DOWNLOADING,
    EXTRACTING,
    INSTALLED,
    ERROR,
    ;

    val isRunning: Boolean get() = this == DOWNLOADING || this == EXTRACTING
}

data class RepoState(
    val state: DownloadState = DownloadState.IDLE,
    /** Between 0 and 1, or null while the size is unknown. */
    val progress: Float? = null,
    val error: String? = null,
)

/** Shared between the download service and the screens that show its progress. */
object RepoDownloadManager {
    enum class DownloadMode { ZIP_ARCHIVE, DIRECT_FILE, TAR_XZ }

    /**
     * The only sources the service ever downloads from.
     *
     * [contentFilter] tells which files of an archive are needed. Leaving out the rest saves
     * most of the time and space.
     */
    enum class RepositoryInfo(
        val title: String,
        val directoryName: String,
        val url: String,
        val displayUrl: String,
        val mode: DownloadMode,
        val contentFilter: (String) -> Boolean = { true },
    ) {
        PROBONOPD(
            "IRDB by Probonopd",
            "irdb_probonopd",
            "https://github.com/probonopd/irdb/archive/refs/heads/master.zip",
            "https://github.com/probonopd/irdb",
            DownloadMode.ZIP_ARCHIVE,
            { it.contains("/codes/") },
        ),
        IREXT(
            "IRDB by IREXT",
            "irdb_irext",
            "https://github.com/irext/database/raw/master/db/irext_db_20260929_sqlite3.db",
            "https://github.com/irext/database",
            DownloadMode.DIRECT_FILE,
        ),
        MI_REMOTE(
            "Mi Remote Database",
            "mi_remote_dump",
            "https://github.com/ysard/mi_remote_database/releases/download/v2.1/database_dump.tar.xz",
            "https://github.com/ysard/mi_remote_database",
            DownloadMode.TAR_XZ,
            { it.endsWith(".json") },
        ),
        FLIPPER_IRDB(
            "Flipper-IRDB",
            "flipper_irdb",
            "https://github.com/Lucaslhm/Flipper-IRDB/archive/refs/heads/main.zip",
            "https://github.com/Lucaslhm/Flipper-IRDB",
            DownloadMode.ZIP_ARCHIVE,
            { it.endsWith(".ir") },
        ),
        FLIPPER_DEVICES_IRDB(
            "Flipper Devices IRDB",
            "flipper_devices_irdb",
            "https://github.com/flipperdevices/IRDB/archive/refs/heads/dev.zip",
            "https://github.com/flipperdevices/IRDB",
            DownloadMode.ZIP_ARCHIVE,
            { it.endsWith(".ir") },
        ),
        ;

        companion object {
            fun fromDirectory(directory: String): RepositoryInfo? =
                entries.find { it.directoryName == directory }
        }
    }

    private const val TAG = "RepoDownloadManager"
    private const val MAX_LOG_LINES = 200

    private val _states = MutableStateFlow<Map<RepositoryInfo, RepoState>>(emptyMap())
    val states: StateFlow<Map<RepositoryInfo, RepoState>> = _states.asStateFlow()

    private val _log = MutableStateFlow<List<String>>(emptyList())
    val log: StateFlow<List<String>> = _log.asStateFlow()

    internal fun updateState(info: RepositoryInfo, state: RepoState) {
        _states.update { it + (info to state) }
    }

    fun log(message: String) {
        Log.d(TAG, message)
        _log.update { (it + message).takeLast(MAX_LOG_LINES) }
    }

    /** Looks at the disk once and fills in what is installed. Call it off the main thread. */
    fun refreshInstalled(context: Context) {
        for (database in IrDatabase.all(context)) {
            if (_states.value[database.info]?.state?.isRunning == true) continue
            resetState(context, database.info)
        }
    }

    /** After a cancelled update the database from before is still there. */
    internal fun resetState(context: Context, info: RepositoryInfo) {
        val isInstalled = IrDatabase.all(context).any { it.info == info && it.isInstalled() }
        val state = if (isInstalled) DownloadState.INSTALLED else DownloadState.IDLE
        updateState(info, RepoState(state))
    }

    /** Call it off the main thread. */
    fun delete(context: Context, info: RepositoryInfo) {
        deleteTree(IrDatabase.directory(context, info))
        updateState(info, RepoState(DownloadState.IDLE))
        log("Deleted ${info.title}")
    }

    /** Earlier versions marked their files read-only, which would block the deletion. */
    internal fun deleteTree(directory: File) {
        if (!directory.exists()) return
        directory.walkTopDown().onEnter { it.setWritable(true) || true }.forEach { _ -> }
        directory.deleteRecursively()
    }

    internal fun formatMegabytes(bytes: Long): String =
        String.format(Locale.ROOT, "%.1f MB", bytes / 1_000_000.0)
}
