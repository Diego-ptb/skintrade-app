package com.skintrades.ui.catalog

import android.graphics.Color.parseColor
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.skintrades.data.remote.dto.CatalogItemSummaryDto
import com.skintrades.domain.search.FilterDefinition
import com.skintrades.domain.search.SearchSpec
import com.skintrades.ui.i18n.LocalAppStrings
import com.skintrades.ui.i18n.AppStrings
import com.skintrades.ui.components.HtmlText
import com.skintrades.ui.components.FilterSheetContent
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.skintrades.data.remote.ApiClient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(viewModel: CatalogViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val filterSchema by viewModel.filterSchema.collectAsState()
    val currentSpec by viewModel.searchSpec.currentSpec.collectAsState()
    val strings = LocalAppStrings.current
    val pagingItems = viewModel.catalogItems.collectAsLazyPagingItems()

    val sheetState = rememberModalBottomSheetState()
    var showFilterSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.ShowToast -> {
                    // Mostrar el mensaje original
                    snackbarHostState.showSnackbar(event.message)

                    // Verificar si es mensaje de éxito
                    val esExito = event.message.contains("agregado exitosamente", ignoreCase = true) ||
                            event.message.contains("added successfully", ignoreCase = true)

                    if (esExito) {
                        // Esperar 1.5 segundos
                        kotlinx.coroutines.delay(1500)

                        // Determinar idioma
                        val esEspanol = strings is com.skintrades.ui.i18n.EsStrings

                        try {
                            // Intentar con la API real
                            val boredApi = ApiClient.createPokemonApiService ()
                            val response = boredApi.getPokemon((1..898).random())
                            val actividad = response.name

                            snackbarHostState.showSnackbar(
                                if (esEspanol) "El Pokemon Sorpresa para ti es: $actividad"
                                else "Your surprise Pokemon is: $actividad"
                            )
                        } catch (e: Exception) {
                            // Mensaje amigable cuando falla la conexión
                            val mensajeError = if (esEspanol) {
                                "Te iba a dar un pokemon pero me desconecte. ¡Sigue explorando!"
                            } else {
                                "I was going to give you a Pokémon, but I got logged off. Keep exploring!"
                            }

                            snackbarHostState.showSnackbar(mensajeError)
                        }
                    }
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
                is CatalogUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is CatalogUiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is CatalogUiState.Success -> {
                    val refreshState = pagingItems.loadState.refresh
                    when (refreshState) {
                        is LoadState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        is LoadState.Error -> ErrorItem(refreshState.error.localizedMessage ?: strings.errorFetchInventory) { pagingItems.retry() }
                        else -> Column(modifier = Modifier.fillMaxSize()) {
                            // Stats Row - perhaps show total items
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatCard(
                                    title = strings.itemsFound,
                                    value = pagingItems.itemCount.toString(),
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
                                        CatalogItemCard(
                                            item = item,
                                            onAdd = { viewModel.addToInventory(item) }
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
fun CatalogItemCard(
    item: CatalogItemSummaryDto,
    onAdd: () -> Unit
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
        colors = CardDefaults.cardColors(containerColor = rarityColor.copy(alpha = 0.1f))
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
                contentDescription = item.name,
                modifier = Modifier
                    .size(100.dp)
                    .padding(8.dp),
                contentScale = ContentScale.Fit
            )

            HtmlText(
                text = item.name,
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

            Button(
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(strings.addToInventoryLabel)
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
        Button(onClick = onRetry) { Text("Retry") }
    }
}

private fun LazyGridScope.lazyPagingAppend(lazyPagingItems: LazyPagingItems<*>) {
    when (val appendState = lazyPagingItems.loadState.append) {
        is LoadState.Loading -> item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is LoadState.Error -> {
            val message = appendState.error.localizedMessage ?: ""
            item { ErrorItem(message) { lazyPagingItems.retry() } }
        }
        else -> Unit
    }
}