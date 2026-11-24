package com.liquilabs.vankoo.investor.profile.application

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.profile.domain.model.InvestorProfile
import com.liquilabs.vankoo.investor.profile.domain.model.KycSubmission
import com.liquilabs.vankoo.investor.profile.domain.model.PickedImage
import com.liquilabs.vankoo.investor.profile.domain.repository.InvestorProfileRepository

/** The signed-in investor's profile and KYC stage. */
class GetMyInvestorProfile(private val profiles: InvestorProfileRepository) {
    suspend operator fun invoke(): AppResult<InvestorProfile> = profiles.getMine()
}

class UploadDniPhoto(private val profiles: InvestorProfileRepository) {
    suspend operator fun invoke(image: PickedImage): AppResult<InvestorProfile> =
        profiles.uploadDniPhoto(image)
}

class SubmitKyc(private val profiles: InvestorProfileRepository) {
    suspend operator fun invoke(submission: KycSubmission): AppResult<InvestorProfile> =
        profiles.submit(submission)
}
