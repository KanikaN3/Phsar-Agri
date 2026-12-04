package com.example.phsar_agri.ui.screens.market

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.model.MarketPrice
import com.example.phsar_agri.data.repository.MarketPriceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MarketPricesUiState(
    val isLoading: Boolean = true,
    val prices: List<MarketPrice> = emptyList(),   // after search
    val totalCount: Int = 0,
    val errorMessage: String? = null
)

class MarketPricesViewModel(
    repo: MarketPriceRepository = MarketPriceRepository()
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val allPrices = MutableStateFlow<List<MarketPrice>?>(null)   // null = loading
    private val error = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repo.observePrices()
                .catch { e ->
                    error.value = e.message ?: "Could not load prices."
                    allPrices.value = emptyList()
                }
                .collect { allPrices.value = it }
        }
    }

    val uiState: StateFlow<MarketPricesUiState> =
        combine(allPrices, _query, error) { prices, q, err ->
            val all = prices.orEmpty()
            MarketPricesUiState(
                isLoading = prices == null,
                prices = all.filter { it.cropName.contains(q.trim(), ignoreCase = true) },
                totalCount = all.size,
                errorMessage = err
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MarketPricesUiState())

    fun onQueryChange(text: String) { _query.value = text }
}