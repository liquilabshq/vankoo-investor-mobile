package com.liquilabs.vankoo.investor.notification.infrastructure

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.liquilabs.vankoo.investor.notification.domain.model.PushPlatform
import com.liquilabs.vankoo.investor.notification.domain.repository.PushTokenSource
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * The FCM registration token of this device.
 *
 * Firebase initialises itself from the values the google-services plugin generates
 * out of androidApp/google-services.json. A build without that file has no Firebase
 * app at all, and [current] answers null instead of crashing on first use.
 *
 * `FirebaseMessaging.token` and `onNewToken` are deprecated in favour of the Firebase
 * Installation ID (`register()` / `onRegistered`), but still work in 26.x. They stay
 * until we know notification-service's `subscribeToTopic` accepts an FID: the FCM docs
 * do not say, and switching blind would break the backend's topic subscriptions.
 */
class FirebasePushTokenSource(private val context: Context) : PushTokenSource {

    override val platform = PushPlatform.ANDROID

    private val refreshes = MutableSharedFlow<String>(extraBufferCapacity = 1)
    override val refreshed: Flow<String> = refreshes.asSharedFlow()

    override suspend fun current(): String? {
        if (FirebaseApp.getApps(context).isEmpty()) {
            Napier.i("No Firebase app in this build: push notifications are off", tag = LOG_TAG)
            return null
        }
        @Suppress("DEPRECATION") // See the class comment: the FID API is not a drop-in replacement.
        return suspendCancellableCoroutine { continuation ->
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    continuation.resume(task.result)
                } else {
                    // Usually no Google Play services on the device or emulator image.
                    Napier.w("FCM did not hand out a token", task.exception, tag = LOG_TAG)
                    continuation.resume(null)
                }
            }
        }
    }

    /** Called by [VankooMessagingService] when FCM rotates the token. */
    fun onNewToken(token: String) {
        refreshes.tryEmit(token)
    }

    private companion object {
        const val LOG_TAG = "push"
    }
}
