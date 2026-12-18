package com.showstream.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Guardamos los géneros en un String separado por comas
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
