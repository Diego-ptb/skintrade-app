package com.skintrades.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf

interface AppStrings {
    val loginTitle: String
    val usernameLabel: String
    val passwordLabel: String
    val loginButton: String
    val registerTitle: String
    val registerButton: String
    val emailLabel: String
    val fullNameLabel: String
    val noAccountText: String
    val registerLinkText: String
    val alreadyHaveAccountText: String
    val loginLinkText: String
    val errorRegisterFailed: String
    val totalItems: String
    val activeListings: String
    val myInventory: String
    val navHome: String
    val navInventory: String
    val navMarket: String
    val navProfile: String
    val navCatalog: String
    val logoutLabel: String
    val errorTokenNotFound: String
    val errorLoginFailed: String
    val errorFetchUser: String
    val errorFetchInventory: String
    val errorFetchListings: String
    val errorFetchProfile: String
    val unknownError: String
    val userFallback: String
    val screenPlaceholder: String
    val avatarContentDescription: String
    val totalInventory: String
    val itemsFound: String
    val filterCategoryLabel: String
    val filterCategoryHeader: String
    val sellItemTitle: String
    val suggestedPrice: String
    val recentSales: String
    val priceLabel: String
    val wearValueLabel: String
    val statTrak: String
    val souvenir: String
    val sellButton: String
    val cancelButton: String
    val rechargeTitle: String
    val amountLabel: String
    val cardNumberLabel: String
    val cardHolderLabel: String
    val expiryLabel: String
    val cvvLabel: String
    val rechargeButton: String
    val settingsTitle: String
    val darkModeLabel: String
    val languageLabel: String
    val englishLabel: String
    val spanishLabel: String
    val filterAll: String
    val filterActive: String
    val filterLocked: String
    val tabAll: String
    val tabMyListings: String
    val wearFactoryNew: String
    val wearMinimalWear: String
    val wearFieldTested: String
    val wearWellWorn: String
    val wearBattleScarred: String
    val itemAddedToInventory: String
    val failedToAddItem: String
    val itemListedSuccessfully: String
    val failedToListItem: String
    val itemPurchasedSuccessfully: String
    val failedToPurchaseItem: String
    val listingCancelledSuccessfully: String
    val failedToCancelListing: String
    val profileHandlePrefix: String
    val profileBalanceLabel: String
    val themeDarkValue: String
    val themeLightValue: String
    val languageEnglishCode: String
    val languageSpanishCode: String
    val addToInventoryLabel: String
    val uploadImageLabel: String
    val saleCompleted: String
    val boredSuggestion: String
    val keepItUp: String
    val goodJob: String
    val buyButton: String
    val buyNowButton: String
    val mostViewedLabel: String
    val priceHistoryLabel: String
    val suggestedPriceLabel: String
    val listingPriceLabel: String
    val retryButton: String
    val closeButton: String
    val filtersButton: String
    val purchaseConfirmationTitle: String
    val itemDetailsTitle: String
    val sellerLabel: String
    val priceBreakdownTitle: String
    val basePrice: String
    val ivaLabel: String
    val appCommissionLabel: String
    val totalToPay: String
    val sellerReceives: String
    val confirmPurchaseButton: String
    val wearLabel: String
    val rarityLabel: String
    val insufficientFunds: String
    val insufficientFundsMessage: String
    val fieldRequired: String
    val invalidEmail: String
    val passwordTooShort: String
    val usernameTooShort: String
    val fullNameRequired: String
    val priceRangeLabel: String
    val minPriceLabel: String
    val maxPriceLabel: String
    val anyPrice: String
    val applyFilters: String
}

