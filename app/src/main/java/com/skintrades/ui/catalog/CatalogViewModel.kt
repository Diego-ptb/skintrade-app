package com.skintrades.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skintrades.data.local.TokenManager
import com.skintrades.data.remote.ApiClient
import com.skintrades.data.remote.dto.AddToInventoryRequest
import com.skintrades.data.remote.dto.CatalogItemSummaryDto
import com.skintrades.data.repository.CatalogRepository
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.skintrades.domain.search.SearchDomain
import com.skintrades.domain.search.SearchSpec
import com.skintrades.domain.search.builders.CatalogSearchSpecBuilder
import com.skintrades.domain.search.NormalizedSchema
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import com.skintrades.ui.i18n.EnStrings
import com.skintrades.ui.i18n.EsStrings

class CatalogViewModel(
    private val tokenManager: TokenManager,
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CatalogUiState>(CatalogUiState.Loading)
    val uiState: StateFlow<CatalogUiState> = _uiState

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    // SearchSpec Integration
    private val _filterSchema = MutableStateFlow<NormalizedSchema?>(null)
    val filterSchema: StateFlow<NormalizedSchema?> = _filterSchema.asStateFlow()

    private val _catalogItems = MutableStateFlow<PagingData<CatalogItemSummaryDto>>(PagingData.empty())
    val catalogItems: StateFlow<PagingData<CatalogItemSummaryDto>> = _catalogItems.asStateFlow()

    val searchSpec = SearchSpec(
        domainType = SearchDomain.CATALOG,
        builder = CatalogSearchSpecBuilder(),
        onData = { schema -> _filterSchema.value = schema },
        onSpecChange = { /* UI observes searchSpec.currentSpec directly */ },
        onQueryChange = { params ->
            // Trigger data fetch when query params change
            val token = tokenManager.getToken()
            if (token != null) {
                observeCatalog(params)
            }
        }
    )

    init {
        initializeData()
    }

    private fun getStrings() = if (tokenManager.getLanguage() == "es") EsStrings else EnStrings

    private fun initializeData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 0. Initialize SearchSpec (Fetch Filters)
                val filterService = ApiClient.createFilterService()
                val filterResponse = filterService.getFilterOptions().execute()
                if (filterResponse.isSuccessful && filterResponse.body() != null) {
                    searchSpec.initialize(filterResponse.body()!!)
                } else {
                    // Handle filter fetch error silently or with a default empty spec?
                    // For now, we proceed, but filters won't be available
                }

                // Initial fetch with default params
                observeCatalog(searchSpec.getQueryParams())
                _uiState.value = CatalogUiState.Success

            } catch (e: Exception) {
                val strings = getStrings()
                _uiState.value = CatalogUiState.Error("Init Error: ${e.message}")
            }
        }
    }

    private fun observeCatalog(params: Map<String, String>) {
        viewModelScope.launch {
            catalogRepository.catalogStream(params)
                .cachedIn(viewModelScope)
                .collect { pagingData ->
                    _catalogItems.value = pagingData
                }
        }
    }

    fun updateSearch(query: String) {
        searchSpec.updateField("search", query)
    }

    fun updateSpec(spec: Map<String, Any?>) {
        for ((key, value) in spec) {
            searchSpec.updateField(key, value)
        }
    }

    fun clearFilters() {
        searchSpec.clear()
    }

    fun addToInventory(item: CatalogItemSummaryDto) {
        val token = tokenManager.getToken() ?: return
        val userId = tokenManager.getUserId() ?: return
        val strings = getStrings()

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val inventoryService = ApiClient.createInventoryService(token)
                val category = searchSpec.currentSpec.value["type"] as? String ?: "skins"
                val request = AddToInventoryRequest(
                    userId = userId,
                    category = category,
                    itemId = item.id,
                    acquiredPrice = item.price
                )
                val response = inventoryService.addToInventory(request).execute()
                if (response.isSuccessful) {
                    _uiEvent.send(UiEvent.ShowToast(strings.itemAddedToInventory))
                } else {
                    _uiEvent.send(UiEvent.ShowToast(strings.failedToAddItem))
                }
            } catch (e: Exception) {
                _uiEvent.send(UiEvent.ShowToast(strings.failedToAddItem))
            }
        }
    }
}

sealed class CatalogUiState {
    object Loading : CatalogUiState()
    object Success : CatalogUiState()
    data class Error(val message: String) : CatalogUiState()
}

sealed class UiEvent {
    data class ShowToast(val message: String) : UiEvent()
}