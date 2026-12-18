package com.showstream.app.data.mapper

import com.showstream.app.data.local.ShowEntity
import com.showstream.app.data.remote.dto.ShowDto
import com.showstream.app.domain.model.Show
import com.showstream.app.util.HtmlCleaner

/**
 * Conversión de datos entre capas:
 *   API (ShowDto) → base de datos (ShowEntity) → UI (Show)
 * Aquí limpiamos el HTML del resumen y aplanamos los objetos anidados del JSON.
 */
fun ShowDto.toEntity(): ShowEntity = ShowEntity(
    id = id,
    name = name.orEmpty(),
    imageMedium = image?.medium,
    imageOriginal = image?.original ?: image?.medium,
    genres = genres.orEmpty().joinToString(", "),
    premiered = premiered,
    status = status,
    language = language,
    rating = rating?.average,
    // Algunas series no tienen cadena de TV pero sí plataforma web (ej. Netflix)
    network = network?.name ?: webChannel?.name,
    runtime = runtime,
    summary = summary?.let { HtmlCleaner.clean(it) },
    officialSite = officialSite?.takeIf { it.isNotBlank() }
)

fun ShowEntity.toDomain(): Show = Show(
    id = id,
    name = name,
    imageMedium = imageMedium,
    imageOriginal = imageOriginal,
    genres = genres,
    premiered = premiered,
    status = status,
    language = language,
    rating = rating,
    network = network,
    runtime = runtime,
    summary = summary,
    officialSite = officialSite
)