object EnStrings : AppStrings {
    override val loginTitle = "SkinTrade Login"
    override val usernameLabel = "Username"
    override val passwordLabel = "Password"
    override val loginButton = "Login"
    override val registerTitle = "Create Account"
    override val registerButton = "Register"
    override val emailLabel = "Email"
    override val fullNameLabel = "Full Name"
    override val noAccountText = "Don't have an account?"
    override val registerLinkText = "Register"
    override val alreadyHaveAccountText = "Already have an account?"
    override val loginLinkText = "Login"
    override val errorRegisterFailed = "Registration failed"
    override val totalItems = "Total Items"
    override val activeListings = "Active Listings"
    override val myInventory = "My Inventory"
    override val navHome = "Home"
    override val navInventory = "Inventory"
    override val navMarket = "Market"
    override val navProfile = "Profile"
    override val navCatalog = "Catalog"
    override val logoutLabel = "Log out"
    override val errorTokenNotFound = "Token not found in response"
    override val errorLoginFailed = "Login failed"
    override val errorFetchUser = "Failed to fetch user profile"
    override val errorFetchInventory = "Failed to fetch inventory"
    override val errorFetchListings = "Failed to fetch listings"
    override val errorFetchProfile = "Failed to fetch profile"
    override val unknownError = "Unknown error"
    override val userFallback = "User"
    override val screenPlaceholder = "Screen (Placeholder)"
    override val avatarContentDescription = "User Avatar"

    override val totalInventory = "Total Inventory"
    override val itemsFound = "Items Found"
    override val filterCategoryLabel = "Select Category"
    override val filterCategoryHeader = "Category Filters"
    override val sellItemTitle = "Sell Item: %s"
    override val suggestedPrice = "Suggested Price: %s"
    override val recentSales = "Recent Sales:"
    override val priceLabel = "Price (CLP)"
    override val wearValueLabel = "Wear Value (%s-%s)"
    override val statTrak = "StatTrak™"
    override val souvenir = "Souvenir"
    override val sellButton = "Sell"
    override val cancelButton = "Cancel"
    override val rechargeTitle = "Recharge Balance"
    override val amountLabel = "Amount ($)"
    override val cardNumberLabel = "Card Number"
    override val cardHolderLabel = "Card Holder"
    override val expiryLabel = "Expiry (MM/YY)"
    override val cvvLabel = "CVV"
    override val rechargeButton = "Recharge"
    override val settingsTitle = "Settings"
    override val darkModeLabel = "Dark Mode"
    override val languageLabel = "Language"
    override val englishLabel = "English"
    override val spanishLabel = "Español"
    override val filterAll = "All"
    override val filterActive = "Active"
    override val filterLocked = "Locked"
    override val tabAll = "All"
    override val tabMyListings = "My Listings"
    override val wearFactoryNew = "Factory New"
    override val wearMinimalWear = "Minimal Wear"
    override val wearFieldTested = "Field-Tested"
    override val wearWellWorn = "Well-Worn"
    override val wearBattleScarred = "Battle-Scarred"
    override val itemAddedToInventory = "Item successfully added to inventory."
    override val failedToAddItem = "Failed to add item to inventory."
    override val itemListedSuccessfully = "Item successfully listed."
    override val failedToListItem = "Failed to list item."
    override val itemPurchasedSuccessfully = "Item successfully purchased."
    override val failedToPurchaseItem = "Failed to purchase item."
    override val listingCancelledSuccessfully = "Listing successfully cancelled."
    override val failedToCancelListing = "Failed to cancel listing."
    override val profileHandlePrefix = "@"
    override val profileBalanceLabel = "Balance: $%s"
    override val themeDarkValue = "dark"
    override val themeLightValue = "light"
    override val languageEnglishCode = "en"
    override val languageSpanishCode = "es"
    override val addToInventoryLabel = "Add to Inventory"
    override val uploadImageLabel = "Upload profile image"
    override val saleCompleted = "Sale completed!"
    override val boredSuggestion = "Bored? Try this: %s"
    override val keepItUp = "Keep it up!"
    override val goodJob = "Good job!"
    override val buyButton = "Buy"
    override val buyNowButton = "Buy Now"
    override val mostViewedLabel = "Most Viewed"
    override val priceHistoryLabel = "Price History"
    override val suggestedPriceLabel = "Suggested Price:"
    override val listingPriceLabel = "Listing Price:"
    override val retryButton = "Retry"
    override val closeButton = "Close"
    override val filtersButton = "Filters"
    override val purchaseConfirmationTitle = "Purchase Confirmation"
    override val itemDetailsTitle = "Item Details"
    override val sellerLabel = "Seller:"
    override val priceBreakdownTitle = "Price Breakdown"
    override val basePrice = "Total Price"
    override val ivaLabel = "IVA (19%)"
    override val appCommissionLabel = "App Commission (5%)"
    override val totalToPay = "You Pay"
    override val sellerReceives = "Seller Receives"
    override val confirmPurchaseButton = "Confirm Purchase"
    override val wearLabel = "Wear:"
    override val rarityLabel = "Rarity:"
    override val insufficientFunds = "Insufficient Funds"
    override val insufficientFundsMessage = "You don't have enough balance to purchase this item."
    override val fieldRequired = "This field is required"
    override val invalidEmail = "Invalid email format"
    override val passwordTooShort = "Password must be at least 6 characters"
    override val usernameTooShort = "Username must be at least 3 characters"
    override val fullNameRequired = "Full name is required"
    override val priceRangeLabel = "Price Range"
    override val minPriceLabel = "Min Price"
    override val maxPriceLabel = "Max Price"
    override val anyPrice = "Any Price"
    override val applyFilters = "Apply Filters"
}

