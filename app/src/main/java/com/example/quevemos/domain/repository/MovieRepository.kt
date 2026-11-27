package com.example.quevemos.domain.repository

import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.MovieDetail

/**
 * Contrato de Dominio para el repositorio de películas.
 * Abstrae las fuentes de datos (API remota, base de datos local Room, etc.)
 * y retorna tipos [Result] para un manejo robusto de éxito y error.
 */
interface MovieRepository {
    suspend fun getPopularMovies(page: Int = 1): Result<List<Movie>>

    suspend fun getMoviesByGenre(
        genreId: Int,
        page: Int = 1
    ): Result<List<Movie>>
    suspend fun searchMovies(query: String, page: Int = 1): Result<List<Movie>>

    suspend fun getMovieDetail(movieId: Int): Result<MovieDetail>

    /**
     * Obtiene un pool amplio de películas candidatas desde TMDB (/discover/movie, páginas 1 y 2)
     * para el algoritmo de consenso grupal, excluyendo películas ya vistas/rechazadas y categorías excluidas hoy.
     */
    suspend fun getMoviesForConsensus(
        genreIds: List<Int>,
        excludedMovieIds: Set<Int> = emptySet(),
        excludedGenreIds: Set<Int> = emptySet()
    ): Result<List<Movie>>
}
