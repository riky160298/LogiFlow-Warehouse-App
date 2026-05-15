package com.logiflow.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.logiflow.ui.dashboard.DashboardScreen
import com.logiflow.ui.dashboard.DashboardViewModel
import com.logiflow.ui.invoice.InvoiceListScreen
import com.logiflow.ui.invoice.InvoiceViewModel
import com.logiflow.ui.scan.QuickScanScreen
import com.logiflow.ui.scan.ScanViewModel
import com.logiflow.ui.theme.*

// ─── Routes ───────────────────────────────────────────────────────────────────

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Invoices  : Screen("invoices")
    object Scan      : Screen("scan")
    object Stock     : Screen("stock")       // placeholder
    object Profile   : Screen("profile")     // placeholder
}

// ─── Bottom Nav Items ─────────────────────────────────────────────────────────

data class BottomNavItem(
    val screen      : Screen,
    val label       : String,
    val icon        : ImageVector,
    val selectedIcon: ImageVector = icon,
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard, "Home",    Icons.Rounded.SpaceDashboard, Icons.Rounded.SpaceDashboard),
    BottomNavItem(Screen.Invoices,  "Faktur",  Icons.Rounded.Receipt,        Icons.Rounded.Receipt),
    BottomNavItem(Screen.Scan,      "Scan",    Icons.Rounded.QrCodeScanner,  Icons.Rounded.QrCodeScanner),
    BottomNavItem(Screen.Stock,     "Stok",    Icons.Rounded.Inventory2,     Icons.Rounded.Inventory2),
    BottomNavItem(Screen.Profile,   "Profil",  Icons.Rounded.Person,         Icons.Rounded.Person),
)

// ─── Main Nav Host ────────────────────────────────────────────────────────────

@Composable
fun LogiFlowNavHost() {
    val navController = rememberNavController()
    val navBackStack  by navController.currentBackStackEntryAsState()
    val currentRoute  = navBackStack?.destination?.route

    // Shared ViewModels scoped to NavHost
    val dashboardVm: DashboardViewModel = viewModel()
    val invoiceVm  : InvoiceViewModel   = viewModel()
    val scanVm     : ScanViewModel      = viewModel()

    val showBottomNav = currentRoute in listOf(
        Screen.Dashboard.route,
        Screen.Invoices.route,
        Screen.Scan.route,
        Screen.Stock.route,
        Screen.Profile.route,
    )

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomNav,
                enter   = slideInVertically { it } + fadeIn(),
                exit    = slideOutVertically { it } + fadeOut(),
            ) {
                LogiFlowBottomNav(
                    currentRoute  = currentRoute,
                    onNavItemClick = { screen ->
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState    = true
                        }
                    }
                )
            }
        },
        containerColor = Navy900,
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = Screen.Dashboard.route,
            modifier         = Modifier.padding(innerPadding),
        ) {

            // Dashboard
            composable(
                route = Screen.Dashboard.route,
                enterTransition = { fadeIn() },
                exitTransition  = { fadeOut() },
            ) {
                DashboardScreen(
                    viewModel                 = dashboardVm,
                    onNavigateToInvoices      = { navController.navigate(Screen.Invoices.route) },
                    onNavigateToInvoiceDetail = { id ->
                        // In full app: navigate to InvoiceDetail(id)
                        navController.navigate(Screen.Invoices.route)
                    },
                    onNavigateToScan = { navController.navigate(Screen.Scan.route) },
                )
            }

            // Invoice List
            composable(
                route = Screen.Invoices.route,
                enterTransition = { slideInHorizontally { it } + fadeIn() },
                exitTransition  = { slideOutHorizontally { -it } + fadeOut() },
            ) {
                InvoiceListScreen(
                    viewModel       = invoiceVm,
                    onNavigateBack  = { navController.popBackStack() },
                    onNavigateToScan = { invoiceId ->
                        navController.navigate(Screen.Scan.route)
                    },
                )
            }

            // Quick Scan
            composable(
                route = Screen.Scan.route,
                enterTransition = { slideInHorizontally { it } + fadeIn() },
                exitTransition  = { slideOutHorizontally { -it } + fadeOut() },
            ) {
                QuickScanScreen(
                    viewModel       = scanVm,
                    onNavigateBack  = { navController.popBackStack() },
                )
            }

            // Stock — placeholder
            composable(Screen.Stock.route) {
                PlaceholderScreen("Manajemen Stok", "Modul stok sedang dalam pengembangan.")
            }

            // Profile — placeholder
            composable(Screen.Profile.route) {
                PlaceholderScreen("Profil", "Pengaturan akun dan preferensi.")
            }
        }
    }
}

// ─── Bottom Navigation Bar ────────────────────────────────────────────────────

@Composable
fun LogiFlowBottomNav(
    currentRoute: String?,
    onNavItemClick: (Screen) -> Unit,
) {
    NavigationBar(
        containerColor = Navy800,
        tonalElevation = 0.dp,
        modifier       = Modifier.clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.screen.route
            NavigationBarItem(
                selected = selected,
                onClick  = { onNavItemClick(item.screen) },
                icon = {
                    // Scan item gets special pill treatment
                    if (item.screen == Screen.Scan) {
                        Box(
                            modifier = Modifier
                                .size(width = 52.dp, height = 36.dp)
                                .background(
                                    if (selected) Blue500 else Blue500.copy(.15f),
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(item.selectedIcon, contentDescription = item.label,
                                tint = if (selected) White else Blue400,
                                modifier = Modifier.size(22.dp))
                        }
                    } else {
                        Icon(
                            if (selected) item.selectedIcon else item.icon,
                            contentDescription = item.label,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                },
                label = {
                    Text(
                        item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold
                                     else androidx.compose.ui.text.font.FontWeight.Normal,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = Blue400,
                    selectedTextColor   = Blue400,
                    unselectedIconColor = Gray500,
                    unselectedTextColor = Gray500,
                    indicatorColor      = Blue500.copy(.15f),
                ),
            )
        }
    }
}

// ─── Placeholder Screen ───────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceholderScreen(title: String, message: String) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, style = MaterialTheme.typography.headlineMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = Gray100) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy900),
            )
        },
        containerColor = Navy900,
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(Icons.Rounded.Construction, contentDescription = null,
                    tint = Gray600, modifier = Modifier.size(72.dp))
                Text(message, style = MaterialTheme.typography.bodyLarge, color = Gray500,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}
