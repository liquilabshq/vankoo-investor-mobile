package com.liquilabs.vankoo.investor.core.config

/**
 * Values that differ between builds and platforms.
 *
 * The base URL is not the same string on both: an Android emulator reaches the
 * host machine at 10.0.2.2, while the iOS simulator shares the host's loopback.
 * This is the seam Android alone would solve with a `buildConfigField`; here it is
 * Koin, which already exists and works on both platforms.
 */
data class AppConfig(
    val apiBaseUrl: String,
)
