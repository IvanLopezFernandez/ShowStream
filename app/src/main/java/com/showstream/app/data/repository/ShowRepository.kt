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

enum class RefreshResult { SUCCESS, NETWORK_ERROR, SERVER_ERROR, UNKNOWN_ERROR }

// Room actúa como caché local para que la lista y el detalle funcionen offline
class ShowRepository(
    private val api: TvMazeApi,
    private val dao: ShowDao
) {

    fun observeShows(): Flow<List<Show>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    fun observeShow(id: Int): Flow<Show?> =
        dao.observeById(id).map { it?.toDomain() }

    suspend fun refreshShows(): RefreshResult {
        return try {
            val remoteShows = api.getShows()
            dao.insertAll(remoteShows.map { it.toEntity() })
            RefreshResult.SUCCESS
        } catch (e: IOException) {
            RefreshResult.NETWORK_ERROR
        } catch (e: HttpException) {
            RefreshResult.SERVER_ERROR
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            RefreshResult.UNKNOWN_ERROR
        }
    }

    suspend fun clearAll() {
        dao.deleteAll()
    }
}
