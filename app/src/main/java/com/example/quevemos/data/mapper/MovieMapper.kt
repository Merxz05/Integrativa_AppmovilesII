package com.example.quevemos.data.mapper

import com.example.quevemos.data.remote.dto.MovieDto
import com.example.quevemos.domain.model.Movie

private const val TMDB_IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500"

/**
 * Función de extensión para transformar un DTO de red a una entidad de Dominio.
 * Centraliza la construcción de la URL absoluta del póster para liberar a la UI de conocer detalles de TMDB.
 */
fun MovieDto.toDomain(): Movie {
    return Movie(
        id = id,
        title = title,
        overview = overview,
        fullPosterUrl = posterPath?.let { "$TMDB_IMAGE_BASE_URL$it" }.orEmpty(),
        releaseDate = releaseDate.orEmpty(),
        voteAverage = voteAverage,
        genreIds = genreIds ?: emptyList()
    )
}
