package com.liquilabs.vankoo.investor.core.di

import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module { }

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
