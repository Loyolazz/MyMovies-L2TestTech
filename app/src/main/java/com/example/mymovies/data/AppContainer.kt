package com.example.mymovies.data

import android.content.Context
import android.util.Log
import androidx.room.Room
import com.example.mymovies.BuildConfig
import com.example.mymovies.data.local.MovieDatabase
import com.example.mymovies.data.remote.TmdbApiService
import com.example.mymovies.data.repository.MovieRepository
import com.example.mymovies.data.repository.MovieStatusRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

interface AppContainer {
    val movieRepository: MovieRepository
    val movieStatusRepository: MovieStatusRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val database: MovieDatabase = Room.databaseBuilder(
        context,
        MovieDatabase::class.java,
        "movie_statuses.db"
    ).fallbackToDestructiveMigration().build()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val apiService: TmdbApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val apiKey = BuildConfig.TMDB_API_KEY

        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val original = chain.request()
                val originalUrl = original.url
                val urlBuilder = originalUrl.newBuilder()
                if (apiKey.isNotBlank() && originalUrl.queryParameter("api_key") == null) {
                    urlBuilder.addQueryParameter("api_key", apiKey)
                }
                if (originalUrl.queryParameter("language") == null) {
                    urlBuilder.addQueryParameter("language", "pt-BR")
                }
                val newRequest = original.newBuilder()
                    .url(urlBuilder.build())
                    .build()
                chain.proceed(newRequest)
            }
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.themoviedb.org/3/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(TmdbApiService::class.java)
    }

    override val movieRepository: MovieRepository by lazy {
        MovieRepository(apiService)
    }

    override val movieStatusRepository: MovieStatusRepository by lazy {
        MovieStatusRepository(database.movieStatusDao())
    }

    init {
        if (BuildConfig.TMDB_API_KEY.isBlank()) {
            Log.w(
                "DefaultAppContainer",
                "TMDB_API_KEY não configurada. O carregamento dos filmes falhará até que a chave seja informada."
            )
        }
    }
}
