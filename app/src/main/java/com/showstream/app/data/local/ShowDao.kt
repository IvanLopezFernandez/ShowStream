package com.showstream.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Consultas a la tabla "shows".
 * Las funciones que devuelven Flow se vuelven a emitir solas cada vez que cambia la tabla:
 * por eso la UI se actualiza sola cuando guardamos datos nuevos de la API.
 */
@Dao
interface ShowDao {

    @Query("SELECT * FROM shows ORDER BY id ASC")
    fun observeAll(): Flow<List<ShowEntity>>

    @Query("SELECT * FROM shows WHERE id = :id")
    fun observeById(id: Int): Flow<ShowEntity?>

    // REPLACE: si la serie ya existía, se sobrescribe con los datos nuevos
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(shows: List<ShowEntity>)

    @Query("DELETE FROM shows")
    suspend fun deleteAll()
}
