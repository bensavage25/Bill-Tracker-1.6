package dev.ben.billtracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.ben.billtracker.ui.BillViewModel
import dev.ben.billtracker.ui.screens.AddEditBillScreen
import dev.ben.billtracker.ui.screens.HomeScreen
import dev.ben.billtracker.ui.screens.ManageBillsScreen
import dev.ben.billtracker.ui.screens.SettingsScreen

object Routes {
    const val HOME = "home"
    const val MANAGE = "manage"
    const val SETTINGS = "settings"
    const val ADD_EDIT = "addEdit"           // addEdit/{billId}; billId == 0 -> new
    fun addEdit(billId: Long) = "$ADD_EDIT/$billId"
}

@Composable
fun AppNavigation(vm: BillViewModel) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.HOME) {

        composable(Routes.HOME) { HomeScreen(vm, nav) }

        composable(Routes.MANAGE) { ManageBillsScreen(vm, nav) }

        composable(Routes.SETTINGS) { SettingsScreen(vm, nav) }

        composable(
            route = "${Routes.ADD_EDIT}/{billId}",
            arguments = listOf(navArgument("billId") { type = NavType.LongType })
        ) { entry ->
            val billId = entry.arguments?.getLong("billId") ?: 0L
            AddEditBillScreen(vm, nav, billId)
        }
    }
}
