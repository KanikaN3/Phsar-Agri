package com.example.phsar_agri.ui.screens.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.model.User
import com.example.phsar_agri.data.repository.FarmerRepository
import com.example.phsar_agri.data.repository.ReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WriteReviewUiState(
    val isLoading: Boolean = true,
    val farmer: User? = null,
    val rating: Int = 0,            // 0 = no star chosen yet
    val comment: String = "",
    val isEditing: Boolean = false, // true = I already reviewed this farmer
    val canReview: Boolean = true,  // false = it's my own profile
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false,
    val errorMessage: String? = null
)

class WriteReviewViewModel(
    private val reviewRepo: ReviewRepository = ReviewRepository(),
    private val farmerRepo: FarmerRepository = FarmerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(WriteReviewUiState())
    val uiState: StateFlow<WriteReviewUiState> = _uiState.asStateFlow()

    private var farmerId: String? = null

    /** Loads the farmer, and my old review if I already wrote one. */
    fun load(id: String) {
        if (farmerId == id) return
        farmerId = id
        viewModelScope.launch {
            val farmer = farmerRepo.getFarmer(id).getOrNull()
            if (farmer == null) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "This farmer isn't available.") }
                return@launch
            }
            if (id == reviewRepo.myId) {
                _uiState.update {
                    it.copy(isLoading = false, farmer = farmer, canReview = false,
                        errorMessage = "You can't review yourself.")
                }
                return@launch
            }
            val mine = reviewRepo.getMyReview(id).getOrNull()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    farmer = farmer,
                    rating = mine?.rating ?: 0,
                    comment = mine?.comment.orEmpty(),
                    isEditing = mine != null
                )
            }
        }
    }

    fun onRatingChange(stars: Int) = _uiState.update { it.copy(rating = stars, errorMessage = null) }

    fun onCommentChange(text: String) {
        if (text.length <= 500) _uiState.update { it.copy(comment = text, errorMessage = null) }
    }

    fun save() {
        val id = farmerId ?: return
        val s = _uiState.value
        if (s.isSaving || !s.canReview) return
        if (s.rating !in 1..5) {
            _uiState.update { it.copy(errorMessage = "Choose 1 to 5 stars.") }
            return
        }
        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            reviewRepo.saveReview(id, s.rating, s.comment)
                .onSuccess { _uiState.update { it.copy(isSaving = false, isSaved = true) } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, errorMessage = friendlyMessage(e)) } }
        }
    }

    fun delete() {
        val id = farmerId ?: return
        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            reviewRepo.deleteMyReview(id)
                .onSuccess { _uiState.update { it.copy(isSaving = false, isDeleted = true) } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, errorMessage = friendlyMessage(e)) } }
        }
    }

    private fun friendlyMessage(e: Throwable): String {
        val msg = e.message.orEmpty()
        return when {
            msg.contains("PERMISSION_DENIED", ignoreCase = true) -> "You can't review this user."
            msg.isNotBlank() -> msg
            else -> "Could not save your review. Please try again."
        }
    }
}