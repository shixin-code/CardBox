package com.freeme.cardbox.ui.navigation

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.ui.screens.AddCardScreen
import com.freeme.cardbox.ui.screens.CardDetailScreen
import com.freeme.cardbox.ui.screens.CardListScreen
import com.freeme.cardbox.ui.screens.LockScreen
import com.freeme.cardbox.ui.screens.SettingsScreen
import com.freeme.cardbox.ui.viewmodel.AddCardViewModel
import com.freeme.cardbox.ui.viewmodel.CardDetailViewModel
import com.freeme.cardbox.ui.viewmodel.CardListViewModel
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

    // Determine start destination based on lock status
    val startDestination = if (needsLock) Routes.lock(true) else Routes.Home

    // React to authentication state changes - navigate to lock when session expires
    LaunchedEffect(isSessionAuthenticated) {
        if (!isSessionAuthenticated && securityManager.hasPassword()) {
            // Session expired, navigate to lock screen
            if (!AppConfig.isShowingLockScreen) {
                AppConfig.isShowingLockScreen = true
                navController.navigate(Routes.lock(true)) { popUpTo(0) { inclusive = true } }
            }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {

        // Lock Screen
        composable(
                route = Routes.Lock,
                arguments =
                        listOf(
                                navArgument("autoShowBiometric") {
                                    type = NavType.BoolType
                                    defaultValue = true
                                }
                        )
        ) { backStackEntry ->
            val autoShowBiometric =
                    backStackEntry.arguments?.getBoolean("autoShowBiometric") ?: true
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
            val viewModel: CardListViewModel = hiltViewModel()

            CardListScreen(
                    viewModel = viewModel,
                    onCardClick = { cardId -> navController.navigate(Routes.detail(cardId)) },
                    onAddCardClick = { cardType ->
                        navController.navigate(Routes.addCard(cardType))
                    },
                    onEditCardClick = { cardId -> navController.navigate(Routes.editCard(cardId)) },
                    onSettingsClick = { navController.navigate(Routes.Settings) },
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
        ) {
            val viewModel: CardDetailViewModel = hiltViewModel()

            CardDetailScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.navigateUp() },
                    onEditClick = { id -> navController.navigate(Routes.editCard(id)) },
                    onScanClick = {}
            )
        }

        // Add/Edit Screen
        composable(
                route = Routes.AddEdit,
                arguments =
                        listOf(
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
        ) {
            val viewModel: AddCardViewModel = hiltViewModel()

            AddCardScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.navigateUp() },
                    onSaveSuccess = { navController.navigateUp() },
                    onDeleteSuccess = { navController.navigateUp() },
                    onScanClick = {}
            )
        }

        // Settings Screen
        composable(Routes.Settings) { SettingsScreen(onBackClick = { navController.navigateUp() }) }
    }
}
