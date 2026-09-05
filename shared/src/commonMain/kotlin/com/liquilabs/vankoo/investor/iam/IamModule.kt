package com.liquilabs.vankoo.investor.iam

import com.liquilabs.vankoo.investor.iam.application.ObserveSession
import com.liquilabs.vankoo.investor.iam.application.SignIn
import com.liquilabs.vankoo.investor.iam.application.SignOut
import com.liquilabs.vankoo.investor.iam.domain.repository.AuthRepository
import com.liquilabs.vankoo.investor.iam.domain.repository.SessionStore
import com.liquilabs.vankoo.investor.iam.infrastructure.FakeAuthRepository
import com.liquilabs.vankoo.investor.iam.infrastructure.InMemorySessionStore
import com.liquilabs.vankoo.investor.iam.presentation.signin.SignInViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Everything this context needs to run. Swapping FakeAuthRepository for the
 * HTTP one is a single line here.
 */
val iamModule = module {
    single<AuthRepository> { FakeAuthRepository() }
    single<SessionStore> { InMemorySessionStore() }

    factory { SignIn(get(), get()) }
    factory { SignOut(get()) }
    factory { ObserveSession(get()) }

    viewModelOf(::SignInViewModel)
}
