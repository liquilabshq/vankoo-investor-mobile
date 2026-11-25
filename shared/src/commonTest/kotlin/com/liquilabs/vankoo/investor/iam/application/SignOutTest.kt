package com.liquilabs.vankoo.investor.iam.application

import com.liquilabs.vankoo.investor.iam.domain.model.Session
import com.liquilabs.vankoo.investor.iam.domain.repository.BeforeSignOut
import com.liquilabs.vankoo.investor.iam.domain.repository.SessionStore
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Signing out lets other contexts finish first, and never gets stuck on them.
 *
 * The log records the order: the device has to come off the push topic while the token
 * still works, which is the whole reason the hook exists.
 */
class SignOutTest {

    private val log = mutableListOf<String>()
    private val sessions = RecordingSessions(log)

    @Test
    fun theStepsRunBeforeTheSessionIsCleared() = runTest {
        val signOut = SignOut(sessions, listOf(BeforeSignOut { log += "unregister device" }))

        signOut()

        assertEquals(listOf("unregister device", "clear"), log)
    }

    @Test
    fun aFailingStepDoesNotKeepTheInvestorSignedIn() = runTest {
        val signOut = SignOut(
            sessions,
            listOf(
                BeforeSignOut { error("notification-service is down") },
                BeforeSignOut { log += "second step" },
            ),
        )

        signOut()

        assertEquals(listOf("second step", "clear"), log)
    }

    @Test
    fun aStepThatNeverAnswersIsAbandoned() = runTest {
        val signOut = SignOut(sessions, listOf(BeforeSignOut { awaitCancellation() }))

        signOut()

        assertEquals(listOf("clear"), log)
    }

    @Test
    fun withoutStepsItOnlyClearsTheSession() = runTest {
        SignOut(sessions)()

        assertEquals(listOf("clear"), log)
    }

    private class RecordingSessions(private val log: MutableList<String>) : SessionStore {
        override val current: Flow<Session?> = emptyFlow()

        override suspend fun save(session: Session) {
            log += "save"
        }

        override suspend fun clear() {
            log += "clear"
        }
    }
}
