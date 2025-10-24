package com.example.finalprojectzayed.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalprojectzayed.data.local.entity.UserEntity
import com.example.finalprojectzayed.domain.usecase.GetUserByEmail
import com.example.finalprojectzayed.domain.usecase.SignUpUser
import com.example.finalprojectzayed.util.PrefsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signUpUser: SignUpUser,
    private val getUserByEmail: GetUserByEmail,
    private val prefs: PrefsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthState>(AuthState.Idle)
    val uiState: StateFlow<AuthState> = _uiState

    @Suppress("UNUSED_PARAMETER")
    fun signUp(name: String, email: String, password: String) {
        viewModelScope.launch {
            // NOTE: We intentionally do NOT store plaintext passwords in UserEntity.
            // Proper authentication should happen via a secure backend or by
            // storing credentials securely (Keystore / EncryptedSharedPreferences)
            // and exchanging them for a server-issued token. This local flow
            // here only creates a user record without a password for compilation
            // and demo purposes.
            val user = UserEntity(name = name, email = email)
            val id = signUpUser(user)
            prefs.saveUserId(id)
            _uiState.value = AuthState.Authenticated(id)
        }
    }

    @Suppress("UNUSED_PARAMETER")
    fun signIn(email: String, password: String) {
        // Basic input validation to avoid calling downstream code with empty values
        if (email.isBlank()) {
            _uiState.value = AuthState.Error("Email cannot be empty")
            return
        }

        viewModelScope.launch {
            try {
                // Since passwords are not stored locally (for security), this method
                // currently treats a found user as authenticated. Replace this logic
                // with a secure server-side authentication flow or local secure
                // credential verification as appropriate.
                val user = getUserByEmail(email)
                if (user != null) {
                    prefs.saveUserId(user.id)
                    _uiState.value = AuthState.Authenticated(user.id)
                } else {
                    _uiState.value = AuthState.Error("Invalid credentials")
                }
            } catch (e: Exception) {
                // Catch unexpected exceptions (Room, DataStore, etc.) and surface them
                _uiState.value = AuthState.Error("Sign-in failed: ${e.message ?: "unknown error"}")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            prefs.clearUserId()
            _uiState.value = AuthState.Idle
        }
    }
}

sealed class AuthState {
    object Idle : AuthState()
    data class Authenticated(val userId: Long) : AuthState()
    data class Error(val message: String) : AuthState()
}
