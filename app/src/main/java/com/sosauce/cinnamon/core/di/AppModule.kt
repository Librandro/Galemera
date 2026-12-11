package com.sosauce.cinnamon.core.di

import android.telecom.TelecomManager
import com.sosauce.cinnamon.core.MediaManager
import com.sosauce.cinnamon.core.NumberLookup
import com.sosauce.cinnamon.core.datastore.UserPreferences
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {
    single<TelecomManager> {
        androidContext().getSystemService(TelecomManager::class.java)
    }
    single { UserPreferences(androidContext(), get()) }
    single { MediaManager(androidContext()) }
    single { NumberLookup(androidContext()) }
}
