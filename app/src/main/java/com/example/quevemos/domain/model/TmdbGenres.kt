package com.example.quevemos.domain.model

/**
 * Representa un género cinematográfico oficial de TMDB.
 */
data class Genre(
    val id: Int,
    val name: String
)

/**
 * Catálogo completo de los 19 géneros oficiales de películas de TMDB (`/genre/movie/list?language=es-ES`).
 * Se utiliza para perfiles locales, filtros de sesión (incluir/excluir) y el algoritmo de consenso grupal.
 */
object TmdbGenres {

    val all: List<Genre> = listOf(
        Genre(id = 28, name = "Acción"),
        Genre(id = 12, name = "Aventura"),
        Genre(id = 16, name = "Animación"),
        Genre(id = 10752, name = "Bélica"),
        Genre(id = 878, name = "Ciencia Ficción"),
        Genre(id = 35, name = "Comedia"),
        Genre(id = 80, name = "Crimen"),
        Genre(id = 99, name = "Documental"),
        Genre(id = 18, name = "Drama"),
        Genre(id = 10751, name = "Familia"),
        Genre(id = 14, name = "Fantasía"),
        Genre(id = 36, name = "Historia"),
        Genre(id = 9648, name = "Misterio"),
        Genre(id = 10402, name = "Música"),
        Genre(id = 10770, name = "Película de TV"),
        Genre(id = 10749, name = "Romance"),
        Genre(id = 53, name = "Suspenso"),
        Genre(id = 27, name = "Terror"),
        Genre(id = 37, name = "Western")
    )

    val byId: Map<Int, String> = all.associate { it.id to it.name }

    fun getName(id: Int): String? = byId[id]
}
