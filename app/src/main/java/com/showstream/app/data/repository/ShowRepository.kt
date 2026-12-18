package com.showstream.app.data.repository

import com.showstream.app.data.local.ShowDao
import com.showstream.app.data.mapper.toDomain
import com.showstream.app.data.mapper.toEntity
import com.showstream.app.data.remote.TvMazeApi
import com.showstream.app.domain.model.Show
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repositorio de series. La "fuente de verdad" es Room:
 *  - La UI SIEMPRE lee de la base de datos (observeShows / observeShow).
 *  - refreshShows() descarga de la API y guarda en Room; el Flow de Room avisa a la UI.
 * Así, si no hay conexión, se sigue viendo lo último que se guardó.
 */
class ShowRepository(
    private val api: TvMazeApi,
    private val dao: ShowDao
) {

    fun observeShows(): Flow<List<Show>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    fun observeShow(id: Int): Flow<Show?> =
        dao.observeById(id).map { it?.toDomain() }

    /** Lanza excepción (IOException, HttpException...) si falla; la gestiona el ViewModel. */
    suspend fun refreshShows() {
        val remoteShows = api.getShows()
        dao.insertAll(remoteShows.map { it.toEntity() })
    }

    suspend fun clearAll() {
        dao.deleteAll()
    }
}
