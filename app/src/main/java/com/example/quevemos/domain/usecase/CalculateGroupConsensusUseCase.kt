package com.example.quevemos.domain.usecase

import com.example.quevemos.domain.model.LikedMovie
import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.MovieInteraction
import com.example.quevemos.domain.model.RecommendedMovie
import com.example.quevemos.domain.model.TmdbGenres
import com.example.quevemos.domain.model.UserProfile
import kotlin.math.roundToInt

/**
 * Caso de Uso puro de Dominio que implementa el **Algoritmo de Consenso Social** de QueVemos.
 *
 * Reglas de exclusión automática:
 * - Excluye cualquier película marcada como **Ya vista (👁️)** por al menos un participante del grupo.
 * - Excluye cualquier película marcada con **No me gusta (👎)** por al menos un participante del grupo.
 * - Excluye películas que **todos** los perfiles seleccionados ya marcaron con **Me gusta (❤️)**.
 *
 * Reglas de puntuación para cada película candidata elegible:
 * 1. Perfil de afinidad ponderado por participante:
 *    - Peso fuerte (`+2.0` por aparición): géneros de películas marcadas con "Me gusta" ❤️.
 *    - Peso base (`+1.0`): géneros declarados en `favoriteGenreIds`.
 *    - Penalización por rechazo (`-1.5` por aparición): géneros de películas marcadas con "No me gusta" 👎 (mínimo `0.0`).
 * 2. Afinidad individual (`0.0` a `100.0`).
 * 3. Bonus por coincidencia directa de gustos (`+10%`) si 2 o más integrantes dieron ❤️ a ese género.
 * 4. Regla Anti-Egoísmo (`x 0.60`) si algún integrante queda en `0%` de afinidad.
 * 5. Score final (`0..100`): `85%` afinidad grupal + `15%` calificación TMDB (`voteAverage * 10`).
 */
class CalculateGroupConsensusUseCase {

    companion object {
        private const val LIKED_GENRE_WEIGHT = 2.0
        private const val FAVORITE_GENRE_WEIGHT = 1.0
        private const val DISLIKED_GENRE_PENALTY = 1.5
        private const val SHARED_LIKES_BONUS = 10.0
        private const val ANTI_EGOISM_PENALTY_FACTOR = 0.60
        private const val GROUP_AFFINITY_RATIO = 0.85
        private const val TMDB_QUALITY_RATIO = 0.15
    }

