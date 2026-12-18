package com.showstream.app.data.remote

import com.showstream.app.data.remote.dto.ShowDto
import retrofit2.http.GET

/** Endpoints de la API pública de TV Maze (no requiere autenticación). */
interface TvMazeApi {

    /** GET https://api.tvmaze.com/shows → primera página del catálogo (unas 250 series). */
    @GET("shows")
    suspend fun getShows(): List<ShowDto>
}
