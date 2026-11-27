package com.example.quevemos.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.quevemos.data.local.entity.MovieRatingEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO para gestionar calificaciones y reseñas breves locales por perfil y película.
 */
@Dao
interface MovieRatingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRating(rating: MovieRatingEntity)

    @Query("DELETE FROM movie_ratings WHERE profileId = :profileId AND movieId = :movieId")
    suspend fun deleteRating(profileId: Int, movieId: Int)

    @Query("SELECT * FROM movie_ratings WHERE movieId = :movieId ORDER BY updatedAt DESC")
    fun getRatingsForMovie(movieId: Int): Flow<List<MovieRatingEntity>>
}
