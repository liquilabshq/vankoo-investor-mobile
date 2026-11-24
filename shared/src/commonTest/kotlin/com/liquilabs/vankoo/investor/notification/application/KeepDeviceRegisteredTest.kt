package com.liquilabs.vankoo.investor.notification.application

import com.liquilabs.vankoo.investor.core.result.AppError
import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.notification.domain.model.PushPlatform
import com.liquilabs.vankoo.investor.notification.domain.repository.DeviceRegistrationRepository
import com.liquilabs.vankoo.investor.notification.domain.repository.PushTokenSource
import com.liquilabs.vankoo.investor.notification.domain.repository.SignedInInvestor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * When this device is (re)registered, one session change per test.
 *
 * The repository is a fake that records each call, so what the tests pin down is the
 * sequence the backend sees: one registration per sign-in and per new token, nothing
 * while nobody is signed in.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class KeepDeviceRegisteredTest {

    private val investor = MutableStateFlow<String?>(null)
    private val tokens = FakeTokens(current = "token-1")
    private val devices = RecordingDevices()
    private val keepDeviceRegistered = KeepDeviceRegistered(
        investor = SignedInInvestor { investor },
        tokens = tokens,
        devices = devices,
    )

    @Test
    fun nothingIsRegisteredWhileNobodyIsSignedIn() = runTest {
        start()

        assertEquals(emptyList(), devices.calls)
    }

    @Test
    fun signingInRegistersTheCurrentToken() = runTest {
        start()

        investor.value = "investor-1"
        runCurrent()

        assertEquals(listOf("register token-1 ANDROID"), devices.calls)
    }

    @Test
    fun aSessionRestoredAtLaunchIsRegisteredToo() = runTest {
        investor.value = "investor-1"

        start()

        assertEquals(listOf("register token-1 ANDROID"), devices.calls)
    }

    @Test
    fun aRotatedTokenIsRegisteredWhileSignedIn() = runTest {
        investor.value = "investor-1"
        start()

        tokens.refreshed.emit("token-2")
        runCurrent()

        assertEquals(listOf("register token-1 ANDROID", "register token-2 ANDROID"), devices.calls)
    }

    @Test
    fun aRotatedTokenIsIgnoredAfterSigningOut() = runTest {
        investor.value = "investor-1"
        start()

        investor.value = null
        runCurrent()
        tokens.refreshed.emit("token-2")
        runCurrent()

        assertEquals(listOf("register token-1 ANDROID"), devices.calls)
    }

    @Test
    fun anotherInvestorSigningInRegistersAgain() = runTest {
        investor.value = "investor-1"
        start()

        investor.value = null
        runCurrent()
        investor.value = "investor-2"
        runCurrent()

        assertEquals(listOf("register token-1 ANDROID", "register token-1 ANDROID"), devices.calls)
    }

    @Test
    fun aBuildWithoutPushRegistersNothing() = runTest {
        tokens.currentToken = null
        investor.value = "investor-1"

        start()

        assertEquals(emptyList(), devices.calls)
    }

    @Test
    fun aFailedRegistrationDoesNotStopTheNextOne() = runTest {
        devices.answer = AppResult.Failure(AppError.Network)
        investor.value = "investor-1"
        start()

        devices.answer = AppResult.Success(Unit)
        tokens.refreshed.emit("token-2")
        runCurrent()

        assertEquals(listOf("register token-1 ANDROID", "register token-2 ANDROID"), devices.calls)
    }

    private fun TestScope.start() {
        backgroundScope.launch { keepDeviceRegistered() }
        runCurrent()
    }
}

internal class FakeTokens(current: String?) : PushTokenSource {
    var currentToken: String? = current
    override val platform = PushPlatform.ANDROID
    override val refreshed = MutableSharedFlow<String>()

    override suspend fun current(): String? = currentToken
}

internal class RecordingDevices : DeviceRegistrationRepository {
    val calls = mutableListOf<String>()
    var answer: AppResult<Unit> = AppResult.Success(Unit)

    override suspend fun register(deviceToken: String, platform: PushPlatform): AppResult<Unit> {
        calls += "register $deviceToken ${platform.name}"
        return answer
    }

    override suspend fun unregister(deviceToken: String): AppResult<Unit> {
        calls += "unregister $deviceToken"
        return answer
    }
}