    operator fun invoke(
        selectedProfiles: List<UserProfile>,
        likesByProfile: Map<Int, List<LikedMovie>>,
        candidateMovies: List<Movie>,
        dislikesByProfile: Map<Int, List<MovieInteraction>> = emptyMap(),
        watchedMovieIdsByProfile: Map<Int, Set<Int>> = emptyMap(),
        requiredGenreIds: Set<Int> = emptySet(),
        excludedGenreIds: Set<Int> = emptySet()
    ): List<RecommendedMovie> {
        if (selectedProfiles.isEmpty() || candidateMovies.isEmpty()) return emptyList()

        // 1. Construir perfiles ponderados e índices de Me gusta / No me gusta / Vistas
        val weightedProfiles = selectedProfiles.map { profile ->
            val likes = likesByProfile[profile.id].orEmpty()
            val dislikes = dislikesByProfile[profile.id].orEmpty()
            val watchedIds = watchedMovieIdsByProfile[profile.id].orEmpty()

            val rawWeights = mutableMapOf<Int, Double>()
            val likedGenres = mutableSetOf<Int>()

            likes.forEach { likedMovie ->
                likedMovie.genreIds.forEach { genreId ->
                    rawWeights[genreId] = (rawWeights[genreId] ?: 0.0) + LIKED_GENRE_WEIGHT
                    likedGenres.add(genreId)
                }
            }

            profile.favoriteGenreIds.distinct().forEach { genreId ->
                rawWeights[genreId] = (rawWeights[genreId] ?: 0.0) + FAVORITE_GENRE_WEIGHT
            }

            dislikes.forEach { dislikedMovie ->
                dislikedMovie.genreIds.forEach { genreId ->
                    rawWeights[genreId] = (rawWeights[genreId] ?: 0.0) - DISLIKED_GENRE_PENALTY
                }
            }

            // Conservar solo pesos positivos (> 0) tras aplicar rechazos
            val positiveWeights = rawWeights.filterValues { it > 0.0 }

            ProfileAffinityModel(
                profile = profile,
                genreWeights = positiveWeights,
                likedMovieIds = likes.map { it.movieId }.toSet(),
                dislikedMovieIds = dislikes.map { it.movieId }.toSet(),
                watchedMovieIds = watchedIds,
                likedGenreIds = likedGenres
            )
        }

        // Géneros presentes en "Me gusta" de al menos 2 participantes
        val genreLikeProfileCount = mutableMapOf<Int, Int>()
        weightedProfiles.forEach { model ->
            model.likedGenreIds.forEach { genreId ->
                genreLikeProfileCount[genreId] = (genreLikeProfileCount[genreId] ?: 0) + 1
            }
        }
        val sharedLikedGenreIds = genreLikeProfileCount
            .filterValues { count -> count >= 2 }
            .keys

        // Excluir películas:
        // - Vistas (👁️) por CUALQUIER participante
        // - Marcadas "No me gusta" (👎) por CUALQUIER participante
        // - Marcadas "Me gusta" (❤️) por TODOS los participantes
        // - Que pertenezcan a cualquier categoría excluida para la sesión de hoy
        // - Que no coincidan con los géneros específicos pedidos para hoy (si el usuario eligió alguno)
        val eligibleCandidates = candidateMovies
            .distinctBy { it.id }
            .filterNot { movie ->
                val watchedByAny = weightedProfiles.any { movie.id in it.watchedMovieIds }
                val dislikedByAny = weightedProfiles.any { movie.id in it.dislikedMovieIds }
                val likedByAll = weightedProfiles.all { movie.id in it.likedMovieIds }
                val hasExcludedGenre = excludedGenreIds.isNotEmpty() &&
                    movie.genreIds.any { it in excludedGenreIds }
                val missesRequiredGenre = requiredGenreIds.isNotEmpty() &&
                    movie.genreIds.none { it in requiredGenreIds }
                watchedByAny || dislikedByAny || likedByAll || hasExcludedGenre || missesRequiredGenre
            }

        return eligibleCandidates.map { movie ->
            evaluateCandidate(
                movie = movie,
                profiles = weightedProfiles,
                sharedLikedGenreIds = sharedLikedGenreIds
            )
        }.sortedWith(
            compareByDescending<RecommendedMovie> { it.matchPercentage }
                .thenByDescending { it.movie.voteAverage }
                .thenBy { it.movie.title }
        )
    }

    private fun evaluateCandidate(
        movie: Movie,
        profiles: List<ProfileAffinityModel>,
        sharedLikedGenreIds: Set<Int>
    ): RecommendedMovie {
        val movieGenres = movie.genreIds.distinct()

        // 2. Calcular afinidad individual (0.0 a 100.0)
        val profileScores = profiles.map { model ->
            val affinity = calculateIndividualAffinity(movieGenres, model.genreWeights)
            model to affinity
        }

        var groupAffinity = profileScores.map { it.second }.average()

        // 3. Bonus (+10%) por coincidencia directa en Me gusta
        val matchedSharedLikeGenres = movieGenres.filter { it in sharedLikedGenreIds }
        if (matchedSharedLikeGenres.isNotEmpty()) {
            groupAffinity = (groupAffinity + SHARED_LIKES_BONUS).coerceAtMost(100.0)
        }

        // 4. Regla Anti-Egoísmo (x 0.60)
        val hasZeroAffinityMember = profileScores.any { it.second == 0.0 }
        if (hasZeroAffinityMember) {
            groupAffinity *= ANTI_EGOISM_PENALTY_FACTOR
        }

        // 5. Score final: 85% afinidad grupal + 15% calificación global TMDB
        val tmdbQualityScore = (movie.voteAverage * 10.0).coerceIn(0.0, 100.0)
        val finalScore = (groupAffinity * GROUP_AFFINITY_RATIO) + (tmdbQualityScore * TMDB_QUALITY_RATIO)
        val matchPercentage = finalScore.roundToInt().coerceIn(0, 100)

        val matchedGenreIds = movieGenres.filter { genreId ->
            profiles.any { model -> (model.genreWeights[genreId] ?: 0.0) > 0.0 }
        }
        val matchedGenreNames = matchedGenreIds.mapNotNull { TmdbGenres.getName(it) }

        val reasonSummary = buildReasonSummary(
            profileScores = profileScores,
            matchedSharedLikeGenres = matchedSharedLikeGenres,
            matchedGenreNames = matchedGenreNames,
            hasZeroAffinityMember = hasZeroAffinityMember
        )

        return RecommendedMovie(
            movie = movie,
            matchPercentage = matchPercentage,
            matchedGenres = matchedGenreNames,
            reasonSummary = reasonSummary
        )
    }

