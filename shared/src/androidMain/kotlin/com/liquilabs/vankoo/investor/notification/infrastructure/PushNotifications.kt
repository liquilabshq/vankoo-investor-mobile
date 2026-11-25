package com.liquilabs.vankoo.investor.notification.infrastructure

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.liquilabs.vankoo.investor.shared.R

/**
 * The one notification channel the app has, and how a push is drawn while it is open.
 *
 * With the app in the background FCM draws the notification itself, in the channel the
 * manifest names as default — that is why [CHANNEL_ID] is repeated there. With the app
 * in the foreground FCM hands the message to [VankooMessagingService] instead and draws
 * nothing, so [show] does it the same way.
 */
object PushNotifications {

    /** Must match `com.google.firebase.messaging.default_notification_channel_id` in the manifest. */
    const val CHANNEL_ID = "vankoo_default"

    /** Shown in the system settings, where the investor can mute it. */
    private const val CHANNEL_NAME = "Avisos de Vankoo"
    private const val CHANNEL_DESCRIPTION = "Recargas, verificación de identidad y movimientos de tu cuenta"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH,
        ).apply { description = CHANNEL_DESCRIPTION }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun show(context: Context, title: String?, body: String?, data: Map<String, String>) {
        if (title.isNullOrBlank() && body.isNullOrBlank()) return
        if (!canNotify(context)) return

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_vankoo)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openApp(context, data))
            .build()

        // A different id per push, so two deposits in a row do not replace each other.
        NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), notification)
    }

    /** Android 13 asks the person first; before that, notifications are on by default. */
    private fun canNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /**
     * Tapping the notification opens the app where it was. The push's `data` (its
     * `type`, a `depositId`) travels in the intent for the day a screen wants it.
     */
    private fun openApp(context: Context, data: Map<String, String>): PendingIntent? {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        launch.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        data.forEach { (key, value) -> launch.putExtra(key, value) }
        return PendingIntent.getActivity(
            context,
            0,
            launch,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
