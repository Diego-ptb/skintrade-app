package com.skintrades.ui.i18n

import androidx.compose.runtime.*
import com.skintrades.data.local.TokenManager

@Composable
fun LanguageProvider(
    tokenManager: TokenManager,
    content: @Composable () -> Unit
) {
    val language by tokenManager.languageFlow.collectAsState()
    
    val strings = when (language) {
        "es" -> EsStrings
        "en" -> EnStrings
        else -> EsStrings  // Español por defecto
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        content()
    }
}


