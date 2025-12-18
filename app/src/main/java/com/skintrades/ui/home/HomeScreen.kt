package com.skintrades.ui.home

import android.graphics.Color.parseColor
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.toArgb
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.skintrades.data.remote.dto.InventoryItemDto
import com.skintrades.domain.search.FilterDefinition
import com.skintrades.domain.search.SearchSpec
import com.skintrades.ui.i18n.LocalAppStrings
import com.skintrades.ui.i18n.AppStrings
import com.skintrades.ui.components.HtmlText
import com.skintrades.ui.components.FilterSheetContent
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.compose.foundation.lazy.grid.LazyGridScope

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToSell: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val filterSchema by viewModel.filterSchema.collectAsState()
    val currentSpec by viewModel.searchSpec.currentSpec.collectAsState()
    val strings = LocalAppStrings.current
    val pagingItems = viewModel.inventoryItems.collectAsLazyPagingItems()

    val sheetState = rememberModalBottomSheetState()
    var showFilterSheet by remember { mutableStateOf(false) }

    Scaffold(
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
                        value = (currentSpec["search"] as? String) ?: "",
                        onValueChange = { viewModel.updateSearch(it) },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        placeholder = { Text(strings.itemsFound) },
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
                        Icon(Icons.Default.List, contentDescription = "Filters")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (val state = uiState) {
                is HomeUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is HomeUiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is HomeUiState.Success -> {
                    val refreshState = pagingItems.loadState.refresh
                    when (refreshState) {
                        is LoadState.Loading -> {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        }
                        is LoadState.Error -> {
                            ErrorItem(
                                message = refreshState.error.localizedMessage ?: strings.errorFetchInventory,
                                onRetry = { pagingItems.retry() }
                            )
                        }
                        else -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                // Stats Row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StatCard(
                                        title = strings.totalInventory,
                                        value = state.totalInventoryCount.toString(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatCard(
                                        title = strings.itemsFound,
                                        value = state.totalItems.toString(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatCard(
                                        title = strings.activeListings,
                                        value = state.activeListings.toString(),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                    contentPadding = PaddingValues(16.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    items(pagingItems.itemCount) { index ->
                                        pagingItems[index]?.let { item ->
                                            InventoryItemCard(
                                                item = item,
                                                onSell = { onNavigateToSell(item.id) }
                                            )
                                        }
                                    }
                                    lazyPagingAppend(pagingItems)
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
                    FilterSheetContent(
                        filterSchema = schema.filters,
                        currentSpec = currentSpec,
                        strings = strings,
                        onApply = { spec ->
                            // Convert map to SearchSpec if needed, or just update VM
                            // Here we assume VM handles the map updates directly via updateSpec
                            // But updateSpec expects SearchSpec object. 
                            // Let's just use the VM methods we added.
                            // Actually, the VM methods update the state directly.
                            // So we just need to close the sheet.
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
    }
}



@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
            Text(text = value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun InventoryItemCard(
    item: InventoryItemDto,
    onSell: () -> Unit
) {
    val strings = LocalAppStrings.current
    val defaultColor = MaterialTheme.colorScheme.surfaceVariant
    val rarityColor = remember(item.rarityColor) {
        item.rarityColor?.let { colorString ->
            try {
                Color(android.graphics.Color.parseColor(colorString))
            } catch (e: Exception) {
                null
            }
        } ?: defaultColor
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = rarityColor.copy(alpha = 0.1f)) // Light background tint
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(item.image)
                    .crossfade(true)
                    .build(),
                contentDescription = item.itemName,
                modifier = Modifier
                    .size(100.dp)
                    .padding(8.dp),
                contentScale = ContentScale.Fit
            )
            
            HtmlText(
                text = item.itemName,
                modifier = Modifier.padding(vertical = 4.dp),
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurface.toArgb()
            )

            if (!item.rarityName.isNullOrBlank()) {
                HtmlText(
                    text = item.rarityName,
                    color = rarityColor.toArgb()
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))

            // Sell Button (Only if Active)
            if (item.status == "ACTIVE") {
                Button(
                    onClick = onSell,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(strings.sellButton)
                }
            }
        }
    }
}

@Composable
private fun ErrorItem(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message, color = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

private fun LazyGridScope.lazyPagingAppend(lazyPagingItems: LazyPagingItems<*>) {
    when (val appendState = lazyPagingItems.loadState.append) {
        is LoadState.Loading -> {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
        is LoadState.Error -> {
            val message = appendState.error.localizedMessage ?: ""
            item {
                ErrorItem(message = message, onRetry = { lazyPagingItems.retry() })
            }
        }
        else -> Unit
    }
}
