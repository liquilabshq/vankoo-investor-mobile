package com.liquilabs.vankoo.investor.core.di

import com.liquilabs.vankoo.investor.core.config.AppConfig
import com.liquilabs.vankoo.investor.core.network.AuthTokenSource
import com.liquilabs.vankoo.investor.iam.application.ObserveSession
import com.liquilabs.vankoo.investor.iam.application.SignIn
import com.liquilabs.vankoo.investor.iam.application.SignOut
import com.liquilabs.vankoo.investor.iam.application.SignUp
import com.liquilabs.vankoo.investor.iam.domain.repository.AuthRepository
import com.liquilabs.vankoo.investor.iam.domain.repository.SessionStore
import com.liquilabs.vankoo.investor.iam.infrastructure.IamApi
import io.ktor.client.HttpClient
import kotlin.test.AfterTest
import kotlin.test.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin

/**
 * Koin resolves at runtime, so a missing binding is a crash on first use rather
 * than a compile error. This test is what buys back the guarantee Hilt gave for
 * free — it has to grow with every new definition.
 */
class KoinGraphTest {

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun everyDefinitionResolves() {
        val koin = startKoin {
            modules(platformModule)
            modules(vankooModules)
        }.koin

        koin.get<AppConfig>()
        koin.get<HttpClient>()
        koin.get<AuthTokenSource>()
        koin.get<IamApi>()
        koin.get<AuthRepository>()
        koin.get<SessionStore>()
        koin.get<SignIn>()
        koin.get<SignUp>()
        koin.get<SignOut>()
        koin.get<ObserveSession>()
    }
}
