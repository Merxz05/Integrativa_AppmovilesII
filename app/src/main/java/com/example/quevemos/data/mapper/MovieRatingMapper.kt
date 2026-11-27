package com.example.quevemos.data.mapper

import com.example.quevemos.data.local.entity.MovieRatingEntity
import com.example.quevemos.domain.model.MovieRating

fun MovieRatingEntity.toDomain(): MovieRating {
    return MovieRating(
        profileId = profileId,
        movieId = movieId,
        rating = rating,
        review = review,
        updatedAt = updatedAt
    )
}

fun MovieRating.toEntity(): MovieRatingEntity {
    return MovieRatingEntity(
        profileId = profileId,
        movieId = movieId,
        rating = rating,
        review = review,
        updatedAt = updatedAt
    )
}
