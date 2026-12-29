package com.monuk7735.nope.remote.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.monuk7735.nope.remote.models.database.RemoteDataDBModel
import kotlinx.coroutines.flow.Flow

@Dao
interface RemoteDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addRemote(remoteDB: RemoteDataDBModel): Long

    @Query("SELECT * FROM remotes ORDER BY id")
    fun getAllRemotes(): Flow<List<RemoteDataDBModel>>

    /** Emits null after the remote was deleted. */
    @Query("SELECT * FROM remotes WHERE id = :id")
    fun getRemote(id: Int): Flow<RemoteDataDBModel?>

    @Update
    suspend fun updateRemote(remoteDB: RemoteDataDBModel)

    @Delete
    suspend fun deleteRemote(remoteDB: RemoteDataDBModel)
}
