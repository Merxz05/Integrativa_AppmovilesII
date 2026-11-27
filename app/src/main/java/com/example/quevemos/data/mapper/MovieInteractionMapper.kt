package com.example.quevemos.data.mapper

import com.example.quevemos.data.local.entity.MovieInteractionEntity
import com.example.quevemos.domain.model.LikedMovie
import com.example.quevemos.domain.model.MovieInteraction
import com.example.quevemos.domain.model.MovieSentiment

fun MovieInteractionEntity.toDomain(): MovieInteraction {
    val parsedSentiment = runCatching { MovieSentiment.valueOf(sentiment) }
        .getOrDefault(MovieSentiment.NONE)
    return MovieInteraction(
        profileId = profileId,
        movieId = movieId,
        title = title,
        posterUrl = posterUrl,
        genreIds = genreIds,
        sentiment = parsedSentiment,
        isWatched = isWatched
    )
}

fun MovieInteraction.toEntity(): MovieInteractionEntity {
    return MovieInteractionEntity(
        profileId = profileId,
        movieId = movieId,
        title = title,
        posterUrl = posterUrl,
        genreIds = genreIds,
        sentiment = sentiment.name,
        isWatched = isWatched
    )
}

fun MovieInteraction.toLikedMovie(): LikedMovie {
    return LikedMovie(
        profileId = profileId,
        movieId = movieId,
        title = title,
        posterUrl = posterUrl,
        genreIds = genreIds
    )
}
