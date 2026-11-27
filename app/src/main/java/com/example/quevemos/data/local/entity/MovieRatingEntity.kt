package com.example.quevemos.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Entidad Room que almacena la calificación (1..5 estrellas) y reseña breve de cada perfil por película.
 */
@Entity(
    tableName = "movie_ratings",
    primaryKeys = ["profileId", "movieId"],
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"]), Index(value = ["movieId"])]
)
data class MovieRatingEntity(
    val profileId: Int,
    val movieId: Int,
    val rating: Int,
    val review: String,
    val updatedAt: Long
)
