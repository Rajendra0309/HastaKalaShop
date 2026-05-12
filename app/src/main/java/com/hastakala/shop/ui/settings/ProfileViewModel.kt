package com.hastakala.shop.ui.settings

import androidx.lifecycle.*
import com.hastakala.shop.HastaKalaApp
import com.hastakala.shop.data.local.entity.User
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.*

class ProfileViewModel : ViewModel() {
    private val repository = HastaKalaApp.repository
    private val auth = FirebaseAuth.getInstance()
    private val userId = auth.currentUser?.uid

    val userProfile: LiveData<User?> = if (userId != null) {
        repository.getUserProfile(userId)
    } else {
        MutableLiveData(null)
    }

    private val _isSyncing = MutableLiveData(false)
    val isSyncing: LiveData<Boolean> = _isSyncing

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> = _errorMessage

    fun saveProfile(
        name: String,
        gender: String,
        dob: Long,
        phone: String,
        address: String
    ) {
        val uid = userId ?: return
        viewModelScope.launch {
            try {
                val updatedUser = User(
                    id = uid,
                    fullName = name,
                    email = auth.currentUser?.email ?: "",
                    gender = gender,
                    dob = dob,
                    phoneNumber = phone,
                    address = address
                )
                repository.updateUserProfile(updatedUser)
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
        }
    }

    fun syncAll() {
        _isSyncing.value = true
        viewModelScope.launch {
            try {
                repository.syncAll()
                _isSyncing.value = false
            } catch (e: Exception) {
                _isSyncing.value = false
                _errorMessage.value = "Sync failed: ${e.message}"
            }
        }
    }

    fun calculateAge(dobMillis: Long): Int {
        if (dobMillis == 0L) return 0
        val dob = Calendar.getInstance().apply { timeInMillis = dobMillis }
        val today = Calendar.getInstance()
        var age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR)
        if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) {
            age--
        }
        return age
    }

    fun deleteAccount(
        enteredDob: Long,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser
        val email = user?.email
        val uid = userId
        
        if (user == null || email == null || uid == null) {
            onError("User not found")
            return
        }

        // Verify DOB locally first (normalize to start of day)
        val currentProfile = userProfile.value
        if (currentProfile == null) {
            onError("User profile not loaded")
            return
        }

        fun normalizeDate(millis: Long): Long {
            return Calendar.getInstance().apply {
                timeInMillis = millis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        if (normalizeDate(currentProfile.dob) != normalizeDate(enteredDob)) {
            onError("Incorrect Date of Birth")
            return
        }

        // Re-authenticate and Delete
        val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(email, password)
        user.reauthenticate(credential).addOnCompleteListener { reAuthTask ->
            if (reAuthTask.isSuccessful) {
                viewModelScope.launch {
                    try {
                        // 1. Delete Cloud Data FIRST (while still authenticated)
                        repository.deleteUserCloudData()
                        
                        // 2. Wipe Local Data
                        repository.clearAllData()
                        
                        // 3. Delete Auth User
                        user.delete().await()
                        
                        onSuccess()
                    } catch (e: Exception) {
                        onError(e.message ?: "Error deleting account data")
                    }
                }
            } else {
                onError("Incorrect password")
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
