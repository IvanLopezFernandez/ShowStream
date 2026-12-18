package com.showstream.app.domain.model

/**
 * Modelo que usa la interfaz. No depende ni de Retrofit (DTO) ni de Room (Entity):
 * si cambia la API o la base de datos, las pantallas no se enteran.
 */
data class Show(
    val id: Int,
    val name: String,
    val imageMedium: String?,
    val imageOriginal: String?,
    val genres: String,
    val premiered: String?,
    val status: String?,
    val language: String?,
    val rating: Double?,
    val network: String?,
    val runtime: Int?,
    val summary: String?,
    val officialSite: String?
)
