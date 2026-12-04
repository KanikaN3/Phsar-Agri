package com.example.phsar_agri.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.model.Crop
import com.example.phsar_agri.data.model.User
import com.example.phsar_agri.data.repository.CropRepository
import com.example.phsar_agri.data.repository.FarmerRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductDetailsUiState(
    val isLoading: Boolean = true,
    val crop: Crop? = null,
    val farmer: User? = null,
    val isOwner: Boolean = false,       // true = the logged-in farmer posted this product
    val errorMessage: String? = null
)

class ProductDetailsViewModel(
    private val cropRepo: CropRepository = CropRepository(),
    private val farmerRepo: FarmerRepository = FarmerRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailsUiState())
    val uiState: StateFlow<ProductDetailsUiState> = _uiState.asStateFlow()

    /** Called every time the screen opens, so it shows fresh data after Edit or Log In. */
    fun load(cropId: String) {
        viewModelScope.launch {
            val crop = cropRepo.getCrop(cropId).getOrNull()
            if (crop == null) {
                _uiState.update {
                    it.copy(isLoading = false, crop = null, errorMessage = "This product is no longer available.")
                }
                return@launch
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    crop = crop,
                    isOwner = crop.farmerId == auth.currentUser?.uid,
                    errorMessage = null
                )
            }
            // Farmer info (name, phone, province) comes from the users collection
            val farmer = farmerRepo.getFarmer(crop.farmerId).getOrNull()
            _uiState.update { it.copy(farmer = farmer) }
        }
    }
}