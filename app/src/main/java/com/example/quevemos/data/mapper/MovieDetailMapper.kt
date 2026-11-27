package com.example.quevemos.data.mapper

import com.example.quevemos.data.remote.dto.MovieDetailDto
import com.example.quevemos.data.remote.dto.WatchProviderDto
import com.example.quevemos.domain.model.CastMember
import com.example.quevemos.domain.model.Genre
import com.example.quevemos.domain.model.MovieDetail
import com.example.quevemos.domain.model.StreamingProvider

private const val POSTER_BASE_URL = "https://image.tmdb.org/t/p/w500"
private const val BACKDROP_BASE_URL = "https://image.tmdb.org/t/p/w780"
private const val PROFILE_BASE_URL = "https://image.tmdb.org/t/p/w185"
private const val LOGO_BASE_URL = "https://image.tmdb.org/t/p/w92"

fun MovieDetailDto.toDomain(preferredRegion: String = "CL"): MovieDetail {
    val allRegions = watchProviders?.results.orEmpty()
    val resolvedRegion = when {
        allRegions.containsKey(preferredRegion) -> preferredRegion
        allRegions.containsKey("ES") -> "ES"
        allRegions.containsKey("US") -> "US"
        else -> preferredRegion
    }
    val regionProviders = allRegions[resolvedRegion]

    val flatrate = regionProviders?.flatrate
        .orEmpty()
        .distinctBy { it.providerId }
        .map { it.toDomain() }

    val rentOrBuy = (regionProviders?.rent.orEmpty() + regionProviders?.buy.orEmpty())
        .distinctBy { it.providerId }
        .filterNot { provider -> flatrate.any { it.id == provider.providerId } }
        .map { it.toDomain() }

    val topCast = credits?.cast
        .orEmpty()
        .take(10)
        .map { member ->
            CastMember(
                id = member.id,
                name = member.name,
                character = member.character.orEmpty(),
                fullProfileUrl = member.profilePath?.let { "$PROFILE_BASE_URL$it" }.orEmpty()
            )
        }

    return MovieDetail(
        id = id,
        title = title,
        overview = overview.orEmpty(),
        fullPosterUrl = posterPath?.let { "$POSTER_BASE_URL$it" }.orEmpty(),
        fullBackdropUrl = backdropPath?.let { "$BACKDROP_BASE_URL$it" }.orEmpty(),
        releaseDate = releaseDate.orEmpty(),
        runtimeMinutes = runtime?.takeIf { it > 0 },
        voteAverage = voteAverage,
        genres = genres.orEmpty().map { Genre(id = it.id, name = it.name) },
        cast = topCast,
        streamingProviders = flatrate,
        rentOrBuyProviders = rentOrBuy,
        providerRegion = resolvedRegion
    )
}

private fun WatchProviderDto.toDomain(): StreamingProvider {
    return StreamingProvider(
        id = providerId,
        name = providerName,
        fullLogoUrl = logoPath?.let { "$LOGO_BASE_URL$it" }.orEmpty()
    )
}
