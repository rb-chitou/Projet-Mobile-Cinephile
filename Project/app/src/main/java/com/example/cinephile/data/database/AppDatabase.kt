package com.example.cinephile.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.cinephile.data.database.dao.MovieDao
import com.example.cinephile.data.database.dao.QuizDao
import com.example.cinephile.data.database.dao.WatchlistDao
import com.example.cinephile.data.database.entities.MovieEntity
import com.example.cinephile.data.database.entities.QuizEntity
import com.example.cinephile.data.database.entities.WatchlistEntity
import com.example.cinephile.data.database.entities.WatchlistMovieCrossRef
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        MovieEntity::class,
        WatchlistEntity::class,
        WatchlistMovieCrossRef::class,
        QuizEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun watchlistDao(): WatchlistDao
    abstract fun movieDao(): MovieDao
    abstract fun quizDao(): QuizDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cinephile_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}