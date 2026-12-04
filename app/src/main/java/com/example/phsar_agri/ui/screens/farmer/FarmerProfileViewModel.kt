package com.example.phsar_agri.ui.screens.farmer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.model.Crop
import com.example.phsar_agri.data.model.User
import com.example.phsar_agri.data.repository.CropRepository
import com.example.phsar_agri.data.repository.FarmerRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FarmerProfileUiState(
    val isLoading: Boolean = true,
    val farmer: User? = null,
    val crops: List<Crop> = emptyList(),
    val isMe: Boolean = false,          // the logged-in user is looking at their own profile
    val errorMessage: String? = null
)

class FarmerProfileViewModel(
    private val farmerRepo: FarmerRepository = FarmerRepository(),
    private val cropRepo: CropRepository = CropRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FarmerProfileUiState())
    val uiState: StateFlow<FarmerProfileUiState> = _uiState.asStateFlow()

    private var cropsJob: Job? = null

    /** Called every time the screen opens (fresh data after Log In or Edit). */
    fun load(farmerId: String) {
        _uiState.update { it.copy(isMe = farmerId == auth.currentUser?.uid) }

        viewModelScope.launch {
            val farmer = farmerRepo.getFarmer(farmerId).getOrNull()
            _uiState.update {
                if (farmer == null) {
                    it.copy(isLoading = false, errorMessage = "This farmer's profile isn't available.")
                } else {
                    it.copy(isLoading = false, farmer = farmer, errorMessage = null)
                }
            }
        }

        // Live list of this farmer's products (same query as My Products)
        cropsJob?.cancel()
        cropsJob = viewModelScope.launch {
            cropRepo.observeMyCrops(farmerId)
                .catch { /* keep the profile visible even if products fail */ }
                .collect { list -> _uiState.update { it.copy(crops = list) } }
        }
    }
}