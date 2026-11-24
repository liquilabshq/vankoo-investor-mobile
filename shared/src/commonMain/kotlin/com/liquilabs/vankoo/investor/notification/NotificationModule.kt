package com.liquilabs.vankoo.investor.notification

import com.liquilabs.vankoo.investor.iam.domain.repository.BeforeSignOut
import com.liquilabs.vankoo.investor.notification.application.KeepDeviceRegistered
import com.liquilabs.vankoo.investor.notification.application.UnregisterThisDevice
import com.liquilabs.vankoo.investor.notification.domain.repository.DeviceRegistrationRepository
import com.liquilabs.vankoo.investor.notification.domain.repository.SignedInInvestor
import com.liquilabs.vankoo.investor.notification.infrastructure.HttpDeviceRegistrationRepository
import com.liquilabs.vankoo.investor.notification.infrastructure.IamSignedInInvestor
import com.liquilabs.vankoo.investor.notification.infrastructure.NotificationApi
import com.liquilabs.vankoo.investor.notification.infrastructure.UnregisterDeviceBeforeSignOut
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * Push notifications: telling notification-service which device belongs to whom.
 *
 * The token itself — `PushTokenSource` — comes from each platform's module, because
 * only Android knows Firebase. Everything else is common.
 */
val notificationModule = module {
    single { NotificationApi(client = get()) }
    single<DeviceRegistrationRepository> { HttpDeviceRegistrationRepository(get()) }
    single<SignedInInvestor> { IamSignedInInvestor(get()) }

    factory { KeepDeviceRegistered(get(), get(), get()) }
    factory { UnregisterThisDevice(get(), get()) }

    // Picked up by iam's SignOut through getAll<BeforeSignOut>().
    factory { UnregisterDeviceBeforeSignOut(get()) } bind BeforeSignOut::class
}
