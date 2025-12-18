package com.skintrades.ui.profile.state

import com.skintrades.data.remote.dto.UserProfileDto

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    data class Success(val user: UserProfileDto) : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}

sealed class ProfileUiEvent {
    object BalanceUpdated : ProfileUiEvent()
}

