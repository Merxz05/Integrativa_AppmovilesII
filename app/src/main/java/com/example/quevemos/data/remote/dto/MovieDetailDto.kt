package com.example.quevemos.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO de respuesta de `/movie/{movie_id}?append_to_response=credits,watch/providers`.
 */
data class MovieDetailDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("overview")
    val overview: String?,

    @SerializedName("poster_path")
    val posterPath: String?,

    @SerializedName("backdrop_path")
    val backdropPath: String?,

    @SerializedName("release_date")
    val releaseDate: String?,

    @SerializedName("runtime")
    val runtime: Int?,

    @SerializedName("vote_average")
    val voteAverage: Double,

    @SerializedName("genres")
    val genres: List<GenreDto>? = null,

    @SerializedName("credits")
    val credits: CreditsDto? = null,

    @SerializedName("watch/providers")
    val watchProviders: WatchProvidersResponseDto? = null
)

data class GenreDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String
)

data class CreditsDto(
    @SerializedName("cast")
    val cast: List<CastMemberDto>? = null
)

data class CastMemberDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("character")
    val character: String?,

    @SerializedName("profile_path")
    val profilePath: String?
)

data class WatchProvidersResponseDto(
    @SerializedName("results")
    val results: Map<String, CountryWatchProvidersDto>? = null
)

data class CountryWatchProvidersDto(
    @SerializedName("link")
    val link: String? = null,

    @SerializedName("flatrate")
    val flatrate: List<WatchProviderDto>? = null,

    @SerializedName("rent")
    val rent: List<WatchProviderDto>? = null,

    @SerializedName("buy")
    val buy: List<WatchProviderDto>? = null
)

data class WatchProviderDto(
    @SerializedName("provider_id")
    val providerId: Int,

    @SerializedName("provider_name")
    val providerName: String,

    @SerializedName("logo_path")
    val logoPath: String?
)
