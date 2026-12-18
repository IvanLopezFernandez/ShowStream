package com.showstream.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla "shows" de Room. Guardamos todo lo que necesitan la lista Y el detalle,
 * así el detalle también funciona sin conexión.
 * Los géneros se guardan como texto ("Drama, Thriller") para no necesitar un TypeConverter.
 */
@Entity(tableName = "shows")
data class ShowEntity(
    @PrimaryKey val id: Int,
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
