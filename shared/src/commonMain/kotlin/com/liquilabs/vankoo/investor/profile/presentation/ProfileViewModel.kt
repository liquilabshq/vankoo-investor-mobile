package com.liquilabs.vankoo.investor.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.liquilabs.vankoo.investor.core.result.AppError
import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.iam.application.SignOut
import com.liquilabs.vankoo.investor.profile.application.GetMyInvestorProfile
import com.liquilabs.vankoo.investor.profile.domain.model.InvestorProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val loaded: Boolean = false,
    val refreshing: Boolean = false,
    val profile: InvestorProfile? = null,
    val error: AppError? = null,
)

/** «Mi perfil»: who is signed in, where their KYC stands, and the way out. */
class ProfileViewModel(
    private val getProfile: GetMyInvestorProfile,
    private val signOut: SignOut,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state = _state.asStateFlow()

    /** Called on every arrival: the KYC may have changed while the tab was away. */
    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(refreshing = true, error = null) }
            when (val result = getProfile()) {
                is AppResult.Success -> _state.update {
                    it.copy(loaded = true, refreshing = false, profile = result.data)
                }
                is AppResult.Failure -> _state.update {
                    it.copy(loaded = true, refreshing = false, error = result.error)
                }
            }
        }
    }

    fun onSignOut() {
        viewModelScope.launch { signOut() }
    }
}
