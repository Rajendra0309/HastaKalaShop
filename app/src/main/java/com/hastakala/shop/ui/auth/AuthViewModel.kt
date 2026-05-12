package com.hastakala.shop.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    val currentUser = auth.currentUser

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                val userMessage = when (e) {
                    is com.google.firebase.auth.FirebaseAuthInvalidUserException -> "No account found with this email"
                    is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException -> "Incorrect email or password"
                    is com.google.firebase.auth.FirebaseAuthActionCodeException -> "Invalid or expired link"
                    else -> e.localizedMessage ?: "Login failed. Please try again."
                }
                _authState.value = AuthState.Error(userMessage)
            }
        }
    }

    fun signUp(email: String, password: String, name: String, gender: String, dob: Long) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val user = result.user
                if (user != null) {
                    val profile = com.hastakala.shop.data.local.entity.User(
                        id = user.uid,
                        fullName = name,
                        email = email,
                        gender = gender,
                        dob = dob
                    )
                    com.hastakala.shop.HastaKalaApp.repository.updateUserProfile(profile)
                }
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                val userMessage = when (e) {
                    is com.google.firebase.auth.FirebaseAuthUserCollisionException -> "This email is already registered"
                    is com.google.firebase.auth.FirebaseAuthWeakPasswordException -> "Password is too weak"
                    is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException -> "Invalid email format"
                    else -> e.localizedMessage ?: "Sign up failed. Please try again."
                }
                _authState.value = AuthState.Error(userMessage)
            }
        }
    }

    fun logout() {
        auth.signOut()
        _authState.value = AuthState.Idle
    }

    fun setError(message: String) {
        _authState.value = AuthState.Error(message)
    }

    fun clearState() {
        _authState.value = AuthState.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}
