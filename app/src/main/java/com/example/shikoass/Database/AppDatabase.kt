package com.example.shikoass.Database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.example.shikoass.Dao.AnimeDao
import com.example.shikoass.DataModels.Anime
import com.example.shikoass.Utils.Converters

@Database(
    entities = [Anime::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun animeDao(): AnimeDao
}
