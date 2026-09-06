package com.liquilabs.vankoo.investor.core.di

import com.liquilabs.vankoo.investor.core.config.AppConfig
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { AppConfig(apiBaseUrl = API_BASE_URL) }
}

/**
 * The simulator shares the host's loopback, so localhost is the gateway.
 *
 * Untested: App Transport Security blocks cleartext HTTP and opening it is a change
 * to the Xcode project, not to this file.
 */
private const val API_BASE_URL = "http://localhost:8080"

/**
 * Entry point for the iOS app, called once from `iOSApp.swift`.
 *
 * Not named `initKoinIos`: Objective-C interop renames anything starting with
 * `init` to avoid clashing with initialisers, so Swift would have to call it
 * `doInitKoinIos()`.
 */
fun startKoinIos() {
    initKoin()
}
