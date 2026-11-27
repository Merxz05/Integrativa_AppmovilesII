package com.example.quevemos.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.quevemos.data.local.entity.MovieInteractionEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO para gestionar Me gusta, No me gusta y Películas vistas por perfil.
 */
@Dao
interface MovieInteractionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInteraction(interaction: MovieInteractionEntity)

    @Query("DELETE FROM movie_interactions WHERE profileId = :profileId AND movieId = :movieId")
    suspend fun deleteInteraction(profileId: Int, movieId: Int)

    @Query("SELECT * FROM movie_interactions WHERE profileId = :profileId AND movieId = :movieId LIMIT 1")
    suspend fun getInteraction(profileId: Int, movieId: Int): MovieInteractionEntity?

    @Query("SELECT * FROM movie_interactions WHERE profileId = :profileId")
    fun getInteractionsForProfile(profileId: Int): Flow<List<MovieInteractionEntity>>

    @Query("SELECT * FROM movie_interactions")
    fun getAllInteractions(): Flow<List<MovieInteractionEntity>>

    @Query("SELECT * FROM movie_interactions WHERE profileId IN (:profileIds)")
    suspend fun getInteractionsForProfiles(profileIds: List<Int>): List<MovieInteractionEntity>
}
