package com.example.quevemos.domain.model

/**
 * Entidad pura de Dominio que representa un perfil local de usuario (principal o invitado).
 * Soporta personalización de nombre, emoji, foto de galería local, color de acento y géneros favoritos.
 */
data class UserProfile(
    val id: Int = 0,
    val name: String,
    val avatarEmoji: String,
    val avatarImagePath: String? = null,
    val accentColorHex: String = ProfileAccentColors.DEFAULT_HEX,
    val isMainUser: Boolean = false,
    val favoriteGenreIds: List<Int> = emptyList()
)

/**
 * Paleta curada de colores de acento cinematográficos para personalizar perfiles e invitados.
 */
object ProfileAccentColors {
    const val DEFAULT_HEX = "#F59E0B"

    val options: List<Pair<String, String>> = listOf(
        "#F59E0B" to "Ámbar",
        "#38BDF8" to "Cian",
        "#22C55E" to "Esmeralda",
        "#F472B6" to "Rosa",
        "#A78BFA" to "Violeta",
        "#FB7185" to "Coral"
    )
}
