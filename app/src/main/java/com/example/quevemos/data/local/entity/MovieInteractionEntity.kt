package com.example.quevemos.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Entidad Room unificada para guardar películas que le gustan (LIKED),
 * no le gustan (DISLIKED) y ya vistas (isWatched) por cada perfil local.
 */
@Entity(
    tableName = "movie_interactions",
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
data class MovieInteractionEntity(
    val profileId: Int,
    val movieId: Int,
    val title: String,
    val posterUrl: String,
    val genreIds: List<Int>,
    val sentiment: String,
    val isWatched: Boolean
)