    private fun calculateIndividualAffinity(
        movieGenres: List<Int>,
        genreWeights: Map<Int, Double>
    ): Double {
        if (movieGenres.isEmpty() || genreWeights.isEmpty()) return 0.0

        val matchedWeight = movieGenres.sumOf { genreId -> genreWeights[genreId] ?: 0.0 }
        if (matchedWeight <= 0.0) return 0.0

        val maxPossibleWeight = genreWeights.values
            .sortedDescending()
            .take(movieGenres.size)
            .sum()

        return if (maxPossibleWeight > 0.0) {
            ((matchedWeight / maxPossibleWeight) * 100.0).coerceIn(0.0, 100.0)
        } else {
            0.0
        }
    }

    private fun buildReasonSummary(
        profileScores: List<Pair<ProfileAffinityModel, Double>>,
        matchedSharedLikeGenres: List<Int>,
        matchedGenreNames: List<String>,
        hasZeroAffinityMember: Boolean
    ): String {
        val matchedProfiles = profileScores
            .filter { it.second > 0.0 }
            .map { it.first.profile.name }

        val sharedLikeGenreNames = matchedSharedLikeGenres
            .mapNotNull { TmdbGenres.getName(it) }
            .take(3)

        val genreText = formatListInSpanish(
            if (sharedLikeGenreNames.isNotEmpty()) sharedLikeGenreNames else matchedGenreNames.take(3)
        )

        return when {
            sharedLikeGenreNames.isNotEmpty() && !hasZeroAffinityMember -> {
                val names = formatListInSpanish(matchedProfiles)
                "Coincide con los Me gusta ❤️ de $names en $genreText"
            }
            matchedProfiles.size == profileScores.size && matchedGenreNames.isNotEmpty() -> {
                val names = formatListInSpanish(matchedProfiles)
                "Consenso total entre $names por afinidad en $genreText"
            }
            matchedProfiles.isNotEmpty() && matchedGenreNames.isNotEmpty() -> {
                val names = formatListInSpanish(matchedProfiles)
                "Coincide con $names en $genreText (ajustado para priorizar a todo el grupo)"
            }
            else -> {
                "Muy bien valorada en TMDB para descubrir algo nuevo en grupo"
            }
        }
    }

    private fun formatListInSpanish(items: List<String>): String {
        return when (items.size) {
            0 -> ""
            1 -> items[0]
            2 -> "${items[0]} y ${items[1]}"
            else -> items.dropLast(1).joinToString(", ") + " y ${items.last()}"
        }
    }

    private data class ProfileAffinityModel(
        val profile: UserProfile,
        val genreWeights: Map<Int, Double>,
        val likedMovieIds: Set<Int>,
        val dislikedMovieIds: Set<Int>,
        val watchedMovieIds: Set<Int>,
        val likedGenreIds: Set<Int>
    )
}
