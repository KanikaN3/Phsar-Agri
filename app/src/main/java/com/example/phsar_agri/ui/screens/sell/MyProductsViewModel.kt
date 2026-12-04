package com.example.phsar_agri.ui.screens.sell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.model.Crop
import com.example.phsar_agri.data.repository.CropRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyProductsUiState(
    val isLoading: Boolean = true,
    val crops: List<Crop> = emptyList(),
    val errorMessage: String? = null,
    val deletingId: String? = null
)

class MyProductsViewModel(
    private val repo: CropRepository = CropRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyProductsUiState())
    val uiState: StateFlow<MyProductsUiState> = _uiState.asStateFlow()

    init {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            _uiState.value = MyProductsUiState(isLoading = false, errorMessage = "Please log in again.")
        } else {
            viewModelScope.launch {
                repo.observeMyCrops(uid)
                    .catch { e ->
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = e.message ?: "Could not load your products.")
                        }
                    }
                    .collect { list ->
                        _uiState.update { it.copy(isLoading = false, crops = list, errorMessage = null) }
                    }
            }
        }
    }

    fun delete(cropId: String) {
        _uiState.update { it.copy(deletingId = cropId, errorMessage = null) }
        viewModelScope.launch {
            repo.deleteCrop(cropId)
                .onSuccess { _uiState.update { it.copy(deletingId = null) } }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(deletingId = null, errorMessage = e.message ?: "Could not delete the product.")
                    }
                }
        }
    }
}