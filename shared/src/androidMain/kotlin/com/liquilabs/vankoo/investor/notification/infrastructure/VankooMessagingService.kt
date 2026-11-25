package com.liquilabs.vankoo.investor.notification.infrastructure

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Where FCM delivers to this app: a new token, and a push while the app is open.
 *
 * Declared in androidApp's manifest. Android creates it, not Koin, so it reaches the
 * container as a [KoinComponent] — the one place in the app that does.
 */
class VankooMessagingService : FirebaseMessagingService(), KoinComponent {

    private val tokens: FirebasePushTokenSource by inject()

    /**
     * FCM rotated the token: KeepDeviceRegistered sends the new one to the backend.
     * Deprecated with `FirebaseMessaging.token`; see FirebasePushTokenSource for why both stay.
     */
    @Deprecated("Replaced by onRegistered with Firebase Installation IDs; kept on purpose")
    override fun onNewToken(token: String) {
        tokens.onNewToken(token)
    }

    /** Only reached in the foreground; in the background FCM draws the push itself. */
    override fun onMessageReceived(message: RemoteMessage) {
        val notification = message.notification ?: return
        PushNotifications.show(this, notification.title, notification.body, message.data)
    }
}
