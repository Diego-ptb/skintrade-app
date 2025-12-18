package com.skintrades.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skintrades.data.local.TokenManager
import com.skintrades.data.remote.ApiClient
import com.skintrades.data.remote.dto.BalanceRechargeRequest
import com.skintrades.data.remote.dto.UpdateUserProfileRequest
import com.skintrades.data.remote.dto.UserProfileDto
import com.skintrades.ui.i18n.EnStrings
import com.skintrades.ui.i18n.EsStrings
import com.skintrades.ui.profile.state.ProfileUiEvent
import com.skintrades.ui.profile.state.ProfileUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class ProfileViewModel(private val tokenManager: TokenManager) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState

    private val _uiEvent = MutableSharedFlow<ProfileUiEvent>()
    val uiEvent: SharedFlow<ProfileUiEvent> = _uiEvent

    init {
        fetchUserProfile()
    }

    private fun getStrings() = if (tokenManager.getLanguage() == "es") EsStrings else EnStrings

    fun fetchUserProfile() {
        val token = tokenManager.getToken() ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiState.value = ProfileUiState.Loading
                val service = ApiClient.createUserService(token)
                val response = service.getCurrentUser().execute()

                if (response.isSuccessful && response.body() != null) {
                    _uiState.value = ProfileUiState.Success(response.body()!!)
                } else {
                    val strings = getStrings()
                    _uiState.value = ProfileUiState.Error(strings.errorFetchProfile)
                }
            } catch (e: Exception) {
                val strings = getStrings()
                _uiState.value = ProfileUiState.Error(e.message ?: strings.unknownError)
            }
        }
    }

    fun updateProfile(theme: String, tradeEnabled: Boolean) {
        val token = tokenManager.getToken() ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val service = ApiClient.createUserService(token)
                val request = UpdateUserProfileRequest(
                    image = null, // Image handled separately
                    theme = theme,
                    language = tokenManager.getLanguage(), // Keep current language
                    tradeEnabled = tradeEnabled
                )
                val response = service.updateProfile(request).execute()

                if (response.isSuccessful && response.body() != null) {
                    // Update local state if needed, or just refetch
                    fetchUserProfile()
                    // Update TokenManager theme if changed
                    // tokenManager.saveTheme(theme) // Assuming this exists or we rely on user profile fetch
                } else {
                    // Handle error
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun uploadProfileImage(file: java.io.File) {
        val token = tokenManager.getToken() ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val service = ApiClient.createUserService(token)
                val requestFile = file.asRequestBody("application/octet-stream".toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
                
                val response = service.uploadProfileImage(body).execute()
                
                if (response.isSuccessful) {
                    fetchUserProfile()
                }
            } catch (_: Exception) {
                // Handle error
            }
        }
    }

    fun rechargeBalance(amount: Double, cardNumber: String, cardHolder: String, expiry: String, cvv: String) {
        val token = tokenManager.getToken() ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val service = ApiClient.createUserService(token)
                val request = BalanceRechargeRequest(
                    amount = amount,
                    cardNumber = cardNumber,
                    cardHolderName = cardHolder,
                    expiryDate = expiry,
                    cvv = cvv
                )
                val response = service.rechargeBalance(request).execute()

                if (response.isSuccessful) {
                    fetchUserProfile()
                    _uiEvent.emit(ProfileUiEvent.BalanceUpdated)
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun updateLanguage(language: String) {
        tokenManager.saveLanguage(language)
        val currentUser = (uiState.value as? ProfileUiState.Success)?.user
        
        if (currentUser != null) {
            val token = tokenManager.getToken() ?: return
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val service = ApiClient.createUserService(token)
                    val request = UpdateUserProfileRequest(
                        image = null,
                        theme = currentUser.theme,
                        language = language,
                        tradeEnabled = true
                    )
                    val response = service.updateProfile(request).execute()
                    
                    if (response.isSuccessful) {
                        fetchUserProfile()
                    }
                } catch (e: Exception) {
                    // Handle error
                }
            }
        }
    }

    fun updateTheme(theme: String) {
        val currentUser = (uiState.value as? ProfileUiState.Success)?.user
        
        if (currentUser != null) {
            val token = tokenManager.getToken() ?: return
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val service = ApiClient.createUserService(token)
                    val request = UpdateUserProfileRequest(
                        image = null,
                        theme = theme,
                        language = tokenManager.getLanguage(),
                        tradeEnabled = true
                    )
                    val response = service.updateProfile(request).execute()
                    
                    if (response.isSuccessful) {
                        fetchUserProfile()
                    }
                } catch (e: Exception) {
                    // Handle error
                }
            }
        }
    }
}
