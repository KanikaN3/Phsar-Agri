package com.example.phsar_agri.ui.screens.sell

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.model.CropOptions
import com.example.phsar_agri.data.repository.CropInput
import com.example.phsar_agri.data.repository.CropRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PostProductUiState(
    val photos: List<Uri> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val createdCropId: String? = null
)

class PostProductViewModel(
    private val repo: CropRepository = CropRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostProductUiState())
    val uiState: StateFlow<PostProductUiState> = _uiState.asStateFlow()

    fun addPhotos(uris: List<Uri>) {
        _uiState.update {
            it.copy(photos = (it.photos + uris).distinct().take(CropOptions.MAX_PHOTOS))
        }
    }

    fun removePhoto(uri: Uri) {
        _uiState.update { it.copy(photos = it.photos - uri) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun post(
        context: Context,
        farmerName: String,
        name: String,
        description: String,
        category: String,
        priceText: String,
        unit: String,
        quantityText: String,
        location: String
    ) {
        val price = priceText.trim().toDoubleOrNull()
        val quantity = quantityText.trim().toDoubleOrNull()

        val error = when {
            _uiState.value.photos.isEmpty() -> "Add at least one photo."
            name.isBlank() -> "Enter the product name."
            name.trim().length > 80 -> "Product name is too long (max 80 characters)."
            category.isBlank() -> "Choose a category."
            price == null || price <= 0 -> "Enter a valid price."
            unit.isBlank() -> "Choose a unit."
            quantity == null || quantity < 0 -> "Enter a valid quantity."
            location.isBlank() -> "Choose a province."
            description.length > 1000 -> "Description is too long (max 1000 characters)."
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val input = CropInput(
                name = name.trim(),
                description = description.trim(),
                category = category,
                price = price!!,
                unit = unit,
                quantity = quantity!!,
                location = location
            )
            repo.createCrop(context, input, farmerName, _uiState.value.photos)
                .onSuccess { cropId ->
                    _uiState.update { it.copy(isLoading = false, createdCropId = cropId) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = friendlyMessage(e)) }
                }
        }
    }

    private fun friendlyMessage(e: Throwable): String {
        val msg = e.message.orEmpty()
        return when {
            msg.contains("PERMISSION_DENIED", ignoreCase = true) ->
                "Only farmers can post products. Switch to Farmer in your profile."
            msg.isNotBlank() -> msg
            else -> "Could not publish the product. Please try again."
        }
    }
}