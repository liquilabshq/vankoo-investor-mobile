package com.liquilabs.vankoo.investor.core.di

import android.content.Context
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module { }

/**
 * Entry point for the Android app module.
 *
 * The signature mentions no Koin type on purpose: androidApp starts the
 * container without depending on Koin itself.
 */
fun startKoinAndroid(context: Context) {
    initKoin { androidContext(context) }
}
