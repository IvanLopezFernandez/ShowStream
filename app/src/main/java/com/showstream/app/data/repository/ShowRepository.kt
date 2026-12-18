package com.showstream.app.data.repository

import com.showstream.app.data.local.ShowDao
import com.showstream.app.data.mapper.toDomain
import com.showstream.app.data.mapper.toEntity
import com.showstream.app.data.remote.TvMazeApi
import com.showstream.app.domain.model.Show
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

/** Resultado de descargar las series, para que la UI no dependa de las excepciones de Retrofit. */
enum class RefreshResult { SUCCESS, NETWORK_ERROR, SERVER_ERROR, UNKNOWN_ERROR }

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

    /** Descarga de la API y guarda en Room. Los errores se traducen aquí a un RefreshResult. */
    suspend fun refreshShows(): RefreshResult {
        return try {
            val remoteShows = api.getShows()
            dao.insertAll(remoteShows.map { it.toEntity() })
            RefreshResult.SUCCESS
        } catch (e: IOException) {
            RefreshResult.NETWORK_ERROR       // sin conexión, timeout...
        } catch (e: HttpException) {
            RefreshResult.SERVER_ERROR        // el servidor respondió 4xx / 5xx
        } catch (e: CancellationException) {
            throw e                           // la cancelación de la corrutina no se "traga"
        } catch (e: Exception) {
            RefreshResult.UNKNOWN_ERROR
        }
    }

    suspend fun clearAll() {
        dao.deleteAll()
    }
}
