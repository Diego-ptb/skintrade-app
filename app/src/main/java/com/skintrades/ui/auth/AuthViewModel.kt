package com.skintrades.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skintrades.data.local.TokenManager
import com.skintrades.data.remote.ApiClient
import com.skintrades.data.remote.dto.LoginRequest
import com.skintrades.data.remote.dto.RegisterRequest
import com.skintrades.data.remote.dto.AuthResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import com.skintrades.ui.i18n.EnStrings
import com.skintrades.ui.i18n.EsStrings
import com.skintrades.data.remote.api.AuthApi

import com.skintrades.data.remote.dto.LoginResponse
class AuthViewModel(
    private val tokenManager: TokenManager,
    private val authApi: AuthApi = ApiClient.createAuthService() // ← default, no rompe nada
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState

    private fun getStrings() = if (tokenManager.getLanguage() == "es") EsStrings else EnStrings

    fun login(username: String, password: String) {
        _loginState.value = LoginState.Loading

        val request = LoginRequest(username, password)

        viewModelScope.launch(Dispatchers.IO) {
            authApi.login(request).enqueue(object : Callback<LoginResponse> {
                override fun onResponse(
                    call: Call<LoginResponse>,
                    response: Response<LoginResponse>
                ) {
                    val strings = getStrings()

                    if (response.isSuccessful) {
                        val body = response.body()
                        val token = body?.token

                        if (token != null) {
                            tokenManager.saveToken(token)

                            // Obtener el perfil del usuario para guardar el userId
                            viewModelScope.launch(Dispatchers.IO) {
                                try {
                                    val userService = ApiClient.createUserService(token)
                                    val userResponse = userService.getCurrentUser().execute()
                                    if (userResponse.isSuccessful) {
                                        val user = userResponse.body()
                                        user?.id?.let { tokenManager.saveUserId(it) }
                                        user?.username?.let { tokenManager.saveUserName(it) }
                                    }
                                } catch (e: Exception) {
                                    android.util.Log.e("AuthViewModel", "Error getting user profile", e)
                                }
                            }

                            _loginState.value = LoginState.Success
                        } else {
                            _loginState.value = LoginState.Error(strings.errorTokenNotFound)
                        }
                    } else {
                        _loginState.value = LoginState.Error("${strings.errorLoginFailed}: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    val strings = getStrings()
                    _loginState.value = LoginState.Error(t.message ?: strings.unknownError)
                }
            })

        }
    }

    fun register(username: String, email: String, password: String, fullName: String) {
        _registerState.value = RegisterState.Loading

        val request = RegisterRequest(username, email, password, fullName)

        viewModelScope.launch(Dispatchers.IO) {
            authApi.register(request).enqueue(object : Callback<AuthResponse> {
                override fun onResponse(
                    call: Call<AuthResponse>,
                    response: Response<AuthResponse>
                ) {
                    val strings = getStrings()

                    if (response.isSuccessful) {
                        val body = response.body()
                        val token = body?.token

                        if (token != null) {
                            tokenManager.saveToken(token)
                            body.userId?.let { tokenManager.saveUserId(it) }
                            body.username?.let { tokenManager.saveUserName(it) }
                            _registerState.value = RegisterState.Success
                        } else {
                            _registerState.value = RegisterState.Error(strings.errorTokenNotFound)
                        }
                    } else {
                        _registerState.value = RegisterState.Error("${strings.errorRegisterFailed}: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                    val strings = getStrings()
                    _registerState.value = RegisterState.Error(t.message ?: strings.unknownError)
                }
            })
        }
    }

}

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    object Success : RegisterState()
    data class Error(val message: String) : RegisterState()
}



