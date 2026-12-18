package com.showstream.app.data.remote

import com.showstream.app.data.remote.dto.ShowDto
import retrofit2.http.GET

interface TvMazeApi {

    @GET("shows")
    suspend fun getShows(): List<ShowDto>
}
