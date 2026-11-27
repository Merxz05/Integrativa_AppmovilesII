package com.example.quevemos.data.remote.api

import com.example.quevemos.data.remote.dto.MovieDetailDto
import com.example.quevemos.data.remote.dto.MovieResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Contrato de Retrofit para interactuar con los endpoints de The Movie Database (TMDB).
 * Las cabeceras de autorización (Bearer Token) se inyectan automáticamente a nivel de red mediante Interceptor.
 */
interface TmdbApi {

    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("language") language: String = "es-ES",
        @Query("page") page: Int = 1
    ): MovieResponse

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("language") language: String = "es-ES",
        @Query("page") page: Int = 1
    ): MovieResponse

    /**
     * Consulta candidatos de películas filtrados por géneros usando separador OR ("|")
     * y opcionalmente excluyendo géneros no deseados separados por coma (",").
     */
    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("with_genres") withGenres: String?,
        @Query("without_genres") withoutGenres: String? = null,
        @Query("language") language: String = "es-ES",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("vote_count.gte") minVoteCount: Int = 100,
        @Query("page") page: Int = 1
    ): MovieResponse

    /**
     * Obtiene ficha técnica completa, reparto y plataformas de streaming en una sola petición HTTP.
     */
    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "es-ES",
        @Query("append_to_response") appendToResponse: String = "credits,watch/providers"
    ): MovieDetailDto
}
