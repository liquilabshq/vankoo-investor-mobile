package com.liquilabs.vankoo.investor.profile

import com.liquilabs.vankoo.investor.profile.application.GetMyInvestorProfile
import com.liquilabs.vankoo.investor.profile.application.SubmitKyc
import com.liquilabs.vankoo.investor.profile.application.UploadDniPhoto
import com.liquilabs.vankoo.investor.profile.domain.repository.InvestorProfileRepository
import com.liquilabs.vankoo.investor.profile.infrastructure.HttpInvestorProfileRepository
import com.liquilabs.vankoo.investor.profile.infrastructure.ProfileApi
import com.liquilabs.vankoo.investor.profile.presentation.ProfileViewModel
import com.liquilabs.vankoo.investor.profile.presentation.kyc.KycViewModel
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Profile's investor side: the KYC onboarding and «Mi perfil». */
val profileModule = module {
    // A bare client for the signed PUT to storage: no base URL, no bearer token. The
    // signature in the URL is the only credential storage accepts.
    single(named(STORAGE_CLIENT)) { HttpClient { expectSuccess = false } }
    single { ProfileApi(client = get(), storageClient = get(named(STORAGE_CLIENT))) }
    single<InvestorProfileRepository> { HttpInvestorProfileRepository(get()) }

    factory { GetMyInvestorProfile(get()) }
    factory { UploadDniPhoto(get()) }
    factory { SubmitKyc(get()) }

    viewModelOf(::ProfileViewModel)
    // Explicit: the constructor's last parameter is a test seam with a default.
    viewModel { KycViewModel(get(), get(), get(), get()) }
}

private const val STORAGE_CLIENT = "storage"
