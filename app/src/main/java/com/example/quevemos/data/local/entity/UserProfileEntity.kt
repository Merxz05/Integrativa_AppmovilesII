package com.example.quevemos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.quevemos.domain.model.ProfileAccentColors

/**
 * Entidad Room para almacenar perfiles locales (usuario principal e invitados) en SQLite.
 */
@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val avatarEmoji: String,
    val avatarImagePath: String? = null,
    val accentColorHex: String = ProfileAccentColors.DEFAULT_HEX,
    val isMainUser: Boolean = false,
    val favoriteGenreIds: List<Int>
)
