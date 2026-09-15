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
    /** The gateway. Every service is reached through it by its prefix — `/iam`, … */
    val apiBaseUrl: String,
    /**
     * Where Finance answers, origin and prefix included.
     *
     * Provisional. The gateway has no route to Finance yet (Trello #52/#53), so this
     * points at the service itself and the app carries the token it will ignore. The
     * day the route lands this becomes `"$apiBaseUrl/finance"` and nothing else moves.
     */
    val financeBaseUrl: String,
)
