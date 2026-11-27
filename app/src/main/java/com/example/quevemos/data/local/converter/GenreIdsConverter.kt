package com.example.quevemos.data.local.converter

import androidx.room.TypeConverter

/**
 * Conversor de tipos para Room que serializa listas de IDs de géneros ([List]<[Int]>)
 * como cadenas separadas por comas en SQLite y las reconstruye al leer.
 */
class GenreIdsConverter {

    @TypeConverter
    fun fromGenreIds(genreIds: List<Int>): String {
        return genreIds.joinToString(separator = ",")
    }

    @TypeConverter
    fun toGenreIds(data: String): List<Int> {
        if (data.isBlank()) return emptyList()
        return data.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
    }
}
