package com.example.mymovies.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movie_status")
data class MovieStatusEntity(
    @PrimaryKey val movieId: Long,
    val watched: Boolean,
    val wantToWatch: Boolean,
    val scheduledAt: Long?,
    val titleHint: String?,
    val posterUrl: String?

)
