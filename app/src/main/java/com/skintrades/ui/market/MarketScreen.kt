@file:Suppress("EXPERIMENTAL_API_USAGE")

package com.skintrades.ui.market

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.skintrades.util.CurrencyConverter
import com.skintrades.data.remote.dto.ListingDto
import com.skintrades.data.remote.dto.MostViewedItemDto
import com.skintrades.ui.components.HtmlText
import com.skintrades.ui.components.FilterDropdown
import com.skintrades.ui.i18n.LocalAppStrings
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.LoadState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketScreen(
    viewModel: MarketViewModel,
    onNavigateToPurchaseConfirmation: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()
    val filterSchema by viewModel.filterSchema.collectAsState()
    val currentSpec by viewModel.searchSpec.currentSpec.collectAsState()
    val itemDetails by viewModel.itemDetails.collectAsState()
    val strings = LocalAppStrings.current
    val listings = viewModel.listings.collectAsLazyPagingItems()
    val mostViewed by viewModel.mostViewedItems.collectAsState()

    val sheetState = rememberModalBottomSheetState()
    var showFilterSheet by remember { mutableStateOf(false) }
    var showItemModal by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event: UiEvent ->
            when (event) {
                is UiEvent.ShowToast -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
             Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp)
            ) {
                // Search Bar and Filter Button Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Styled Search Bar
                    OutlinedTextField(
                        value = (currentSpec["query"] as? String) ?: "",
                        onValueChange = { viewModel.updateSearch(it) },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        placeholder = { Text(strings.itemsFound) }, // Or generic search placeholder
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        shape = MaterialTheme.shapes.medium,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    // Filter Button
                    FilledTonalButton(
                        onClick = { showFilterSheet = true },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.height(56.dp)
                    ) {
                        Icon(Icons.Default.List, contentDescription = strings.filtersButton)
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))

                // Tabs
                TabRow(selectedTabIndex = activeTab.ordinal) {
                    MarketTab.values().forEach { tab ->
                        Tab(
                            selected = activeTab == tab,
                            onClick = { viewModel.setActiveTab(tab) },
                            text = { 
                                Text(when (tab) {
                                    MarketTab.ALL_LISTINGS -> strings.tabAll
                                    MarketTab.MY_LISTINGS -> strings.tabMyListings
                                }) 
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (val state = uiState) {
                is MarketUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is MarketUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = state.message, color = MaterialTheme.colorScheme.error)
                    }
                }
                is MarketUiState.Success -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        
                        // Most Viewed (Only on All Listings)
                        if (activeTab == MarketTab.ALL_LISTINGS && mostViewed.isNotEmpty()) {
                            Text(
                                text = strings.mostViewedLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(mostViewed) { item ->
                                    MostViewedCard(item, onClick = {
                                        viewModel.loadItemDetailsFromMostViewed(item)
                                        showItemModal = true
                                    })
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Listings Grid
                        val refreshState = listings.loadState.refresh
                        when (refreshState) {
                            is LoadState.Loading -> Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                            is LoadState.Error -> {
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    ErrorItem(refreshState.error.localizedMessage ?: strings.errorFetchListings) { listings.retry() }
                                }
                            }
                            else -> LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(listings.itemCount) { index ->
                                    listings[index]?.let { listing ->
                                        ListingCard(
                                            listing = listing,
                                            isMyListing = activeTab == MarketTab.MY_LISTINGS,
                                            onBuy = { 
                                                viewModel.selectListingForPurchase(listing)
                                                onNavigateToPurchaseConfirmation()
                                            },
                                            onCancel = { viewModel.cancelListing(listing) },
                                            onClick = {
                                                viewModel.loadItemDetails(listing)
                                                showItemModal = true
                                            }
                                        )
                                    }
                                }
                                listings.apply {
                                    when (loadState.append) {
                                        is LoadState.Loading -> item {
                                            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                                CircularProgressIndicator()
                                            }
                                        }
                                        is LoadState.Error -> item {
                                            val error = loadState.append as LoadState.Error
                                            ErrorItem(error.error.localizedMessage ?: strings.errorFetchListings) { retry() }
                                        }
                                        else -> {}
                                    }
                                }
                            }
                        }
                     }
                 }
             }

            if (showFilterSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showFilterSheet = false },
                    sheetState = sheetState
                ) {
                    filterSchema?.let { schema ->
                        com.skintrades.ui.components.FilterSheetContent(
                            filterSchema = schema.filters,
                            currentSpec = currentSpec,
                            strings = strings,
                            onApply = { spec ->
                                // VM updates state directly via updateSpec logic if we had it, 
                                // but here we just close because updates are live or via apply button in sheet
                                // Actually FilterSheetContent calls onApply with spec.
                                // We need to ensure VM handles it.
                                showFilterSheet = false
                            },
                            onClear = {
                                viewModel.clearFilters()
                                showFilterSheet = false
                            },
                            onUpdateField = { key, value ->
                                viewModel.searchSpec.updateField(key, value)
                            }
                        )
                    }
                }
            }

            // Item Details Modal
            if (showItemModal) {
                itemDetails?.let { details ->
                    ItemDetailModal(
                        itemDetails = details,
                        onBuy = {
                            details.listing?.let { listing ->
                                viewModel.selectListingForPurchase(listing)
                                onNavigateToPurchaseConfirmation()
                            }
                            showItemModal = false
                        },
                        onClose = { showItemModal = false }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingCard(
    listing: ListingDto,
    isMyListing: Boolean,
    onBuy: () -> Unit,
    onCancel: () -> Unit,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            AsyncImage(
                model = listing.itemImage,
                contentDescription = listing.itemName,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(8.dp))
            HtmlText(
                text = listing.itemName,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = CurrencyConverter.formatPriceInClp(listing.price),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (isMyListing) {
                Button(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(strings.cancelButton)
                }
            } else {
                Button(
                    onClick = onBuy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.buyButton)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MostViewedCard(item: MostViewedItemDto, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(140.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            AsyncImage(
                model = item.image,
                contentDescription = item.itemName,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(4.dp))
            HtmlText(
                text = item.itemName,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ItemDetailModal(
    itemDetails: ItemDetails,
    onBuy: () -> Unit,
    onClose: () -> Unit
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Close button
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = strings.closeButton)
                    }
                }

                Text(
                    text = itemDetails.itemName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                AsyncImage(
                    model = itemDetails.image,
                    contentDescription = itemDetails.itemName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Suggested Price
                itemDetails.suggestedPrice?.let {
                    Text(
                        text = "${strings.suggestedPriceLabel} ${CurrencyConverter.formatPriceInClp(it)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Listing Price if available
                itemDetails.listing?.let {
                    Text(
                        text = "${strings.listingPriceLabel} ${CurrencyConverter.formatPriceInClp(it.price)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Price History
                if (itemDetails.priceHistory.isNotEmpty()) {
                    Text(
                        text = strings.priceHistoryLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    PriceHistoryGraph(
                        history = itemDetails.priceHistory,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium)
                            .padding(8.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Rarity
                itemDetails.rarityName?.let {
                    HtmlText(
                        text = it,
                        color = itemDetails.rarityColor?.let { color ->
                            try {
                                android.graphics.Color.parseColor(color)
                            } catch (e: Exception) {
                                android.graphics.Color.GRAY
                            }
                        } ?: android.graphics.Color.GRAY
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Buy Button if listing available
                itemDetails.listing?.let {
                    Button(
                        onClick = onBuy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.buyNowButton)
                    }
                }
            }
        }
    }
}

@Composable
fun PriceHistoryGraph(
    history: List<com.skintrades.data.remote.dto.PriceHistoryDto>,
    modifier: Modifier = Modifier
) {
    val prices = history.map { it.price }
    if (prices.isEmpty()) return

    val minPrice = prices.minOrNull() ?: 0.0
    val maxPrice = prices.maxOrNull() ?: 100.0
    val priceRange = maxPrice - minPrice

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        if (prices.size == 1) {
            drawCircle(
                color = Color.Red,
                radius = 4.dp.toPx(),
                center = Offset(width / 2, height / 2)
            )
            return@Canvas
        }

        val points = prices.mapIndexed { index, price ->
            val x = (index.toFloat() / (prices.size - 1)) * width
            val normalizedY = if (priceRange == 0.0) 0.5f else ((price - minPrice) / priceRange).toFloat()
            val y = height - (normalizedY * height)
            Offset(x, y)
        }

        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }

        drawPath(
            path = path,
            color = Color.Blue,
            style = Stroke(width = 4.dp.toPx())
        )

        points.forEach {
            drawCircle(
                color = Color.Red,
                radius = 4.dp.toPx(),
                center = it
            )
        }
    }
}

@Composable
private fun ErrorItem(message: String, onRetry: () -> Unit) {
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message, color = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onRetry) { Text(strings.retryButton) }
    }
}
