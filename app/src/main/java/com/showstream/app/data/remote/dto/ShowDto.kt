package com.showstream.app.data.remote.dto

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

data class ChannelDto(val name: String?)

data class ImageDto(
    val medium: String?,
    val original: String?
)
