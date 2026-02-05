package com.freeme.cardbox.ui.navigation

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.freeme.cardbox.data.AppDatabase
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.data.repository.BankRepository
import com.freeme.cardbox.data.repository.CardRepository
import com.freeme.cardbox.ui.screens.AddCardScreen
import com.freeme.cardbox.ui.screens.CardDetailScreen
import com.freeme.cardbox.ui.screens.CardListScreen
import com.freeme.cardbox.ui.screens.LockScreen
import com.freeme.cardbox.ui.screens.ScanCardScreen
import com.freeme.cardbox.ui.screens.SettingsScreen
import com.freeme.cardbox.ui.viewmodel.AddCardViewModel
import com.freeme.cardbox.ui.viewmodel.AddCardViewModelFactory
import com.freeme.cardbox.ui.viewmodel.CardDetailViewModel
import com.freeme.cardbox.ui.viewmodel.CardDetailViewModelFactory
import com.freeme.cardbox.ui.viewmodel.CardListViewModel
import com.freeme.cardbox.ui.viewmodel.CardListViewModelFactory
import com.freeme.cardbox.util.AppConfig
import com.freeme.cardbox.util.SecurityManager

object Routes {
    const val Lock = "lock?autoShowBiometric={autoShowBiometric}"
    const val Home = "home"
    const val Detail = "detail/{cardId}"
    const val AddEdit = "add_edit?cardId={cardId}&cardType={cardType}"
    const val Scan = "scan"
    const val Settings = "settings"

    fun detail(cardId: Long) = "detail/$cardId"
    fun addCard(cardType: CardType) = "add_edit?cardType=${cardType.name}"
    fun editCard(cardId: Long) = "add_edit?cardId=$cardId"
    fun lock(autoShowBiometric: Boolean = true) = "lock?autoShowBiometric=$autoShowBiometric"
}

@Composable
fun CardBoxApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    
    // Security check - observe StateFlow
    val securityManager = remember { SecurityManager.getInstance(context) }
    val isSessionAuthenticated by AppConfig.isSessionAuthenticated.collectAsState()
    
    // Determine if lock is needed
    val needsLock = securityManager.hasPassword() && !isSessionAuthenticated
    
    // Initialize Repositories
    val database = remember { AppDatabase.getDatabase(context) }
    val cardRepository = remember { CardRepository(database.cardDao()) }
    val bankRepository = remember { BankRepository(database.bankDao()) }
    
    // Determine start destination based on lock status
    val startDestination = if (needsLock) Routes.lock(true) else Routes.Home
    
    // React to authentication state changes - navigate to lock when session expires
    LaunchedEffect(isSessionAuthenticated) {
        if (!isSessionAuthenticated && securityManager.hasPassword()) {
            // Session expired, navigate to lock screen
            if (!AppConfig.isShowingLockScreen) {
                AppConfig.isShowingLockScreen = true
                navController.navigate(Routes.lock(true)) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        
        // Lock Screen
        composable(
            route = Routes.Lock,
            arguments = listOf(
                navArgument("autoShowBiometric") { 
                    type = NavType.BoolType 
                    defaultValue = true
                }
            )
        ) { backStackEntry ->
            val autoShowBiometric = backStackEntry.arguments?.getBoolean("autoShowBiometric") ?: true
            LockScreen(
                autoShowBiometric = autoShowBiometric,
                onUnlocked = {
                    AppConfig.setAuthenticated(true)
                    AppConfig.isShowingLockScreen = false
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Lock) { inclusive = true }
                    }
                }
            )
        }
        
        // Home Screen
        composable(Routes.Home) {
            val viewModel: CardListViewModel = viewModel(
                factory = CardListViewModelFactory(context)
            )
            
            CardListScreen(
                viewModel = viewModel,
                onCardClick = { cardId ->
                    navController.navigate(Routes.detail(cardId))
                },
                onAddCardClick = { cardType ->
                    navController.navigate(Routes.addCard(cardType))
                },
                onSettingsClick = {
                    navController.navigate(Routes.Settings)
                },
                onLockClick = {
                    AppConfig.setAuthenticated(false)
                    navController.navigate(Routes.lock(false)) {
                        popUpTo(0) { inclusive = true }
                    }
                    (context as? Activity)?.moveTaskToBack(true)
                }
            )
        }

        // Detail Screen
        composable(
            route = Routes.Detail,
            arguments = listOf(navArgument("cardId") { type = NavType.LongType })
        ) { backStackEntry ->
            val cardId = backStackEntry.arguments?.getLong("cardId") ?: return@composable
            
            // CardDetailViewModelFactory takes (cardRepository, bankRepository, cardId)
            val viewModel: CardDetailViewModel = viewModel(
                factory = CardDetailViewModelFactory(cardRepository, bankRepository, cardId)
            )
            
            CardDetailScreen(
                viewModel = viewModel,
                onBackClick = { navController.navigateUp() },
                onEditClick = { id ->
                    navController.navigate(Routes.editCard(id))
                },
                onScanClick = {
                    // Preview click usually just zooms or does nothing in detail, 
                    // or maybe re-scans? For now let's just log or ignore.
                    // The old XML didn't support scan from detail directly, only Add/Edit.
                }
            )
        }

        // Add/Edit Screen
        composable(
            route = Routes.AddEdit,
            arguments = listOf(
                navArgument("cardId") { 
                    type = NavType.LongType 
                    defaultValue = 0L
                },
                navArgument("cardType") { 
                    type = NavType.StringType 
                    nullable = true
                    defaultValue = null 
                }
            )
        ) { backStackEntry ->
            val cardId = backStackEntry.arguments?.getLong("cardId") ?: 0L
            val cardTypeStr = backStackEntry.arguments?.getString("cardType")
            val cardType = if (cardTypeStr != null) {
                try { CardType.valueOf(cardTypeStr) } catch (e: Exception) { CardType.CREDIT }
            } else {
                CardType.CREDIT // Default fallback
            }

            // AddCardViewModelFactory takes (cardRepo, bankRepo, cardId, cardType)
            val viewModel: AddCardViewModel = viewModel(
                factory = AddCardViewModelFactory(cardRepository, bankRepository, cardId, cardType)
            )
            
            // Handle returned scanned image
            val saveStateHandle = backStackEntry.savedStateHandle
            val scannedImageUri = saveStateHandle.get<String>("scanned_image_uri")
            if (scannedImageUri != null) {
                viewModel.setScannedImage(scannedImageUri)
                saveStateHandle.remove<String>("scanned_image_uri")
            }

            AddCardScreen(
                viewModel = viewModel,
                // initialCardType Removed as it is passed to VM
                onBackClick = { navController.navigateUp() },
                onSaveSuccess = { navController.navigateUp() },
                onDeleteSuccess = { 
                    // Pop back to list (Home), clearing stack if needed or just navigateUp
                    navController.navigateUp() 
                },
                onScanClick = {
                    navController.navigate(Routes.Scan)
                }
            )
        }

        // Scan Screen
        composable(Routes.Scan) {
            ScanCardScreen(
                onBackClick = { navController.navigateUp() },
                onManualInputClick = { navController.navigateUp() },
                onCardScanned = { uri ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("scanned_image_uri", uri)
                    navController.popBackStack()
                }
            )
        }

        // Settings Screen
        composable(Routes.Settings) {
            SettingsScreen(
                onBackClick = { navController.navigateUp() }
            )
        }
    }
}
