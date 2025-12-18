package com.skintrades.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.skintrades.ui.components.Avatar
import com.skintrades.ui.i18n.LocalAppStrings
import com.skintrades.ui.profile.state.ProfileUiEvent
import com.skintrades.ui.profile.state.ProfileUiState
import android.net.Uri
import com.skintrades.util.CurrencyConverter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: ProfileViewModel, onBalanceUpdated: () -> Unit = {}) {
    val uiState by viewModel.uiState.collectAsState()
    val strings = LocalAppStrings.current
    val uiEvent = viewModel.uiEvent
    val context = LocalContext.current
    var pendingImageUri by remember { mutableStateOf<Uri?>(null) }
    val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { selectedUri ->
            val file = selectedUri.toTempFile(context)
            if (file != null) {
                viewModel.uploadProfileImage(file)
            }
        }
    }

    LaunchedEffect(Unit) {
        uiEvent.collect { event ->
            when (event) {
                ProfileUiEvent.BalanceUpdated -> onBalanceUpdated()
            }
        }
    }

    when (val state = uiState) {
        ProfileUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is ProfileUiState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = state.message, color = MaterialTheme.colorScheme.error)
            }
        }
        is ProfileUiState.Success -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar
                Avatar(
                    imageUrl = state.user.image,
                    name = state.user.username,
                    size = 120.dp
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                // User Info
                Text(text = state.user.fullName, style = MaterialTheme.typography.headlineMedium)
                Text(text = strings.profileHandlePrefix + state.user.username, style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.profileBalanceLabel.format(state.user.balance),
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Actions
                var showRechargeDialog by remember { mutableStateOf(false) }
                
                Button(onClick = { showRechargeDialog = true }) {
                    Text(strings.rechargeTitle)
                }
                
                Spacer(modifier = Modifier.height(12.dp))

                Button(onClick = { imagePickerLauncher.launch("image/*") }) {
                    Text(strings.uploadImageLabel)
                }

                if (showRechargeDialog) {
                    RechargeDialog(
                        onDismiss = { showRechargeDialog = false },
                        onRecharge = { amount, card, holder, expiry, cvv ->
                            viewModel.rechargeBalance(amount, card, holder, expiry, cvv)
                            showRechargeDialog = false
                        }
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))

                // Settings
                Text(text = strings.settingsTitle, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                
                // Theme Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.darkModeLabel)
                    val darkThemeValue = strings.themeDarkValue
                    val lightThemeValue = strings.themeLightValue
                    Switch(
                        checked = state.user.theme == darkThemeValue,
                        onCheckedChange = { isChecked ->
                            val newTheme = if (isChecked) darkThemeValue else lightThemeValue
                            viewModel.updateTheme(newTheme)
                        }
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Language Selector
                Text(text = strings.languageLabel, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val englishCode = strings.languageEnglishCode
                    val spanishCode = strings.languageSpanishCode
                    FilterChip(
                        selected = state.user.language == englishCode,
                        onClick = { viewModel.updateLanguage(englishCode) },
                        label = { Text(strings.englishLabel) }
                    )
                    FilterChip(
                        selected = state.user.language == spanishCode,
                        onClick = { viewModel.updateLanguage(spanishCode) },
                        label = { Text(strings.spanishLabel) }
                    )
                }
            }
        }
    }
}

@Composable
fun RechargeDialog(
    onDismiss: () -> Unit,
    onRecharge: (Double, String, String, String, String) -> Unit
) {
    val strings = LocalAppStrings.current
    var amount by rememberSaveable { mutableStateOf("") }
    var cardNumber by rememberSaveable { mutableStateOf("") }
    var cardHolder by rememberSaveable { mutableStateOf("") }
    var expiryDate by rememberSaveable { mutableStateOf("") }
    var cvv by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.rechargeTitle) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text(strings.amountLabel) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = cardNumber,
                    onValueChange = { cardNumber = it },
                    label = { Text(strings.cardNumberLabel) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = cardHolder,
                    onValueChange = { cardHolder = it },
                    label = { Text(strings.cardHolderLabel) },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { expiryDate = it },
                        label = { Text(strings.expiryLabel) },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cvv,
                        onValueChange = { cvv = it },
                        label = { Text(strings.cvvLabel) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amountVal = amount.toDoubleOrNull()
                    if (amountVal != null && amountVal > 0 && cardNumber.isNotBlank()) {
                        onRecharge(amountVal, cardNumber, cardHolder, expiryDate, cvv)
                    }
                }
            ) {
                Text(strings.rechargeButton)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelButton)
            }
        }
    )
}

private fun Uri.toTempFile(context: android.content.Context): java.io.File? {
    return runCatching {
        val inputStream = context.contentResolver.openInputStream(this) ?: return null
        val tempFile = java.io.File.createTempFile("profile_upload", null, context.cacheDir)
        tempFile.outputStream().use { output -> inputStream.copyTo(output) }
        tempFile
    }.getOrNull()
}
