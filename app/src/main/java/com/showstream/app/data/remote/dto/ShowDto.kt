package com.showstream.app.data.remote.dto

/**
 * DTO = objeto tal cual viene en el JSON de TV Maze. Solo declaramos los campos que usamos;
 * Gson ignora el resto. Casi todo es nullable porque la API puede devolver null.
 */
data class ShowDto(
    val id: Int,
    val name: String?,
    val language: String?,
    val genres: List<String>?,
    val status: String?,
    val runtime: Int?,
    val premiered: String?,
    val officialSite: String?,
    val rating: RatingDto?,
    val network: ChannelDto?,
    val webChannel: ChannelDto?,
    val image: ImageDto?,
    val summary: String?
)

data class RatingDto(val average: Double?)

/** Sirve tanto para "network" (cadena de TV) como para "webChannel" (plataforma online). */
data class ChannelDto(val name: String?)

data class ImageDto(
    val medium: String?,
    val original: String?
)