object EsStrings : AppStrings {
    override val loginTitle = "Iniciar Sesión SkinTrade"
    override val usernameLabel = "Usuario"
    override val passwordLabel = "Contraseña"
    override val loginButton = "Ingresar"
    override val registerTitle = "Crear Cuenta"
    override val registerButton = "Registrarse"
    override val emailLabel = "Email"
    override val fullNameLabel = "Nombre Completo"
    override val noAccountText = "¿No tienes cuenta?"
    override val registerLinkText = "Registrarse"
    override val alreadyHaveAccountText = "¿Ya tienes cuenta?"
    override val loginLinkText = "Iniciar Sesión"
    override val errorRegisterFailed = "Registro fallido"
    override val totalItems = "Total de Ítems"
    override val activeListings = "Publicaciones Activas"
    override val myInventory = "Mi Inventario"
    override val navHome = "Inicio"
    override val navInventory = "Inventario"
    override val navMarket = "Mercado"
    override val navProfile = "Perfil"
    override val navCatalog = "Catálogo"
    override val logoutLabel = "Cerrar sesión"
    override val errorTokenNotFound = "Token no encontrado en la respuesta"
    override val errorLoginFailed = "Inicio de sesión fallido"
    override val errorFetchUser = "Error al obtener perfil de usuario"
    override val errorFetchInventory = "Error al obtener inventario"
    override val errorFetchListings = "Error al obtener publicaciones"
    override val errorFetchProfile = "Error al obtener perfil"
    override val unknownError = "Error desconocido"
    override val userFallback = "Usuario"
    override val screenPlaceholder = "Pantalla (Placeholder)"
    override val avatarContentDescription = "Avatar de Usuario"

