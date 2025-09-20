package com.example.mymovies.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [MovieStatusEntity::class], version = 2, exportSchema = false)
abstract class MovieDatabase : RoomDatabase() {
    abstract fun movieStatusDao(): MovieStatusDao
}
