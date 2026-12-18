package com.showstream.app.data.mapper

import com.showstream.app.data.local.ShowEntity
import com.showstream.app.data.remote.dto.ShowDto
import com.showstream.app.domain.model.Show
import com.showstream.app.util.HtmlCleaner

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
    // Algunas series vienen con webChannel en vez de network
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