    override val totalInventory = "Inventario Total"
    override val itemsFound = "Ítems Encontrados"
    override val filterCategoryLabel = "Selecciona categoría"
    override val filterCategoryHeader = "Filtros por categoría"
    override val sellItemTitle = "Vender Ítem: %s"
    override val suggestedPrice = "Precio Sugerido: %s"
    override val recentSales = "Ventas Recientes:"
    override val priceLabel = "Precio (CLP)"
    override val wearValueLabel = "Desgaste (%s-%s)"
    override val statTrak = "StatTrak™"
    override val souvenir = "Souvenir"
    override val sellButton = "Vender"
    override val cancelButton = "Cancelar"
    override val rechargeTitle = "Recargar Saldo"
    override val amountLabel = "Monto ($)"
    override val cardNumberLabel = "Número de Tarjeta"
    override val cardHolderLabel = "Titular"
    override val expiryLabel = "Vencimiento (MM/YY)"
    override val cvvLabel = "CVV"
    override val rechargeButton = "Recargar"
    override val settingsTitle = "Configuración"
    override val darkModeLabel = "Modo Oscuro"
    override val languageLabel = "Idioma"
    override val englishLabel = "English"
    override val spanishLabel = "Español"
    override val filterAll = "Todos"
    override val filterActive = "Activos"
    override val filterLocked = "Bloqueados"
    override val tabAll = "Todos"
    override val tabMyListings = "Mis Publicaciones"
    override val wearFactoryNew = "Recién fabricado"
    override val wearMinimalWear = "Casi nuevo"
    override val wearFieldTested = "Algo desgastado"
    override val wearWellWorn = "Bastante desgastado"
    override val wearBattleScarred = "Deplorable"
    override val itemAddedToInventory = "Ítem agregado exitosamente al inventario."
    override val failedToAddItem = "Error al agregar ítem al inventario."
    override val itemListedSuccessfully = "Ítem listado exitosamente."
    override val failedToListItem = "Error al listar ítem."
    override val itemPurchasedSuccessfully = "Ítem comprado exitosamente."
    override val failedToPurchaseItem = "Error al comprar ítem."
    override val listingCancelledSuccessfully = "Listado cancelado exitosamente."
    override val failedToCancelListing = "Error al cancelar listado."
    override val profileHandlePrefix = "@"
    override val profileBalanceLabel = "Saldo: $%s"
    override val themeDarkValue = "dark"
    override val themeLightValue = "light"
    override val languageEnglishCode = "en"
    override val languageSpanishCode = "es"
    override val addToInventoryLabel = "Agregar al inventario"
    override val uploadImageLabel = "Subir foto de perfil"
    override val saleCompleted = "¡Venta completada!"
    override val boredSuggestion = "¿Aburrido? Te sugiero: %s"
    override val keepItUp = "¡Sigue así!"
    override val goodJob = "¡Buen trabajo!"
    override val buyButton = "Comprar"
    override val buyNowButton = "Comprar Ahora"
    override val mostViewedLabel = "Más Vistos"
    override val priceHistoryLabel = "Historial de Precios"
    override val suggestedPriceLabel = "Precio Sugerido:"
    override val listingPriceLabel = "Precio de Venta:"
    override val retryButton = "Reintentar"
    override val closeButton = "Cerrar"
    override val filtersButton = "Filtros"
    override val purchaseConfirmationTitle = "Confirmación de Compra"
    override val itemDetailsTitle = "Detalles del Artículo"
    override val sellerLabel = "Vendedor:"
    override val priceBreakdownTitle = "Desglose de Precio"
    override val basePrice = "Precio Total"
    override val ivaLabel = "IVA (19%)"
    override val appCommissionLabel = "Comisión de la App (5%)"
    override val totalToPay = "Tú Pagas"
    override val sellerReceives = "Vendedor Recibe"
    override val confirmPurchaseButton = "Confirmar Compra"
    override val wearLabel = "Desgaste:"
    override val rarityLabel = "Rareza:"
    override val insufficientFunds = "Fondos Insuficientes"
    override val insufficientFundsMessage = "No tienes suficiente saldo para comprar este artículo."
    override val fieldRequired = "Este campo es obligatorio"
    override val invalidEmail = "Formato de email inválido"
    override val passwordTooShort = "La contraseña debe tener al menos 6 caracteres"
    override val usernameTooShort = "El nombre de usuario debe tener al menos 3 caracteres"
    override val fullNameRequired = "El nombre completo es obligatorio"
    override val priceRangeLabel = "Rango de Precio"
    override val minPriceLabel = "Precio Mínimo"
    override val maxPriceLabel = "Precio Máximo"
    override val anyPrice = "Cualquier Precio"
    override val applyFilters = "Aplicar Filtros"
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnStrings }