package com.tsrp.bank.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideIntoContainer
import androidx.compose.animation.slideOutOfContainer
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tsrp.bank.ui.screens.accounts.AccountsScreen
import com.tsrp.bank.ui.screens.cards.CardsScreen
import com.tsrp.bank.ui.screens.home.HomeScreen
import com.tsrp.bank.ui.screens.login.ForgotPasswordScreen
import com.tsrp.bank.ui.screens.login.LoginScreen
import com.tsrp.bank.ui.screens.notifications.NotificationsScreen
import com.tsrp.bank.ui.screens.profile.ProfileScreen
import com.tsrp.bank.ui.screens.splash.SplashScreen
import com.tsrp.bank.ui.screens.transfer.BeneficiariesScreen
import com.tsrp.bank.ui.screens.transfer.QrPayScreen
import com.tsrp.bank.ui.screens.transfer.TransferScreen
import com.tsrp.bank.ui.screens.transfer.StatementScreen
import com.tsrp.bank.viewmodel.AppSettingsViewModel

@Composable
fun AppNavGraph(settingsVm: AppSettingsViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = currentRoute in setOf(
        Routes.HOME, Routes.ACCOUNTS, Routes.CARDS, Routes.NOTIFICATIONS, Routes.PROFILE
    )

    Scaffold(
        bottomBar = { if (showBottomBar) BottomBar(navController, currentRoute) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = androidx.compose.ui.Modifier.padding(padding),
            enterTransition = { fadeIn(tween(220)) },
            exitTransition = { fadeOut(tween(180)) },
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    settingsVm = settingsVm,
                    onFinished = {
                        val target = if (settingsVm.shouldSkipLogin()) Routes.HOME else Routes.LOGIN
                        navController.navigate(target) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.LOGIN) {
                LoginScreen(
                    settingsVm = settingsVm,
                    onLoggedIn = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onForgot = { navController.navigate(Routes.FORGOT) }
                )
            }
            composable(Routes.FORGOT) {
                ForgotPasswordScreen(onBack = { navController.popBackStack() })
            }

            // bottom-bar destinations
            composable(Routes.HOME) {
                HomeScreen(
                    onTransfer = { navController.navigate(Routes.TRANSFER) },
                    onStatement = { acc -> navController.navigate(Routes.statement(acc)) },
                    onQrPay = { navController.navigate(Routes.QR_PAY) },
                    onBeneficiaries = { navController.navigate(Routes.BENEFICIARIES) },
                    onNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                )
            }
            composable(Routes.ACCOUNTS) {
                AccountsScreen(
                    onStatement = { acc -> navController.navigate(Routes.statement(acc)) },
                    onBeneficiaries = { navController.navigate(Routes.BENEFICIARIES) }
                )
            }
            composable(Routes.CARDS) { CardsScreen() }
            composable(Routes.NOTIFICATIONS) { NotificationsScreen() }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    settingsVm = settingsVm,
                    onLoggedOut = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.TRANSFER) {
                TransferScreen(
                    onBack = { navController.popBackStack() },
                    onBeneficiaries = { navController.navigate(Routes.BENEFICIARIES) },
                )
            }
            composable(Routes.BENEFICIARIES) {
                BeneficiariesScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.QR_PAY) { QrPayScreen(onBack = { navController.popBackStack() }) }

            composable(
                Routes.STATEMENT,
                arguments = listOf(navArgument("accountNumber") { type = NavType.StringType })
            ) { entry ->
                val acc = entry.arguments?.getString("accountNumber").orEmpty()
                StatementScreen(accountNumber = acc, onBack = { navController.popBackStack() })
            }
        }
    }
}

@Composable
private fun BottomBar(navController: NavHostController, currentRoute: String?) {
    val items = listOf(
        Triple(Routes.HOME, Icons.Outlined.Home, "Home"),
        Triple(Routes.ACCOUNTS, Icons.Outlined.AccountBalance, "Accounts"),
        Triple(Routes.CARDS, Icons.Outlined.CreditCard, "Cards"),
        Triple(Routes.NOTIFICATIONS, Icons.Outlined.Notifications, "Alerts"),
        Triple(Routes.PROFILE, Icons.Outlined.Person, "Profile"),
    )
    NavigationBar {
        items.forEach { (route, icon, label) ->
            val selected = currentRoute == route ||
                (currentRoute?.startsWith("statement/") == true && route == Routes.ACCOUNTS)
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) }
            )
        }
    }
}