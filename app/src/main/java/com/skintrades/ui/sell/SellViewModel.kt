package com.skintrades.ui.sell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skintrades.data.remote.ApiClient
import com.skintrades.data.local.TokenManager
import com.skintrades.data.remote.dto.CreateListingRequest
import com.skintrades.data.remote.dto.InventoryItemDto
import com.skintrades.data.remote.dto.PriceHistoryDto
import com.skintrades.data.remote.dto.UpdateInventoryItemRequest
import com.skintrades.ui.i18n.EnStrings
import com.skintrades.ui.i18n.EsStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class SellUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val item: InventoryItemDto? = null,
    val suggestedPrice: Double? = null,
    val priceHistory: List<PriceHistoryDto> = emptyList(),
    val isSuccess: Boolean = false
)

class SellViewModel(private val tokenManager: TokenManager) : ViewModel() {

    private val _uiState = MutableStateFlow(SellUiState())
    val uiState: StateFlow<SellUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    fun loadItem(itemId: String) {
        val token = tokenManager.getToken() ?: return
        val userId = tokenManager.getUserId() ?: return

        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                // 1. Fetch Item Details (from Inventory API to get fresh data)
                // Note: Ideally we should have a getInventoryItemById endpoint, 
                // but for now we might need to rely on passing the item or fetching inventory.
                // Assuming we can fetch the specific item or we pass it via navigation arguments (which is tricky for complex objects).
                // Let's try to fetch inventory and find the item for now as a fallback if we don't have a direct endpoint.
                // BETTER APPROACH: The user is navigating from Home, so we could pass the item ID.
                // But we need the full item details. 
                // Let's assume we fetch the user's inventory and filter by ID for now, or use a specific endpoint if available.
                // Looking at ApiService, we only have getUserInventory.
                
                val inventoryService = ApiClient.createInventoryService(token)
                val response = inventoryService.getUserInventory(userId, null, null, null, null, null).execute()
                
                if (response.isSuccessful && response.body() != null) {
                    val item = response.body()!!.content.find { it.id == itemId }
                    if (item != null) {
                        _uiState.value = _uiState.value.copy(item = item)
                        fetchSellData(item)
                    } else {
                        _uiState.value = _uiState.value.copy(isLoading = false, error = "Item not found")
                    }
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = "Failed to load item")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    private fun fetchSellData(item: InventoryItemDto) {
        val token = tokenManager.getToken() ?: return
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val marketplaceService = ApiClient.createMarketplaceService(token)
                
                // Fetch suggested price
                val suggestedPriceResponse = marketplaceService.getSuggestedPrice(item.itemType, item.catalogItemId).execute()
                val suggestedPrice = if (suggestedPriceResponse.isSuccessful) suggestedPriceResponse.body() else null
                
                // Fetch price history
                val historyResponse = marketplaceService.getPriceHistory(item.itemType, item.catalogItemId, limit = 10).execute()
                val priceHistory = if (historyResponse.isSuccessful) historyResponse.body() ?: emptyList() else emptyList()
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    suggestedPrice = suggestedPrice,
                    priceHistory = priceHistory
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "Failed to fetch market data")
            }
        }
    }

    fun sellItem(price: Double, wearValue: Double?, stattrak: Boolean?, souvenir: Boolean?) {
        val currentState = _uiState.value
        val item = currentState.item ?: return
        val token = tokenManager.getToken() ?: return
        val userId = tokenManager.getUserId() ?: return
        val strings = if (tokenManager.getLanguage() == "es") EsStrings else EnStrings

        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = currentState.copy(isLoading = true, error = null)
            try {
                val inventoryService = ApiClient.createInventoryService(token)
                val marketplaceService = ApiClient.createMarketplaceService(token)

                // 1. Check if update is needed
                val needsUpdate = (wearValue != null && wearValue != item.wearValue) ||
                                  (stattrak != null && stattrak != item.stattrak) ||
                                  (souvenir != null && souvenir != item.souvenir)

                if (needsUpdate) {
                    val updateRequest = UpdateInventoryItemRequest(
                        wearValue = wearValue,
                        stattrak = stattrak,
                        souvenir = souvenir
                    )
                    val updateResponse = inventoryService.updateItem(item.id, updateRequest).execute()
                    if (!updateResponse.isSuccessful) {
                        throw Exception("Failed to update item properties")
                    }
                }

                // 2. Create Listing
                val listingRequest = CreateListingRequest(
                    userId = userId,
                    inventoryItemId = item.id,
                    price = price
                )
                val listingResponse = marketplaceService.createListing(listingRequest).execute()

                if (listingResponse.isSuccessful) {
                    _uiEvent.send(UiEvent.ShowToast(strings.itemListedSuccessfully))
                    _uiState.value = _uiState.value.copy(isLoading = false, isSuccess = true)
                } else {
                    throw Exception("Failed to create listing: ${listingResponse.message()}")
                }

            } catch (e: Exception) {
                _uiEvent.send(UiEvent.ShowToast(strings.failedToListItem))
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }
    
    fun resetSuccess() {
        _uiState.value = _uiState.value.copy(isSuccess = false)
    }

    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
    }
}
