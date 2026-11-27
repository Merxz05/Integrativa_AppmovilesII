package com.example.quevemos.data.repository

import com.example.quevemos.data.mapper.toDomain
import com.example.quevemos.data.remote.TmdbClient
import com.example.quevemos.data.remote.api.TmdbApi
import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.MovieDetail
import com.example.quevemos.domain.repository.MovieRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import retrofit2.HttpException
import java.io.IOException

/**
 * Implementación del repositorio de películas en la capa de datos.
 * Encapsula la comunicación con la API de TMDB, mapea los DTOs a modelos de Dominio,
 * y traduce errores de infraestructura y códigos HTTP a mensajes claros en español dentro de un [Result].
 */
class MovieRepositoryImpl(
    private val api: TmdbApi = TmdbClient.api
) : MovieRepository {

    override suspend fun getPopularMovies(page: Int): Result<List<Movie>> {
        return runCatching {
            val response = api.getPopularMovies(page = page)
            response.results.map { it.toDomain() }
        }.fold(
            onSuccess = { movies -> Result.success(movies) },
            onFailure = { throwable -> mapFailure(throwable) }
        )
    }
    override suspend fun getMoviesByGenre(
        genreId: Int,
        page: Int
    ): Result<List<Movie>> {
        return runCatching {
            val response = api.discoverMovies(
                withGenres = genreId.toString(),
                page = page
            )
            response.results.map { it.toDomain() }
        }.fold(
            onSuccess = { movies -> Result.success(movies) },
            onFailure = { throwable ->
                if (throwable is kotlinx.coroutines.CancellationException) {
                    throw throwable
                }
                mapFailure(throwable)
            }
        )
    }
    override suspend fun searchMovies(query: String, page: Int): Result<List<Movie>> {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return getPopularMovies(page)

        return runCatching {
            val response = api.searchMovies(query = cleanQuery, page = page)
            response.results.map { it.toDomain() }
        }.fold(
            onSuccess = { movies -> Result.success(movies) },
            onFailure = { throwable -> mapFailure(throwable) }
        )
    }

    override suspend fun getMovieDetail(movieId: Int): Result<MovieDetail> {
        return runCatching {
            api.getMovieDetail(movieId = movieId).toDomain(preferredRegion = "CL")
        }.fold(
            onSuccess = { detail -> Result.success(detail) },
            onFailure = { throwable -> mapFailure(throwable) }
        )
    }

    override suspend fun getMoviesForConsensus(
        genreIds: List<Int>,
        excludedMovieIds: Set<Int>,
        excludedGenreIds: Set<Int>
    ): Result<List<Movie>> {
        return runCatching {
            val distinctGenres = genreIds.distinct().filterNot { it in excludedGenreIds }
            val withoutGenresParam = excludedGenreIds.takeIf { it.isNotEmpty() }?.joinToString(separator = ",")

            val combinedDtos = coroutineScope {
                if (distinctGenres.isNotEmpty() || withoutGenresParam != null) {
                    val genresOrQuery = distinctGenres.takeIf { it.isNotEmpty() }?.joinToString(separator = "|")
                    val page1 = async {
                        api.discoverMovies(
                            withGenres = genresOrQuery,
                            withoutGenres = withoutGenresParam,
                            page = 1
                        ).results
                    }
                    val page2 = async {
                        api.discoverMovies(
                            withGenres = genresOrQuery,
                            withoutGenres = withoutGenresParam,
                            page = 2
                        ).results
                    }
                    page1.await() + page2.await()
                } else {
                    val page1 = async { api.getPopularMovies(page = 1).results }
                    val page2 = async { api.getPopularMovies(page = 2).results }
                    page1.await() + page2.await()
                }
            }

            combinedDtos
                .distinctBy { it.id }
                .filterNot { it.id in excludedMovieIds }
                .filterNot { dto -> dto.genreIds.orEmpty().any { it in excludedGenreIds } }
                .map { it.toDomain() }
        }.fold(
            onSuccess = { movies -> Result.success(movies) },
            onFailure = { throwable -> mapFailure(throwable) }
        )
    }

    private fun <T> mapFailure(throwable: Throwable): Result<T> {
        val userFriendlyMessage = when (throwable) {
            is IOException -> {
                "Sin conexión a internet. Por favor, verifica tu red y vuelve a intentarlo."
            }
            is HttpException -> {
                when (throwable.code()) {
                    401 -> "Acceso no autorizado a TMDB. Por favor, verifica tu token en local.properties."
                    404 -> "El contenido solicitado no fue encontrado en TMDB."
                    500, 502, 503 -> "Los servidores de TMDB no están disponibles en este momento. Intenta más tarde."
                    else -> "Error en el servidor de películas (Código HTTP ${throwable.code()})."
                }
            }
            else -> throwable.localizedMessage ?: "Ocurrió un error inesperado al consultar las películas."
        }
        return Result.failure(Exception(userFriendlyMessage, throwable))
    }
}
