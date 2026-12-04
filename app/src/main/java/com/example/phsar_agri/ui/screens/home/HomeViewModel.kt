package com.example.phsar_agri.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.model.Crop
import com.example.phsar_agri.data.repository.CropRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val ALL_CATEGORIES = "All"
const val ALL_PROVINCES = "All provinces"

enum class SortOption(val label: String) {
    NEWEST("Newest first"),
    PRICE_LOW("Price: low to high"),
    PRICE_HIGH("Price: high to low")
}

/** Everything the buyer can filter by. */
data class ProductFilters(
    val category: String = ALL_CATEGORIES,
    val province: String = ALL_PROVINCES,
    val minPrice: Double? = null,
    val maxPrice: Double? = null,
    val sort: SortOption = SortOption.NEWEST
) {
    /** How many filters are set on the Filter screen (category already shows in the chips). */
    val extraCount: Int
        get() = listOf(
            province != ALL_PROVINCES,
            minPrice != null,
            maxPrice != null,
            sort != SortOption.NEWEST
        ).count { it }
}

data class HomeUiState(
    val isLoading: Boolean = true,
    val products: List<Crop> = emptyList(),   // after search + filters
    val totalCount: Int = 0,                  // all products in the app
    val filters: ProductFilters = ProductFilters(),
    val errorMessage: String? = null
)

class HomeViewModel(
    repo: CropRepository = CropRepository()
) : ViewModel() {

    // The search text is its own StateFlow so typing stays smooth
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val filters = MutableStateFlow(ProductFilters())
    private val allCrops = MutableStateFlow<List<Crop>?>(null)   // null = still loading
    private val error = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repo.observeAllCrops()
                .catch { e ->
                    error.value = e.message ?: "Could not load products."
                    allCrops.value = emptyList()
                }
                .collect { allCrops.value = it }
        }
    }

    val uiState: StateFlow<HomeUiState> =
        combine(allCrops, _query, filters, error) { crops, q, f, err ->
            val all = crops.orEmpty()
            HomeUiState(
                isLoading = crops == null,
                products = filterProducts(all, q, f),
                totalCount = all.size,
                filters = f,
                errorMessage = err
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun onQueryChange(text: String) { _query.value = text }

    fun onCategoryChange(cat: String) = filters.update { it.copy(category = cat) }

    fun applyFilters(newFilters: ProductFilters) { filters.value = newFilters }

    /** For the "Show N products" button: how many would match, before applying. */
    fun previewCount(draft: ProductFilters): Int =
        filterProducts(allCrops.value.orEmpty(), _query.value, draft).size

    fun clearFilters() {
        _query.value = ""
        filters.value = ProductFilters()
    }
}

private fun filterProducts(crops: List<Crop>, query: String, f: ProductFilters): List<Crop> {
    val list = crops.filter { crop ->
        (f.category == ALL_CATEGORIES || crop.category == f.category) &&
                (f.province == ALL_PROVINCES || crop.location == f.province) &&
                (f.minPrice == null || crop.price >= f.minPrice) &&
                (f.maxPrice == null || crop.price <= f.maxPrice) &&
                crop.matches(query)
    }
    return when (f.sort) {
        SortOption.NEWEST -> list                       // already newest first
        SortOption.PRICE_LOW -> list.sortedBy { it.price }
        SortOption.PRICE_HIGH -> list.sortedByDescending { it.price }
    }
}

/** Search in name, province, farmer name and category (ignores upper/lower case). */
private fun Crop.matches(query: String): Boolean {
    val q = query.trim()
    if (q.isEmpty()) return true
    return listOf(name, location, farmerName, category).any { it.contains(q, ignoreCase = true) }
}