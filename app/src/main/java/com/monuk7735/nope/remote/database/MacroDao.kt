package com.monuk7735.nope.remote.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.monuk7735.nope.remote.models.database.MacroDataDBModel
import kotlinx.coroutines.flow.Flow

@Dao
interface MacroDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addMacro(macro: MacroDataDBModel)

    @Query("SELECT * FROM macros ORDER BY id")
    fun getAllMacros(): Flow<List<MacroDataDBModel>>

    @Query("SELECT * FROM macros WHERE id = :id")
    suspend fun getMacro(id: Int): MacroDataDBModel?

    @Update
    suspend fun updateMacro(macro: MacroDataDBModel)

    @Delete
    suspend fun deleteMacro(macro: MacroDataDBModel)
}
