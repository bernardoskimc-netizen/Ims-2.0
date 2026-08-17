package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.navigation.Screen
import com.example.ui.screens.AssetDetailScreen
import com.example.ui.screens.BillingCalculatorScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FieldTicketsScreen
import com.example.ui.screens.FleetScreen
import com.example.ui.screens.InventoryVanScreen
import com.example.ui.screens.MeterReadingOcrScreen
import com.example.ui.screens.TicketDetailScreen
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val snackbarHostState = remember { SnackbarHostState() }
                val snackbarMessage by viewModel.snackBarMessage.collectAsStateWithLifecycle()

                LaunchedEffect(snackbarMessage) {
                    snackbarMessage?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearSnackbar()
                    }
                }

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val bottomNavItems = listOf(
                    Triple(Screen.Dashboard, Icons.Default.Dashboard, "Inicio"),
                    Triple(Screen.Fleet, Icons.Default.Print, "Parque"),
                    Triple(Screen.FieldTickets, Icons.Default.Build, "Tickets"),
                    Triple(Screen.Billing, Icons.Default.MonetizationOn, "Facturación"),
                    Triple(Screen.VanInventory, Icons.Default.LocalShipping, "Inventario")
                )

                val showBottomBar = bottomNavItems.any { it.first.route == currentRoute }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar {
                                bottomNavItems.forEach { (screen, icon, label) ->
                                    val selected = currentRoute == screen.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (currentRoute != screen.route) {
                                                navController.navigate(screen.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        },
                                        icon = { Icon(imageVector = icon, contentDescription = label) },
                                        label = {
                                            Text(
                                                text = label,
                                                fontSize = 11.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = BrandPrimary,
                                            selectedTextColor = BrandPrimary,
                                            indicatorColor = BrandPrimary.copy(alpha = 0.15f)
                                        ),
                                        modifier = Modifier.testTag("bottom_nav_${screen.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Dashboard.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Dashboard.route) {
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigateTo = { screen -> navController.navigate(screen.route) }
                            )
                        }

                        composable(Screen.Fleet.route) {
                            FleetScreen(
                                viewModel = viewModel,
                                onNavigateTo = { screen -> navController.navigate(screen.route) }
                            )
                        }

                        composable(Screen.AssetDetail.route) {
                            AssetDetailScreen(
                                viewModel = viewModel,
                                onNavigateTo = { screen -> navController.navigate(screen.route) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Screen.Billing.route) {
                            BillingCalculatorScreen(
                                viewModel = viewModel
                            )
                        }

                        composable(Screen.MeterReading.route) {
                            MeterReadingOcrScreen(
                                viewModel = viewModel
                            )
                        }

                        composable(Screen.FieldTickets.route) {
                            FieldTicketsScreen(
                                viewModel = viewModel,
                                onNavigateTo = { screen -> navController.navigate(screen.route) }
                            )
                        }

                        composable(Screen.TicketDetail.route) {
                            TicketDetailScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Screen.VanInventory.route) {
                            InventoryVanScreen(
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }
}
