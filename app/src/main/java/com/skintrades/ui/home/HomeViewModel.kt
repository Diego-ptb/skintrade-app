package com.skintrades.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skintrades.data.local.TokenManager
import com.skintrades.data.remote.ApiClient
import com.skintrades.data.remote.dto.InventoryItemDto
import com.skintrades.data.remote.dto.UserProfileDto
import com.skintrades.data.remote.dto.UpdateInventoryItemRequest
import com.skintrades.data.remote.dto.CreateListingRequest
import com.skintrades.data.repository.InventoryRepository
import com.skintrades.domain.search.SearchDomain
import com.skintrades.domain.search.SearchSpec
import com.skintrades.domain.search.builders.InventorySearchSpecBuilder
import com.skintrades.domain.search.NormalizedSchema
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import com.skintrades.ui.i18n.EnStrings
import com.skintrades.ui.i18n.EsStrings

class HomeViewModel(
    private val tokenManager: TokenManager,
    private val inventoryRepository: InventoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState

    val inventoryItems: StateFlow<PagingData<InventoryItemDto>> get() = _inventoryItems
    private val _inventoryItems = MutableStateFlow<PagingData<InventoryItemDto>>(PagingData.empty())
    private var inventoryJob: Job? = null

    // SearchSpec Integration
    private val _filterSchema = MutableStateFlow<NormalizedSchema?>(null)
    val filterSchema: StateFlow<NormalizedSchema?> = _filterSchema.asStateFlow()

    val searchSpec = SearchSpec(
        domainType = SearchDomain.INVENTORY,
        builder = InventorySearchSpecBuilder(),
        onData = { schema -> _filterSchema.value = schema },
        onSpecChange = { /* UI observes searchSpec.currentSpec directly */ },
        onQueryChange = { params -> 
            // Trigger data fetch when query params change
            // We need to ensure we have a token and user ID first
            val token = tokenManager.getToken()
            val userId = tokenManager.getUserId()
            if (token != null && userId != null) {
                observeInventory(params)
            }
        }
    )

    init {
        initializeData()
    }

    private fun getStrings() = if (tokenManager.getLanguage() == "es") EsStrings else EnStrings

    private fun initializeData() {
        val token = tokenManager.getToken()
        if (token == null) {
            _uiState.value = HomeUiState.Error("No token found")
            return
        }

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

                // 1. Get User Profile
                val userService = ApiClient.createUserService(token)
                val userResponse = try {
                    userService.getCurrentUser().execute()
                } catch (e: Exception) {
                    _uiState.value = HomeUiState.Error("User Call Failed: ${e.message}")
                    return@launch
                }

                if (!userResponse.isSuccessful || userResponse.body() == null) {
                    val strings = getStrings()
                    _uiState.value = HomeUiState.Error("User Fetch Error: ${userResponse.code()} ${userResponse.message()}")
                    return@launch
                }

                val user = userResponse.body()!!
                tokenManager.saveUserId(user.id)
                tokenManager.saveUserName(user.fullName)
                tokenManager.saveLanguage(user.language)

                // 2. Get Active Listings (Independent of inventory filters for now)
                val marketplaceService = ApiClient.createMarketplaceService(token)
                val listingsResponse = marketplaceService.getUserListings(user.id, "ACTIVE").execute()
                val activeListingsCount = if (listingsResponse.isSuccessful && listingsResponse.body() != null) {
                    listingsResponse.body()!!.totalElements
                } else {
                    0L // Default or error handling
                }


                // 3. Get Total Inventory Count (Unfiltered)
                val inventoryService = ApiClient.createInventoryService(token)
                val totalInventoryResponse = inventoryService.getUserInventory(
                    userId = user.id, 
                    search = null, 
                    weapon = null, 
                    rarity = null, 
                    type = null, 
                    status = null
                ).execute()
                val totalInventoryCount = if (totalInventoryResponse.isSuccessful) totalInventoryResponse.body()?.totalElements ?: 0L else 0L

                observeInventory(searchSpec.getQueryParams())

                _uiState.value = HomeUiState.Success(
                    user = user,
                    totalItems = totalInventoryCount,
                    totalInventoryCount = totalInventoryCount,
                    activeListings = activeListingsCount
                )

            } catch (e: Exception) {
                val strings = getStrings()
                _uiState.value = HomeUiState.Error("Init Error: ${e.message}")
            }
        }
    }

    private fun observeInventory(params: Map<String, String>) {
        inventoryJob?.cancel()
        inventoryJob = viewModelScope.launch {
            inventoryRepository.inventoryStream(params)
                .cachedIn(viewModelScope)
                .collectLatest { pagingData ->
                     _inventoryItems.value = pagingData
                 }
         }
     }

    // Sell Item Data
    data class SellItemData(
        val suggestedPrice: Double?,
        val priceHistory: List<com.skintrades.data.remote.dto.PriceHistoryDto>
    )

    private val _sellItemData = MutableStateFlow<SellItemData?>(null)
    val sellItemData: StateFlow<SellItemData?> = _sellItemData.asStateFlow()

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

    fun loadMore() { /* handled by Paging */ }

    fun fetchSellData(item: InventoryItemDto) {
        val token = tokenManager.getToken() ?: return
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val marketplaceService = ApiClient.createMarketplaceService(token)
                
                // Fetch suggested price - Use item.itemType instead of hardcoded "catalog"
                val suggestedPriceResponse = marketplaceService.getSuggestedPrice(item.itemType, item.catalogItemId).execute()
                val suggestedPrice = if (suggestedPriceResponse.isSuccessful && suggestedPriceResponse.body() != null) {
                    suggestedPriceResponse.body()
                } else null
                
                // Fetch price history - Use item.itemType instead of hardcoded "catalog"
                val historyResponse = marketplaceService.getPriceHistory(item.itemType, item.catalogItemId, limit = 10).execute()
                val priceHistory = if (historyResponse.isSuccessful && historyResponse.body() != null) {
                    historyResponse.body()!!
                } else emptyList()
                
                _sellItemData.value = SellItemData(suggestedPrice, priceHistory)
            } catch (e: Exception) {
                // Handle error
                _sellItemData.value = SellItemData(null, emptyList())
            }
        }
    }

    fun sellItem(
        item: InventoryItemDto, 
        price: Double, 
        wearValue: Double?, 
        stattrak: Boolean?, 
        souvenir: Boolean?
    ) {
        val token = tokenManager.getToken() ?: return
        val userId = tokenManager.getUserId() ?: return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val inventoryService = ApiClient.createInventoryService(token)
                val marketplaceService = ApiClient.createMarketplaceService(token)

                // 1. Update Item if needed
                if (wearValue != item.wearValue || stattrak != item.souvenir || souvenir != item.souvenir) {
                    val updateRequest = com.skintrades.data.remote.dto.UpdateInventoryItemRequest(
                        stattrak = stattrak,
                        souvenir = souvenir,
                        wearValue = wearValue
                    )
                    val updateResponse = inventoryService.updateItem(item.id, updateRequest).execute()
                    if (!updateResponse.isSuccessful) {
                        return@launch
                    }
                }

                // 2. Create Listing
                val createRequest = com.skintrades.data.remote.dto.CreateListingRequest(
                    userId = userId,
                    inventoryItemId = item.id,
                    price = price
                )
                val createResponse = marketplaceService.createListing(createRequest).execute()
                
                if (createResponse.isSuccessful) {
                    // Refresh inventory
                    observeInventory(searchSpec.getQueryParams())
                    // Refresh listings count
                    val listingsResponse = marketplaceService.getUserListings(userId, "ACTIVE").execute()
                    if (listingsResponse.isSuccessful && listingsResponse.body() != null) {
                        val count = listingsResponse.body()!!.totalElements
                        val currentState = _uiState.value
                        if (currentState is HomeUiState.Success) {
                            _uiState.value = currentState.copy(activeListings = count)
                        }
                    }
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(
        val user: UserProfileDto,
        val totalItems: Long,
        val totalInventoryCount: Long,
        val activeListings: Long
    ) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}
