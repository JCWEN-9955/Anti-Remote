package com.monuk7735.nope.remote.repository

import com.monuk7735.nope.remote.database.WifiRemoteDao
import com.monuk7735.nope.remote.models.database.SavedTvDeviceDBModel
import kotlinx.coroutines.flow.Flow

class WifiRemoteRepository(private val wifiRemoteDao: WifiRemoteDao) {

    /** Created on first use, because it is not needed to save a device. */
    val allWifiRemotes: Flow<List<SavedTvDeviceDBModel>> by lazy {
        wifiRemoteDao.getAllWifiRemotesFlow()
    }

    fun getWifiRemoteByHostFlow(host: String): Flow<SavedTvDeviceDBModel?> =
        wifiRemoteDao.getWifiRemoteByHostFlow(host)

    /** Keeps the layout and the date of a device that is already known. */
    suspend fun saveWifiRemote(name: String, host: String, port: Int = 6466): Long {
        val existing = wifiRemoteDao.getWifiRemoteByHost(host)
        val tv = existing?.copy(name = name, port = port)
            ?: SavedTvDeviceDBModel(name = name, host = host, port = port)
        return wifiRemoteDao.insertOrUpdate(tv)
    }

    suspend fun saveLayout(tv: SavedTvDeviceDBModel) {
        wifiRemoteDao.insertOrUpdate(tv)
    }

    suspend fun deleteWifiRemote(tv: SavedTvDeviceDBModel) {
        wifiRemoteDao.deleteWifiRemote(tv)
    }
}
