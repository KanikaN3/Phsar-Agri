package com.example.phsar_agri.ui.screens.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.repository.ImageRepository
import com.example.phsar_agri.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditProfileUiState(
    val isLoading: Boolean = false,
    val isUploadingPhoto: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)

class EditProfileViewModel(
    private val userRepo: UserRepository = UserRepository(),
    private val imageRepo: ImageRepository = ImageRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    fun save(name: String, phone: String, location: String, isFarmer: Boolean) {
        val error = when {
            name.isBlank() -> "Enter your full name."
            isFarmer && phone.isBlank() -> "Farmers need a phone number so buyers can call you."
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            userRepo.updateProfile(name, phone, location)
                .onSuccess { _uiState.update { it.copy(isLoading = false, isSaved = true) } }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = e.message ?: "Could not save. Please try again.")
                    }
                }
        }
    }

    /** 1. Upload the picked photo to Cloudinary  2. Save its link in Firestore. */
    fun uploadPhoto(context: Context, uri: Uri) {
        _uiState.update { it.copy(isUploadingPhoto = true, errorMessage = null) }

        viewModelScope.launch {
            // Step 1: upload to Cloudinary → get the photo link
            val uploadResult: Result<String> = imageRepo.uploadImage(context.applicationContext, uri)
            val url: String = uploadResult.getOrElse { e ->
                showPhotoError(e)
                return@launch          // stop here if the upload failed
            }

            // Step 2: save the link in Firestore (users/{uid}.profileImageUrl)
            userRepo.updateProfilePhoto(url)
                .onSuccess { _uiState.update { it.copy(isUploadingPhoto = false) } }
                .onFailure { e -> showPhotoError(e) }
        }
    }

    private fun showPhotoError(e: Throwable) {
        _uiState.update {
            it.copy(isUploadingPhoto = false, errorMessage = e.message ?: "Could not upload photo.")
        }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }
}