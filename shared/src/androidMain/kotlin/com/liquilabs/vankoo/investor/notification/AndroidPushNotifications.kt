package com.liquilabs.vankoo.investor.notification

import android.content.Context
import com.liquilabs.vankoo.investor.notification.application.KeepDeviceRegistered
import com.liquilabs.vankoo.investor.notification.infrastructure.PushNotifications
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform

/**
 * Turns push notifications on for the life of the process.
 *
 * Called once from the Application, after Koin has started. Same shape as
 * startKoinAndroid: androidApp calls a plain function and never sees Koin.
 *
 * The registration runs in a scope of its own and not in a view model's, because it
 * has to outlive every screen — a sign-in can happen on any of them.
 */
fun startPushNotificationsAndroid(context: Context) {
    PushNotifications.createChannel(context)
    val keepDeviceRegistered = KoinPlatform.getKoin().get<KeepDeviceRegistered>()
    CoroutineScope(SupervisorJob() + Dispatchers.Default).launch { keepDeviceRegistered() }
}
