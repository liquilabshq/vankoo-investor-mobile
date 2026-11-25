package com.liquilabs.vankoo.investor.profile.domain.repository

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.profile.domain.model.InvestorProfile
import com.liquilabs.vankoo.investor.profile.domain.model.KycSubmission
import com.liquilabs.vankoo.investor.profile.domain.model.PickedImage

/**
 * The caller's own investor profile. Every call is about "me": Profile finds the
 * investor by the user id the gateway reads from the token, so there is no id to pass.
 */
interface InvestorProfileRepository {
    suspend fun getMine(): AppResult<InvestorProfile>

    /**
     * Uploads the DNI photo and records it on the profile: ask Profile for a signed
     * URL, PUT the bytes straight to storage, then tell Profile where they landed.
     */
    suspend fun uploadDniPhoto(image: PickedImage): AppResult<InvestorProfile>

    /** Sends the KYC data. Profile then asks the DNI function and answers later. */
    suspend fun submit(submission: KycSubmission): AppResult<InvestorProfile>
}
