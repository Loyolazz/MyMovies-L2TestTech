package com.example.mymovies.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieStatusDao {
    @Query("SELECT * FROM movie_status")
    fun observeStatuses(): Flow<List<MovieStatusEntity>>

    @Query("SELECT * FROM movie_status WHERE movieId = :movieId LIMIT 1")
    suspend fun getStatus(movieId: Long): MovieStatusEntity?

    @Upsert
    suspend fun upsert(entity: MovieStatusEntity)

    @Query("DELETE FROM movie_status WHERE movieId = :movieId")
    suspend fun delete(movieId: Long)
}
