package com.skintrades.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.skintrades.data.local.TokenManager
import com.skintrades.data.remote.ApiClient
import com.skintrades.data.repository.InventoryRepository
import com.skintrades.data.repository.CatalogRepository
import com.skintrades.data.repository.MarketplaceRepository
import com.skintrades.ui.auth.AuthViewModel
import com.skintrades.ui.auth.LoginScreen
import com.skintrades.ui.auth.RegisterScreen
import com.skintrades.ui.components.Avatar
import com.skintrades.ui.home.HomeScreen
import com.skintrades.ui.home.HomeViewModel
import com.skintrades.ui.i18n.LocalAppStrings
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Logout
import com.skintrades.ui.market.MarketScreen
import com.skintrades.ui.market.MarketViewModel
import com.skintrades.ui.market.PurchaseConfirmationScreen
import com.skintrades.ui.profile.ProfileScreen
import com.skintrades.ui.profile.ProfileViewModel
import com.skintrades.ui.sell.SellScreen
import com.skintrades.ui.sell.SellViewModel
import com.skintrades.ui.catalog.CatalogScreen
import com.skintrades.ui.catalog.CatalogViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.withContext
import com.skintrades.util.CurrencyConverter

@Composable
fun MainScreen(tokenManager: TokenManager) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val strings = LocalAppStrings.current
    
    var userImage by remember { mutableStateOf<String?>(null) }
    var userBalance by remember { mutableStateOf<Double?>(null) }
    val coroutineScope = rememberCoroutineScope()

    suspend fun loadUserData() {
        val token = tokenManager.getToken() ?: return
        try {
            val userData = withContext(Dispatchers.IO) {
                val userService = ApiClient.createUserService(token)
                val response = userService.getCurrentUser().execute()
                if (response.isSuccessful) response.body() else null
            }
            if (userData != null) {
                userImage = userData.image
                userBalance = userData.balance
            }
        } catch (_: Exception) {
            // Ignore silently for now
        }
    }

    LaunchedEffect(Unit) {
        loadUserData()
    }

    LaunchedEffect(currentRoute) {
        if (currentRoute != null && currentRoute != "login") {
            loadUserData()
        }
    }

    val refreshUserData = remember {
        { coroutineScope.launch { loadUserData() } }
    }

    // Check if user is logged in (simple check)
    val startDestination = if (tokenManager.getToken() != null) "home" else "login"

    Scaffold(
        topBar = {
            if (currentRoute != "login" && currentRoute != "register") {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val userName = tokenManager.getUserName() ?: strings.userFallback
                    Avatar(
                        imageUrl = userImage,
                        name = userName,
                        size = 42.dp,
                        modifier = Modifier.clickable { navController.navigate("profile") }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = userName, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                        userBalance?.let {
                            Text(
                                text = CurrencyConverter.formatPriceInClp(it),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = {
                        tokenManager.clear()
                        userImage = null
                        userBalance = null
                        navController.navigate("login") {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Outlined.Logout,
                            contentDescription = strings.logoutLabel,
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        bottomBar = {
             if (currentRoute != "login" && currentRoute != "register" && currentRoute?.startsWith("sell/") != true && currentRoute != "purchaseConfirmation") {
                 NavigationBar(modifier = Modifier.height(80.dp)) {
                     NavigationBarItem(
                         icon = { Icon(Icons.Filled.Home, contentDescription = strings.navHome, modifier = Modifier.size(30.dp)) },
                         label = { Text(strings.navHome) },
                         selected = currentRoute == "home",
                         onClick = { navController.navigate("home") }
                     )
                     NavigationBarItem(
                         icon = { Icon(Icons.Filled.Add, contentDescription = strings.navCatalog, modifier = Modifier.size(30.dp)) },
                         label = { Text(strings.navCatalog) },
                         selected = currentRoute == "catalog",
                         onClick = { navController.navigate("catalog") }
                     )
                     NavigationBarItem(
                         icon = { Icon(Icons.Filled.ShoppingCart, contentDescription = strings.navMarket, modifier = Modifier.size(30.dp)) },
                         label = { Text(strings.navMarket) },
                         selected = currentRoute == "market",
                         onClick = { navController.navigate("market") }
                     )
                 }
             }
         }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("login") {
                val authViewModel = viewModel<AuthViewModel>(factory = AuthViewModelFactory(tokenManager))
                LoginScreen(
                    onLoginSuccess = {
                        coroutineScope.launch { loadUserData() }
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate("register")
                    },
                    viewModel = authViewModel
                )
            }
            composable("register") {
                val authViewModel = viewModel<AuthViewModel>(factory = AuthViewModelFactory(tokenManager))
                RegisterScreen(
                    onRegisterSuccess = {
                        coroutineScope.launch { loadUserData() }
                        navController.navigate("home") {
                            popUpTo("register") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    },
                    viewModel = authViewModel
                )
            }
            composable("home") {
                val homeViewModel = viewModel<HomeViewModel>(factory = HomeViewModelFactory(tokenManager))
                HomeScreen(
                    viewModel = homeViewModel,
                    onNavigateToSell = { itemId ->
                        navController.navigate("sell/$itemId")
                    }
                )
            }
            composable("market") {
                val marketViewModel = viewModel<MarketViewModel>(
                    factory = MarketViewModelFactory(tokenManager)
                )
                MarketScreen(
                    viewModel = marketViewModel,
                    onNavigateToPurchaseConfirmation = {
                        navController.navigate("purchaseConfirmation")
                    }
                )
            }
            composable("purchaseConfirmation") {
                // Usar el ViewModel del backstack de "market"
                val marketBackStackEntry = remember(navController) {
                    navController.getBackStackEntry("market")
                }
                val marketViewModel = viewModel<MarketViewModel>(
                    viewModelStoreOwner = marketBackStackEntry,
                    factory = MarketViewModelFactory(tokenManager)
                )
                val selectedListing by marketViewModel.selectedListing.collectAsState()

                selectedListing?.let { listing ->
                    PurchaseConfirmationScreen(
                        listing = listing,
                        userBalance = userBalance ?: 0.0,
                        onConfirmPurchase = {
                            marketViewModel.buyListing(listing)
                            marketViewModel.clearSelectedListing()
                            navController.popBackStack("market", inclusive = false)
                            refreshUserData()
                        },
                        onNavigateBack = {
                            marketViewModel.clearSelectedListing()
                            navController.popBackStack()
                        }
                    )
                } ?: run {
                    // Si no hay listing seleccionado, volver al market
                    LaunchedEffect(Unit) {
                        navController.popBackStack()
                    }
                }
            }
            composable("profile") {
                val profileViewModel = viewModel<ProfileViewModel>(factory = ProfileViewModelFactory(tokenManager))
                ProfileScreen(viewModel = profileViewModel)
                LaunchedEffect(Unit) { refreshUserData() }
            }
            composable(
                route = "sell/{itemId}",
                arguments = listOf(navArgument("itemId") { type = NavType.StringType })
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getString("itemId") ?: return@composable
                val sellViewModel: SellViewModel = viewModel(factory = SellViewModelFactory(tokenManager))
                SellScreen(
                    viewModel = sellViewModel,
                    itemId = itemId,
                    onNavigateBack = { navController.popBackStack() },
                    onSellSuccess = { 
                        navController.popBackStack()
                        refreshUserData()
                    }
                )
            }
            composable("catalog") {
                val catalogViewModel = viewModel<CatalogViewModel>(factory = CatalogViewModelFactory(tokenManager))
                CatalogScreen(viewModel = catalogViewModel)
            }
        }
    }
}

// Simple Factories (In a real app, use Hilt or Koin)
class AuthViewModelFactory(private val tokenManager: TokenManager) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return AuthViewModel(tokenManager) as T
    }
}

class HomeViewModelFactory(private val tokenManager: TokenManager) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return HomeViewModel(tokenManager, InventoryRepository(tokenManager)) as T
    }
}

class MarketViewModelFactory(private val tokenManager: TokenManager) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return MarketViewModel(tokenManager, MarketplaceRepository(tokenManager)) as T
    }
}

class ProfileViewModelFactory(private val tokenManager: TokenManager) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return ProfileViewModel(tokenManager) as T
    }
}

class SellViewModelFactory(private val tokenManager: TokenManager) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return SellViewModel(tokenManager) as T
    }
}

class CatalogViewModelFactory(private val tokenManager: TokenManager) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return CatalogViewModel(tokenManager, CatalogRepository()) as T
    }
}
