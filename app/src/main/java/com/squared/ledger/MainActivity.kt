package com.squared.ledger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.squared.ledger.ui.activity.ActivityScreen
import com.squared.ledger.ui.components.SquaredTab
import com.squared.ledger.ui.detail.ContactDetailScreen
import com.squared.ledger.ui.detail.TransactionDetailScreen
import com.squared.ledger.ui.home.HomeScreen
import com.squared.ledger.ui.quickadd.QuickAddScreen
import com.squared.ledger.ui.settings.SettingsScreen
import com.squared.ledger.ui.theme.SquaredTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SquaredTheme {
                SquaredNavHost()
            }
        }
    }
}

object Routes {
    const val HOME = "home"
    const val ACTIVITY = "activity"
    const val SETTINGS = "settings"
    const val QUICK_ADD = "quickadd?contactId={contactId}&txId={txId}"
    const val CONTACT_DETAIL = "contact/{contactId}"
    const val TRANSACTION_DETAIL = "transaction/{txId}"

    fun quickAdd(contactId: String? = null, txId: String? = null): String =
        "quickadd?contactId=${contactId.orEmpty()}&txId=${txId.orEmpty()}"

    fun contactDetail(contactId: String): String = "contact/$contactId"

    fun transactionDetail(txId: String): String = "transaction/$txId"

    fun forTab(tab: SquaredTab): String = when (tab) {
        SquaredTab.HOME -> HOME
        SquaredTab.ACTIVITY -> ACTIVITY
        SquaredTab.SETTINGS -> SETTINGS
    }
}

@androidx.compose.runtime.Composable
private fun SquaredNavHost() {
    val navController = rememberNavController()
    // (txId, contactName) posted by QuickAdd so home can show the undo snackbar.
    var pendingUndo by remember { mutableStateOf<Pair<String, String>?>(null) }

    // Bottom-nav tab switching: single-top, and save/restore each tab's state.
    val onSelectTab: (SquaredTab) -> Unit = { tab ->
        navController.navigateToTab(Routes.forTab(tab))
    }

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                pendingUndo = pendingUndo,
                onUndoConsumed = { pendingUndo = null },
                onAdd = { navController.navigate(Routes.quickAdd()) },
                onAddFor = { contactId -> navController.navigate(Routes.quickAdd(contactId)) },
                onOpenContact = { contactId ->
                    navController.navigate(Routes.contactDetail(contactId))
                },
                onSelectTab = onSelectTab,
            )
        }

        composable(Routes.ACTIVITY) {
            ActivityScreen(
                onOpenTransaction = { txId ->
                    navController.navigate(Routes.transactionDetail(txId))
                },
                onSelectTab = onSelectTab,
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(onSelectTab = onSelectTab)
        }

        composable(
            route = Routes.QUICK_ADD,
            arguments = listOf(
                navArgument("contactId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("txId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
            // Widget and quick-settings tile jump straight here.
            deepLinks = listOf(navDeepLink { uriPattern = "squared://quickadd" }),
        ) {
            QuickAddScreen(
                onSaved = { tx, contactName ->
                    // Return to wherever the user came from (home, or contact
                    // detail); the undo snackbar only lives on home.
                    if (navController.previousBackStackEntry?.destination?.route == Routes.HOME) {
                        pendingUndo = tx.id to contactName
                    }
                    navController.popBackStack()
                },
                onClose = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.CONTACT_DETAIL,
            arguments = listOf(navArgument("contactId") { type = NavType.StringType }),
        ) { entry ->
            val contactId = entry.arguments?.getString("contactId").orEmpty()
            ContactDetailScreen(
                onBack = { navController.popBackStack() },
                onAddFor = { navController.navigate(Routes.quickAdd(contactId)) },
                onOpenTransaction = { txId ->
                    navController.navigate(Routes.transactionDetail(txId))
                },
            )
        }

        composable(
            route = Routes.TRANSACTION_DETAIL,
            arguments = listOf(navArgument("txId") { type = NavType.StringType }),
        ) {
            TransactionDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { contactId, txId ->
                    navController.navigate(Routes.quickAdd(contactId, txId))
                },
            )
        }
    }
}

/** Standard bottom-nav navigation: one copy of each tab, state preserved. */
private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
