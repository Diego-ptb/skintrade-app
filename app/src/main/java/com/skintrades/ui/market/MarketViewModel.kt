package com.skintrades.ui.market

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skintrades.data.local.TokenManager
import com.skintrades.data.remote.ApiClient
import com.skintrades.data.remote.dto.*
import com.skintrades.data.repository.MarketplaceRepository
import com.skintrades.domain.search.SearchDomain
import com.skintrades.domain.search.SearchSpec
import com.skintrades.domain.search.builders.MarketplaceSearchSpecBuilder
import com.skintrades.domain.search.NormalizedSchema
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import com.skintrades.ui.i18n.EnStrings
import com.skintrades.ui.i18n.EsStrings

class MarketViewModel(
    private val tokenManager: TokenManager,
    private val marketplaceRepository: MarketplaceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MarketUiState>(MarketUiState.Loading)
    val uiState: StateFlow<MarketUiState> = _uiState

    private val _activeTab = MutableStateFlow(MarketTab.ALL_LISTINGS)
    val activeTab: StateFlow<MarketTab> = _activeTab.asStateFlow()

    private val _itemDetails = MutableStateFlow<ItemDetails?>(null)
    val itemDetails: StateFlow<ItemDetails?> = _itemDetails.asStateFlow()

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    // SearchSpec Integration
    private val _filterSchema = MutableStateFlow<NormalizedSchema?>(null)
    val filterSchema: StateFlow<NormalizedSchema?> = _filterSchema.asStateFlow()

    private val _listings = MutableStateFlow<PagingData<ListingDto>>(PagingData.empty())
    val listings: StateFlow<PagingData<ListingDto>> = _listings.asStateFlow()
    private var listingsJob: Job? = null

    private val _mostViewedItems = MutableStateFlow<List<MostViewedItemDto>>(emptyList())
    val mostViewedItems: StateFlow<List<MostViewedItemDto>> = _mostViewedItems.asStateFlow()

    private val _selectedListing = MutableStateFlow<ListingDto?>(null)
    val selectedListing: StateFlow<ListingDto?> = _selectedListing.asStateFlow()

    val searchSpec = SearchSpec(
        domainType = SearchDomain.MARKETPLACE,
        builder = MarketplaceSearchSpecBuilder(),
        onData = { schema -> _filterSchema.value = schema },
        onSpecChange = { /* UI observes searchSpec.currentSpec directly */ },
        onQueryChange = { params -> 
            val token = tokenManager.getToken()
            if (token != null) {
                observeListings(params, _activeTab.value)
            }
        }
    )

    init {
        initializeData()
    }

    private fun getStrings() = if (tokenManager.getLanguage() == "es") EsStrings else EnStrings

    fun setActiveTab(tab: MarketTab) {
        _activeTab.value = tab
        // Re-fetch listings when tab changes using current params
        val token = tokenManager.getToken()
        if (token != null) {
            observeListings(searchSpec.getQueryParams(), tab)
        }
    }

    private fun initializeData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 0. Initialize SearchSpec (Fetch Filters)
                val filterService = ApiClient.createFilterService()
                val filterResponse = filterService.getFilterOptions().execute()
                if (filterResponse.isSuccessful && filterResponse.body() != null) {
                    searchSpec.initialize(filterResponse.body()!!)
                }

                // 1. Fetch Most Viewed (Only once or on refresh)
                val token = tokenManager.getToken() ?: throw IllegalStateException("No token")
                val marketplaceService = ApiClient.createMarketplaceService(token)
                val mostViewedResponse = marketplaceService.getMostViewed().execute()
                val mostViewed: List<MostViewedItemDto> = if (mostViewedResponse.isSuccessful) {
                    mostViewedResponse.body() ?: emptyList()
                } else {
                    emptyList()
                }

                // 2. Initial Listings Fetch (Triggered by onQueryChange usually, but we do it here to set initial state with mostViewed)
                observeListings(searchSpec.getQueryParams(), _activeTab.value)
                _mostViewedItems.value = mostViewed
                _uiState.value = MarketUiState.Success

            } catch (e: Exception) {
                val strings = getStrings()
                _uiState.value = MarketUiState.Error(e.message ?: strings.unknownError)
            }
        }
    }

    private fun observeListings(params: Map<String, String>, tab: MarketTab) {
        listingsJob?.cancel()
        listingsJob = viewModelScope.launch {
            marketplaceRepository.listingsStream(params, tab == MarketTab.MY_LISTINGS)
                .cachedIn(viewModelScope)
                .collectLatest { pagingData ->
                    _listings.value = pagingData
                }
        }
    }

    fun buyListing(listing: ListingDto) {
        val token = tokenManager.getToken()
        val buyerId = tokenManager.getUserId()
        val strings = getStrings()

        android.util.Log.d("MarketViewModel", "Attempting to buy listing: ${listing.id}")
        android.util.Log.d("MarketViewModel", "Token present: ${token != null}")
        android.util.Log.d("MarketViewModel", "BuyerId: $buyerId")

        if (token == null) {
            android.util.Log.e("MarketViewModel", "No token available")
            return
        }
        
        if (buyerId == null) {
            android.util.Log.e("MarketViewModel", "No userId available")
            viewModelScope.launch {
                _uiEvent.send(UiEvent.ShowToast("Error: Usuario no identificado"))
            }
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val service = ApiClient.createMarketplaceService(token)
                android.util.Log.d("MarketViewModel", "Calling API: /listings/${listing.id}/buy?buyerId=$buyerId")
                val response = service.buyListing(listing.id, buyerId).execute()

                android.util.Log.d("MarketViewModel", "Response code: ${response.code()}")
                
                if (response.isSuccessful) {
                    android.util.Log.d("MarketViewModel", "Purchase successful!")
                    _uiEvent.send(UiEvent.ShowToast(strings.itemPurchasedSuccessfully))
                    observeListings(searchSpec.getQueryParams(), _activeTab.value)
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    android.util.Log.e("MarketViewModel", "Error buying listing: ${response.code()} - $errorBody")
                    _uiEvent.send(UiEvent.ShowToast("${strings.failedToPurchaseItem}: ${response.code()}"))
                }
            } catch (e: Exception) {
                android.util.Log.e("MarketViewModel", "Exception buying listing", e)
                _uiEvent.send(UiEvent.ShowToast("${strings.failedToPurchaseItem}: ${e.message}"))
            }
        }
    }

    fun selectListingForPurchase(listing: ListingDto) {
        _selectedListing.value = listing
    }

    fun clearSelectedListing() {
        _selectedListing.value = null
    }

    fun cancelListing(listing: ListingDto) {
        val token = tokenManager.getToken() ?: return
        val userId = tokenManager.getUserId() ?: return
        val strings = getStrings()

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val service = ApiClient.createMarketplaceService(token)
                val response = service.cancelListing(listing.id, userId).execute()
                
                if (response.isSuccessful) {
                    _uiEvent.send(UiEvent.ShowToast(strings.listingCancelledSuccessfully))
                    observeListings(searchSpec.getQueryParams(), _activeTab.value)
                } else {
                    _uiEvent.send(UiEvent.ShowToast(strings.failedToCancelListing))
                }
            } catch (e: Exception) {
                _uiEvent.send(UiEvent.ShowToast(strings.failedToCancelListing))
            }
        }
    }
    fun updateSearch(query: String) {
        searchSpec.updateField("query", query)
    }

    fun updateSpec(spec: Map<String, Any?>) {
        for ((key, value) in spec) {
            searchSpec.updateField(key, value)
        }
    }

    fun clearFilters() {
        searchSpec.clear()
    }

    fun loadItemDetails(listing: ListingDto) {
        _itemDetails.value = ItemDetails(
            itemType = listing.itemType,
            catalogItemId = listing.catalogItemId,
            itemName = listing.itemName,
            image = listing.itemImage,
            rarityName = listing.rarityName,
            rarityColor = listing.rarityColor,
            suggestedPrice = null,
            priceHistory = emptyList(),
            listing = listing
        )

        viewModelScope.launch(Dispatchers.IO) {
            val token = tokenManager.getToken() ?: return@launch
            val service = ApiClient.createMarketplaceService(token)
            val suggested = service.getSuggestedPrice(listing.itemType, listing.catalogItemId).execute().body()
            val history = service.getPriceHistory(listing.itemType, listing.catalogItemId, 10).execute().body() ?: emptyList()
            _itemDetails.value = _itemDetails.value?.copy(suggestedPrice = suggested, priceHistory = history)
        }
    }

    fun loadItemDetailsFromMostViewed(item: MostViewedItemDto) {
        _itemDetails.value = ItemDetails(
            itemType = item.itemType,
            catalogItemId = item.itemId,
            itemName = item.itemName,
            image = item.image,
            rarityName = item.rarityName,
            rarityColor = item.rarityColor,
            suggestedPrice = null,
            priceHistory = emptyList(),
            listing = null
        )

        viewModelScope.launch(Dispatchers.IO) {
            val token = tokenManager.getToken() ?: return@launch
            val service = ApiClient.createMarketplaceService(token)
            val suggested = service.getSuggestedPrice(item.itemType, item.itemId).execute().body()
            val history = service.getPriceHistory(item.itemType, item.itemId, 10).execute().body() ?: emptyList()
            _itemDetails.value = _itemDetails.value?.copy(suggestedPrice = suggested, priceHistory = history)
        }
    }
}

data class ItemDetails(
    val itemType: String,
    val catalogItemId: String,
    val itemName: String,
    val image: String?,
    val rarityName: String?,
    val rarityColor: String?,
    val suggestedPrice: Double?,
    val priceHistory: List<PriceHistoryDto>,
    val listing: ListingDto?
)

enum class MarketTab {
    ALL_LISTINGS,
    MY_LISTINGS
}

sealed class MarketUiState {
    object Loading : MarketUiState()
    object Success : MarketUiState()
    data class Error(val message: String) : MarketUiState()
}

sealed class UiEvent {
    data class ShowToast(val message: String) : UiEvent()
    // Add more UI events as needed
}
