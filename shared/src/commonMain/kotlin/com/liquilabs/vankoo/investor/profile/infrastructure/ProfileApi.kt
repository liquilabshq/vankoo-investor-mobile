package com.liquilabs.vankoo.investor.profile.infrastructure

import com.liquilabs.vankoo.investor.core.network.safeApiCall
import com.liquilabs.vankoo.investor.core.network.safeEmptyApiCall
import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.profile.domain.model.ProfileFailure
import com.liquilabs.vankoo.investor.profile.infrastructure.dto.CompleteInvestorProfileRequestDto
import com.liquilabs.vankoo.investor.profile.infrastructure.dto.InvestorProfileDto
import com.liquilabs.vankoo.investor.profile.infrastructure.dto.UploadDniRequestDto
import com.liquilabs.vankoo.investor.profile.infrastructure.dto.UploadUrlDto
import com.liquilabs.vankoo.investor.profile.infrastructure.dto.UploadUrlRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

/**
 * Profile's `/investors/me/…`, through the gateway.
 *
 * Only the `/me` routes are routed: the ones by `:id` are internal, so a client cannot
 * read or change somebody else's profile by guessing an id.
 *
 * [storageClient] is a second, bare client for the signed PUT: the app's own client
 * would add the bearer token, and storage refuses a request that carries two ways of
 * authenticating — the signature in the URL and the header.
 */
class ProfileApi(
    private val client: HttpClient,
    private val storageClient: HttpClient,
) {
    suspend fun getMine(): AppResult<InvestorProfileDto> =
        safeApiCall(ProfileFailure::fromCode) { client.get(ME_PATH) }

    suspend fun requestDniUploadUrl(contentType: String): AppResult<UploadUrlDto> =
        safeApiCall(ProfileFailure::fromCode) {
            client.post("$ME_PATH/dni/upload-url") { setBody(UploadUrlRequestDto(contentType)) }
        }

    suspend fun putToStorage(uploadUrl: String, bytes: ByteArray, contentType: String): AppResult<Unit> =
        safeEmptyApiCall(ProfileFailure::fromCode) {
            storageClient.put(uploadUrl) {
                contentType(ContentType.parse(contentType))
                setBody(bytes)
            }
        }

    suspend fun recordDni(fileUrl: String): AppResult<InvestorProfileDto> =
        safeApiCall(ProfileFailure::fromCode) {
            client.patch("$ME_PATH/dni") { setBody(UploadDniRequestDto(fileUrl)) }
        }

    suspend fun submit(request: CompleteInvestorProfileRequestDto): AppResult<InvestorProfileDto> =
        safeApiCall(ProfileFailure::fromCode) {
            client.patch("$ME_PATH/profile") { setBody(request) }
        }

    private companion object {
        const val ME_PATH = "/profile/api/v1/investors/me"
    }
}
