package com.example.phsar_agri.ui.screens.farmer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.model.Crop
import com.example.phsar_agri.data.model.Review
import com.example.phsar_agri.data.model.User
import com.example.phsar_agri.data.repository.CropRepository
import com.example.phsar_agri.data.repository.FarmerRepository
import com.example.phsar_agri.data.repository.ReviewRepository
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
    val reviews: List<Review> = emptyList(),
    val myId: String = "",              // "" = guest
    val isMe: Boolean = false,          // the logged-in user is looking at their own profile
    val errorMessage: String? = null
) {
    /** Average stars, e.g. 4.5 (0.0 when there are no reviews). */
    val averageRating: Double
        get() = if (reviews.isEmpty()) 0.0 else reviews.map { it.rating }.average()

    /** Did I already review this farmer? */
    val hasMyReview: Boolean
        get() = myId.isNotEmpty() && reviews.any { it.reviewerId == myId }
}

class FarmerProfileViewModel(
    private val farmerRepo: FarmerRepository = FarmerRepository(),
    private val cropRepo: CropRepository = CropRepository(),
    private val reviewRepo: ReviewRepository = ReviewRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FarmerProfileUiState())
    val uiState: StateFlow<FarmerProfileUiState> = _uiState.asStateFlow()

    private var cropsJob: Job? = null
    private var reviewsJob: Job? = null

    /** Called every time the screen opens (fresh data after Log In, Edit or a new review). */
    fun load(farmerId: String) {
        val me = auth.currentUser?.uid.orEmpty()
        _uiState.update { it.copy(myId = me, isMe = farmerId == me) }

        // Farmer info (once)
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

        // Products (live)
        cropsJob?.cancel()
        cropsJob = viewModelScope.launch {
            cropRepo.observeMyCrops(farmerId)
                .catch { /* keep the profile visible even if products fail */ }
                .collect { list -> _uiState.update { it.copy(crops = list) } }
        }

        // Reviews (live)
        reviewsJob?.cancel()
        reviewsJob = viewModelScope.launch {
            reviewRepo.observeFarmerReviews(farmerId)
                .catch { /* keep the profile visible even if reviews fail */ }
                .collect { list -> _uiState.update { it.copy(reviews = list) } }
        }
    }
}