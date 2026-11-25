package com.liquilabs.vankoo.investor.core.di

import android.content.Context
import com.liquilabs.vankoo.investor.core.config.AppConfig
import com.liquilabs.vankoo.investor.core.platform.AndroidUrlOpener
import com.liquilabs.vankoo.investor.core.platform.CurrentActivity
import com.liquilabs.vankoo.investor.core.platform.UrlOpener
import com.liquilabs.vankoo.investor.core.storage.DATA_STORE_FILE_NAME
import com.liquilabs.vankoo.investor.core.storage.createVankooDataStore
import com.liquilabs.vankoo.investor.notification.domain.repository.PushTokenSource
import com.liquilabs.vankoo.investor.notification.infrastructure.FirebasePushTokenSource
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { AppConfig(apiBaseUrl = configuredApiBaseUrl) }

    // One instance, shared: VankooAppHost writes the activity into it while its
    // content is composed and the opener reads it when a Custom Tab is launched. A
    // factory would hand each of them its own and the opener would always read null.
    single { CurrentActivity() }
    single<UrlOpener> { AndroidUrlOpener(androidApplication(), get()) }

    single {
        val context: Context = androidApplication()
        createVankooDataStore { context.filesDir.resolve(DATA_STORE_FILE_NAME).absolutePath }
    }

    // One instance: VankooMessagingService feeds it new tokens and KeepDeviceRegistered
    // reads them, so both have to hold the same one.
    single { FirebasePushTokenSource(androidApplication()) } bind PushTokenSource::class
}

/**
 * How the emulator reaches the gateway running on this machine, and the default.
 *
 * 10.0.2.2 is the address the emulator maps the host's loopback to; localhost inside
 * the emulator is the emulated device itself. A build for a phone or for the cloud
 * passes another address through startKoinAndroid (androidApp reads it from the
 * Gradle property vankoo.apiBaseUrl).
 */
const val EMULATOR_API_BASE_URL = "http://10.0.2.2:8080"

/** Set once by startKoinAndroid, read lazily when Koin first builds AppConfig. */
private var configuredApiBaseUrl = EMULATOR_API_BASE_URL

/**
 * Entry point for the Android app module.
 *
 * The signature mentions no Koin type on purpose: androidApp starts the
 * container without depending on Koin itself.
 */
fun startKoinAndroid(context: Context, apiBaseUrl: String = EMULATOR_API_BASE_URL) {
    configuredApiBaseUrl = apiBaseUrl.trimEnd('/')
    initKoin { androidContext(context) }
}
