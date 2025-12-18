package com.skintrades.ui.sell

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.skintrades.data.remote.dto.PriceHistoryDto
import com.skintrades.ui.i18n.LocalAppStrings
import com.skintrades.util.CurrencyConverter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellScreen(
    viewModel: SellViewModel,
    itemId: String,
    onNavigateBack: () -> Unit,
    onSellSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val strings = LocalAppStrings.current

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(itemId) {
        viewModel.loadItem(itemId)
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.resetSuccess()
            onSellSuccess()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is SellViewModel.UiEvent.ShowToast -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(strings.sellItemTitle.replace("%s", "")) }, // Simplified title
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            if (uiState.isLoading && uiState.item == null) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.error != null) {
                Text(
                    text = uiState.error!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                uiState.item?.let { item ->
                    SellContent(
                        item = item,
                        suggestedPrice = uiState.suggestedPrice,
                        priceHistory = uiState.priceHistory,
                        isLoading = uiState.isLoading,
                        strings = strings,
                        onSell = { price, wear, stat, souv ->
                            viewModel.sellItem(price, wear, stat, souv)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SellContent(
    item: com.skintrades.data.remote.dto.InventoryItemDto,
    suggestedPrice: Double?,
    priceHistory: List<PriceHistoryDto>,
    isLoading: Boolean,
    strings: com.skintrades.ui.i18n.AppStrings,
    onSell: (Double, Double?, Boolean?, Boolean?) -> Unit
) {
    var price by remember { mutableStateOf("") }
    var wearValue by remember { mutableStateOf(item.wearValue?.toFloat() ?: 0f) }
    var stattrak by remember { mutableStateOf(item.stattrak ?: false) }
    var souvenir by remember { mutableStateOf(item.souvenir ?: false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Item Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(item.image)
                    .crossfade(true)
                    .build(),
                contentDescription = item.itemName,
                modifier = Modifier.size(80.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = item.itemName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                item.rarityName?.let {
                    Text(text = it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        Divider()

        // Price History Graph
        if (priceHistory.isNotEmpty()) {
            Text(strings.recentSales, style = MaterialTheme.typography.titleSmall)
            PriceHistoryGraph(
                history = priceHistory,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium)
                    .padding(8.dp)
            )
        }

        // Suggested Price
        suggestedPrice?.let {
            Text(
                text = String.format(strings.suggestedPrice, CurrencyConverter.formatPriceInClp(it)),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }

        Divider()

        // Inputs
        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            label = { Text(strings.priceLabel) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            prefix = { Text("$") }
        )

        // Wear Value Slider
        if (item.minFloat != null && item.maxFloat != null) {
            val wearCategory = calculateWearCategory(wearValue.toDouble(), strings)
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format(strings.wearValueLabel, item.minFloat, item.maxFloat),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = wearCategory,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Slider(
                    value = wearValue,
                    onValueChange = { wearValue = it },
                    valueRange = item.minFloat.toFloat()..item.maxFloat.toFloat(),
                    steps = 0
                )
                Text(
                    text = "%.5f".format(wearValue),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }

        // Checkboxes
        if (item.canHaveStattrak == true) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = stattrak,
                    onCheckedChange = { 
                        stattrak = it
                        if (it) souvenir = false 
                    }
                )
                Text(strings.statTrak)
            }
        }

        if (item.canHaveSouvenir == true) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = souvenir,
                    onCheckedChange = { 
                        souvenir = it
                        if (it) stattrak = false 
                    }
                )
                Text(strings.souvenir)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sell Button
        Button(
            onClick = {
                val priceVal = price.toDoubleOrNull()
                if (priceVal != null && priceVal > 0) {
                    // Convertir de CLP a USD antes de enviar al backend
                    val priceInUsd = CurrencyConverter.clpToUsd(priceVal)
                    onSell(priceInUsd, wearValue.toDouble(), stattrak, souvenir)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading && price.isNotEmpty()
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
            } else {
                Text(strings.sellButton)
            }
        }
    }
}

fun calculateWearCategory(value: Double, strings: com.skintrades.ui.i18n.AppStrings): String {
    return when {
        value < 0.07 -> strings.wearFactoryNew
        value <= 0.15 -> strings.wearMinimalWear
        value <= 0.38 -> strings.wearFieldTested
        value <= 0.45 -> strings.wearWellWorn
        else -> strings.wearBattleScarred
    }
}

@Composable
fun PriceHistoryGraph(
    history: List<PriceHistoryDto>,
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
            // Draw single point in the middle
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
            color = Color.Blue, // Use theme color ideally
            style = Stroke(width = 4.dp.toPx())
        )
        
        // Draw dots
        points.forEach {
            drawCircle(
                color = Color.Red,
                radius = 4.dp.toPx(),
                center = it
            )
        }
    }
}
