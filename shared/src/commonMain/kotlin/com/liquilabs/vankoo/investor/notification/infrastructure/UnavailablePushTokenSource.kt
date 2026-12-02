package com.liquilabs.vankoo.investor.notification.infrastructure

import com.liquilabs.vankoo.investor.notification.domain.model.PushPlatform
import com.liquilabs.vankoo.investor.notification.domain.repository.PushTokenSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * A platform that cannot receive push yet.
 *
 * iOS uses it until APNs is set up: that needs an Apple Developer account, the APNs key
 * uploaded to Firebase and the Firebase SDK in the Xcode project. With it, nothing is
 * ever registered and every other screen works as before.
 */
class UnavailablePushTokenSource(override val platform: PushPlatform) : PushTokenSource {
    override suspend fun current(): String? = null

    override val refreshed: Flow<String> = emptyFlow()
}
