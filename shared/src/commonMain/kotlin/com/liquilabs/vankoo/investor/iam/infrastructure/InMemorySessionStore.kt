package com.liquilabs.vankoo.investor.iam.infrastructure

import com.liquilabs.vankoo.investor.iam.domain.model.Session
import com.liquilabs.vankoo.investor.iam.domain.repository.SessionStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds the session for as long as the process lives.
 *
 * Temporary on purpose: the real one writes the token to the Keystore on
 * Android and the Keychain on iOS, which is the first expect/actual this app
 * needs for a reason other than a demo.
 */
class InMemorySessionStore : SessionStore {
    private val state = MutableStateFlow<Session?>(null)

    override val current = state.asStateFlow()

    override suspend fun save(session: Session) {
        state.value = session
    }

    override suspend fun clear() {
        state.value = null
    }
}
