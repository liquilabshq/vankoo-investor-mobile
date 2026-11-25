package com.liquilabs.vankoo.investor.profile.domain.model

import com.liquilabs.vankoo.investor.core.result.BusinessReason

/**
 * The reasons this context fails by name.
 *
 * Profile answers `{"message": "..."}` in Spanish and no `code`, so its 400s reach the
 * screen as `AppError.Server(400)`. The form validates the same rules first (eight
 * digits, nothing blank, a photo) so a 400 is rare; the only coded failure left is the
 * gateway's own 401.
 */
enum class ProfileFailure(val code: String) : BusinessReason {
    Unauthenticated("unauthenticated"),
    ;

    companion object {
        fun fromCode(code: String): ProfileFailure? = entries.firstOrNull { it.code == code }
    }
}
