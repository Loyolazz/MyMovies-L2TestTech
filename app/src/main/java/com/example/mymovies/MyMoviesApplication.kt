package com.example.mymovies

import android.app.Application
import com.example.mymovies.data.AppContainer
import com.example.mymovies.data.DefaultAppContainer

class MyMoviesApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = DefaultAppContainer(this)
    }
}
