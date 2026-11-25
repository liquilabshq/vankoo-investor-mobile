package com.liquilabs.vankoo.investor.notification.domain.repository

import com.liquilabs.vankoo.investor.notification.domain.model.PushPlatform
import kotlinx.coroutines.flow.Flow

/**
 * The address the push provider gives this device.
 *
 * Each platform provides its own: Firebase on Android, nothing yet on iOS. A null
 * [current] is not an error — it is a build without push (no google-services.json),
 * or a device without Google Play services — and the rest of the app carries on.
 */
interface PushTokenSource {
    val platform: PushPlatform

    /** The token right now, or null when this device cannot receive push. */
    suspend fun current(): String?

    /** Tokens issued after the first one. FCM rotates them now and then. */
    val refreshed: Flow<String>
}
