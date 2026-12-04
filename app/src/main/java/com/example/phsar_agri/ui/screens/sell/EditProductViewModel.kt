package com.example.phsar_agri.ui.screens.sell

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.model.CropOptions
import com.example.phsar_agri.data.repository.CropInput
import com.example.phsar_agri.data.repository.CropRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditProductUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,          // product not found / not yours
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val priceText: String = "",
    val unit: String = "",
    val quantityText: String = "",
    val location: String = "",
    val keptImageUrls: List<String> = emptyList(), // old photos the farmer keeps
    val newPhotos: List<Uri> = emptyList(),        // new photos picked from the gallery
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
) {
    val photoCount: Int get() = keptImageUrls.size + newPhotos.size
}

class EditProductViewModel(
    private val repo: CropRepository = CropRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProductUiState())
    val uiState: StateFlow<EditProductUiState> = _uiState.asStateFlow()

    private var cropId: String? = null

    /** Loads the product once and fills the form. */
    fun load(id: String) {
        if (cropId == id) return
        cropId = id
        viewModelScope.launch {
            val crop = repo.getCrop(id).getOrNull()
            when {
                crop == null -> _uiState.update {
                    it.copy(isLoading = false, loadError = "This product could not be found.")
                }
                crop.farmerId != auth.currentUser?.uid -> _uiState.update {
                    it.copy(isLoading = false, loadError = "You can only edit your own products.")
                }
                else -> _uiState.value = EditProductUiState(
                    isLoading = false,
                    name = crop.name,
                    description = crop.description,
                    category = crop.category,
                    priceText = crop.price.toPlainText(),
                    unit = crop.priceUnit,
                    quantityText = crop.quantity.toPlainText(),
                    location = crop.location,
                    keptImageUrls = crop.imageUrls
                )
            }
        }
    }

    // ----- Form changes -----
    fun onNameChange(v: String) = _uiState.update { it.copy(name = v, errorMessage = null) }
    fun onDescriptionChange(v: String) = _uiState.update { it.copy(description = v, errorMessage = null) }
    fun onCategoryChange(v: String) = _uiState.update { it.copy(category = v, errorMessage = null) }
    fun onPriceChange(v: String) = _uiState.update { it.copy(priceText = v, errorMessage = null) }
    fun onUnitChange(v: String) = _uiState.update { it.copy(unit = v, errorMessage = null) }
    fun onQuantityChange(v: String) = _uiState.update { it.copy(quantityText = v, errorMessage = null) }
    fun onLocationChange(v: String) = _uiState.update { it.copy(location = v, errorMessage = null) }

    // ----- Photos -----
    fun addPhotos(uris: List<Uri>) = _uiState.update {
        val room = CropOptions.MAX_PHOTOS - it.keptImageUrls.size
        it.copy(newPhotos = (it.newPhotos + uris).distinct().take(room), errorMessage = null)
    }
    fun removeOldPhoto(url: String) = _uiState.update { it.copy(keptImageUrls = it.keptImageUrls - url) }
    fun removeNewPhoto(uri: Uri) = _uiState.update { it.copy(newPhotos = it.newPhotos - uri) }

    // ----- Save -----
    fun save(context: Context) {
        val id = cropId ?: return
        val s = _uiState.value
        if (s.isSaving) return

        val price = s.priceText.replace("$", "").substringBefore("/").trim().toDoubleOrNull()
        val quantity = s.quantityText.trim().toDoubleOrNull()

        val error = when {
            s.photoCount == 0 -> "Keep or add at least one photo."
            s.name.isBlank() -> "Enter the product name."
            s.name.trim().length > 80 -> "Product name is too long (max 80 characters)."
            s.category.isBlank() -> "Choose a category."
            price == null || price <= 0 -> "Enter a valid price."
            s.unit.isBlank() -> "Choose a unit."
            quantity == null || quantity < 0 -> "Enter a valid quantity."
            s.location.isBlank() -> "Choose a province."
            s.description.length > 1000 -> "Description is too long (max 1000 characters)."
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }

        viewModelScope.launch {
            val input = CropInput(
                name = s.name.trim(),
                description = s.description.trim(),
                category = s.category,
                price = price!!,
                unit = s.unit,
                quantity = quantity!!,
                location = s.location
            )
            repo.updateCrop(context, id, input, s.keptImageUrls, s.newPhotos)
                .onSuccess { _uiState.update { it.copy(isSaving = false, isSaved = true) } }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = e.message ?: "Could not save changes. Please try again.")
                    }
                }
        }
    }
}

/** 0.8 -> "0.8", 120.0 -> "120" (no ugly ".0") */
private fun Double.toPlainText(): String =
    if (this % 1.0 == 0.0) toLong().toString() else toString()