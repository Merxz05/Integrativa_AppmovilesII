package com.example.quevemos.data.mapper

import com.example.quevemos.data.local.entity.UserProfileEntity
import com.example.quevemos.domain.model.UserProfile

/**
 * Funciones de extensión para mapear entre la entidad de Room [UserProfileEntity]
 * y el modelo puro de Dominio [UserProfile].
 */
fun UserProfileEntity.toDomain(): UserProfile {
    return UserProfile(
        id = id,
        name = name,
        avatarEmoji = avatarEmoji,
        avatarImagePath = avatarImagePath,
        accentColorHex = accentColorHex,
        isMainUser = isMainUser,
        favoriteGenreIds = favoriteGenreIds
    )
}

fun UserProfile.toEntity(): UserProfileEntity {
    return UserProfileEntity(
        id = id,
        name = name,
        avatarEmoji = avatarEmoji,
        avatarImagePath = avatarImagePath,
        accentColorHex = accentColorHex,
        isMainUser = isMainUser,
        favoriteGenreIds = favoriteGenreIds
    )
}
