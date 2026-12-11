@file:OptIn(KoinExperimentalAPI::class)

package com.sosauce.cinnamon.app

import android.app.Application
import android.util.Log
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.crossfade
import coil3.video.VideoFrameDecoder
import com.sosauce.cinnamon.core.datastore.UserPreferences
import com.sosauce.cinnamon.core.di.appModule
import kotlinx.coroutines.runBlocking
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.androix.startup.KoinStartup
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.koinConfiguration

class CinnamonApplication : Application(), KoinStartup, SingletonImageLoader.Factory {

    override fun onCreate() {
        super.onCreate()

        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        val userPreferences by inject<UserPreferences>()

        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e(
                "CinnamonCrash",
                "FATAL CRASH on thread ${thread.name}: ${throwable.message}",
                throwable
            )

            runBlocking {
                userPreferences.saveCrashLogs(throwable.stackTraceToString())
            }

            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    override fun onKoinStartup() = koinConfiguration {
        androidContext(this@CinnamonApplication)
        modules(appModule)
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(VideoFrameDecoder.Factory())
            }
            .crossfade(true)
            .build()
    }
}
