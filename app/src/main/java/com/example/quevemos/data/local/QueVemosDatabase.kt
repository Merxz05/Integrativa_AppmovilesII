package com.example.quevemos.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.quevemos.data.local.converter.GenreIdsConverter
import com.example.quevemos.data.local.dao.MovieInteractionDao
import com.example.quevemos.data.local.dao.MovieRatingDao
import com.example.quevemos.data.local.dao.UserProfileDao
import com.example.quevemos.data.local.entity.MovieInteractionEntity
import com.example.quevemos.data.local.entity.MovieRatingEntity
import com.example.quevemos.data.local.entity.UserProfileEntity

/**
 * Base de datos local Room de la aplicación QueVemos (versión 4).
 * Almacena:
 * - [UserProfileEntity]: perfiles locales (principal e invitados) con foto/emoji, color y géneros.
 * - [MovieInteractionEntity]: películas marcadas con Me gusta ❤️, No me gusta 👎 y Ya vistas 👁️.
 * - [MovieRatingEntity]: calificaciones (1..5 estrellas) y reseñas breves por perfil.
 */
@Database(
    entities = [
        UserProfileEntity::class,
        MovieInteractionEntity::class,
        MovieRatingEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(GenreIdsConverter::class)
abstract class QueVemosDatabase : RoomDatabase() {

    abstract fun userProfileDao(): UserProfileDao
    abstract fun movieInteractionDao(): MovieInteractionDao
    abstract fun movieRatingDao(): MovieRatingDao

    companion object {
        private const val DATABASE_NAME = "quevemos_db"

        @Volatile
        private var INSTANCE: QueVemosDatabase? = null

        fun getInstance(context: Context): QueVemosDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(appContext: Context): QueVemosDatabase {
            return Room.databaseBuilder(
                context = appContext,
                klass = QueVemosDatabase::class.java,
                name = DATABASE_NAME
            )
                .addCallback(prepopulateCallback)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }

        private val prepopulateCallback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                db.execSQL(
                    """
                    INSERT INTO user_profiles (id, name, avatarEmoji, avatarImagePath, accentColorHex, isMainUser, favoriteGenreIds)
                    VALUES (1, 'Tú (Principal)', '🍿', NULL, '#F59E0B', 1, '28,878,53')
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO user_profiles (id, name, avatarEmoji, avatarImagePath, accentColorHex, isMainUser, favoriteGenreIds)
                    VALUES (2, 'Invitado', '😎', NULL, '#38BDF8', 0, '35,12,16')
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO movie_interactions (profileId, movieId, title, posterUrl, genreIds, sentiment, isWatched)
                    VALUES (1, 157336, 'Interstellar', '', '12,18,878', 'LIKED', 1)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO movie_interactions (profileId, movieId, title, posterUrl, genreIds, sentiment, isWatched)
                    VALUES (1, 27205, 'Origen', '', '28,878,12', 'LIKED', 1)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO movie_interactions (profileId, movieId, title, posterUrl, genreIds, sentiment, isWatched)
                    VALUES (2, 324857, 'Spider-Man: Un nuevo universo', '', '28,12,16,878', 'LIKED', 1)
                    """.trimIndent()
                )
            }
        }
    }
}
