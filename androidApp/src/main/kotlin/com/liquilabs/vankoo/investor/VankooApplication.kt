package com.liquilabs.vankoo.investor

import android.app.Application
import com.liquilabs.vankoo.investor.core.di.startKoinAndroid
import com.liquilabs.vankoo.investor.notification.startPushNotificationsAndroid

class VankooApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoinAndroid(this, BuildConfig.API_BASE_URL)
        startPushNotificationsAndroid(this)
    }
}
