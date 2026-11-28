package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.AGYResortTheme
import com.example.ui.theme.SurfaceDark
import com.example.viewmodel.ResortViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            AGYResortTheme {
                AGYResortApp()
            }
        }
    }
}

@Composable
fun AGYResortApp(
    viewModel: ResortViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var showNotifications by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.toastBanner) {
        if (uiState.toastBanner != null) {
            delay(3600L)
            viewModel.dismissToast()
        }
    }

    val navigateToTab: (ResortTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceDark)
    ) {
        val isWideScreen = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWideScreen) {
                ResortNavigationRail(
                    currentRoute = currentRoute,
                    onNavigate = navigateToTab
                )
            }

            Scaffold(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                containerColor = SurfaceDark,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    ResortTopBar(
                        locationLabel = uiState.selectedLocation,
                        unreadCount = uiState.unreadNotificationCount,
                        onLocationClick = { viewModel.toggleLocation() },
                        onNotificationsClick = { showNotifications = true },
                        onProfileClick = { navigateToTab(ResortTab.ACCOUNT) }
                    )
                },
                bottomBar = {
                    if (!isWideScreen) {
                        ResortBottomNavigationBar(
                            currentRoute = currentRoute,
                            onNavigate = navigateToTab
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ResortTab.HOME.route,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(ResortTab.HOME.route) {
                            LuxuryPortalScreen(
                                uiState = uiState,
                                onPortalModeSelected = { viewModel.setPortalMode(it) },
                                onCheckAvailability = { navigateToTab(ResortTab.BOOKINGS) },
                                onOpenDining = { navigateToTab(ResortTab.DINING) },
                                onCycleDates = { navigateToTab(ResortTab.BOOKINGS) },
                                onAdjustGuests = { viewModel.adjustGuests(1) },
                                onCycleSuiteClass = { viewModel.cycleSuiteTier() },
                                onSuiteClick = { suiteId ->
                                    viewModel.selectSuite(suiteId)
                                    navController.navigate("suite_detail/$suiteId?tour=false")
                                },
                                onVirtualTourClick = { suiteId ->
                                    viewModel.selectSuite(suiteId)
                                    navController.navigate("suite_detail/$suiteId?tour=true")
                                },
                                onBookSuiteClick = { suiteId ->
                                    viewModel.selectSuite(suiteId)
                                    navigateToTab(ResortTab.BOOKINGS)
                                },
                                onToggleFavorite = { viewModel.toggleFavoriteSuite(it) },
                                onConnectButler = { navigateToTab(ResortTab.ACCOUNT) },
                                onExperienceRequested = { exp ->
                                    viewModel.showToast(
                                        "${exp.title} Scheduled",
                                        "Julian Vance has received your concierge preference."
                                    )
                                }
                            )
                        }

                        composable(
                            route = "suite_detail/{suiteId}?tour={tour}",
                            arguments = listOf(
                                navArgument("suiteId") { type = NavType.StringType },
                                navArgument("tour") {
                                    type = NavType.BoolType
                                    defaultValue = false
                                }
                            )
                        ) { entry ->
                            val suiteId = entry.arguments?.getString("suiteId") ?: "villa_108"
                            val startWithTour = entry.arguments?.getBoolean("tour") ?: false
                            val suite = uiState.suites.firstOrNull { it.id == suiteId } ?: uiState.selectedSuite
                            SuiteDetailScreen(
                                suite = suite,
                                isFavorite = uiState.favoriteSuiteIds.contains(suite.id),
                                dateRangeLabel = uiState.dateRangeLabel,
                                nightsCount = uiState.nightsCount,
                                startWithVirtualTour = startWithTour,
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = { viewModel.toggleFavoriteSuite(suite.id) },
                                onShare = {
                                    viewModel.showToast(
                                        "Private Link Copied",
                                        "Invitation for ${suite.name} ready to share."
                                    )
                                },
                                onBookSuite = {
                                    viewModel.selectSuite(suite.id)
                                    navigateToTab(ResortTab.BOOKINGS)
                                }
                            )
                        }

                        composable(ResortTab.BOOKINGS.route) {
                            AvailabilityCheckoutScreen(
                                uiState = uiState,
                                onQuickFilter = { viewModel.applyQuickDateFilter(it) },
                                onSwitchMonth = { viewModel.switchMonth(it) },
                                onSelectDay = { viewModel.selectCalendarDay(it) },
                                onAdjustGuests = { viewModel.adjustGuests(it) },
                                onToggleInclusion = { viewModel.toggleInclusion(it) },
                                onSelectPaymentMethod = { viewModel.selectPaymentMethod(it) },
                                onConfirmReservation = { viewModel.confirmReservation() },
                                onDismissConfirmation = { viewModel.dismissReservationDialog() },
                                onViewSuiteDetail = { suiteId ->
                                    navController.navigate("suite_detail/$suiteId?tour=false")
                                }
                            )
                        }

                        composable(ResortTab.DINING.route) {
                            GourmetDiningScreen(
                                uiState = uiState,
                                onDeliveryModeChange = { viewModel.setDeliveryMode(it) },
                                onCycleDeliveryRoom = { viewModel.cycleDeliveryRoom() },
                                onOutsideAddressChange = { viewModel.updateOutsideAddress(it) },
                                onSelectCategory = { viewModel.selectDiningCategory(it) },
                                onAddDish = { viewModel.addDishToCart(it) },
                                onUpdateDishQty = { id, delta -> viewModel.updateDishQuantity(id, delta) },
                                onUpdateDiningNote = { viewModel.updateDiningNote(it) },
                                onSubmitOrderToTracker = {
                                    if (viewModel.placeDiningOrder()) {
                                        navigateToTab(ResortTab.STATUS)
                                    }
                                }
                            )
                        }

                        composable(ResortTab.STATUS.route) {
                            OrderStatusScreen(
                                uiState = uiState,
                                onToggleOrderAccordion = { viewModel.toggleOrderAccordion() },
                                onAdvanceStage = { viewModel.advanceOrderStage(it) },
                                onCallButlerAudio = {
                                    viewModel.showToast(
                                        "Encrypted Audio Ready",
                                        "Connecting private in-villa line to Julian Vance."
                                    )
                                },
                                onSendVillaNote = { note ->
                                    viewModel.showToast(
                                        "Gate / Villa Note Sent",
                                        if (note.isBlank()) "Priority arrival note attached." else "\"$note\" sent to Julian Vance."
                                    )
                                },
                                onRequestTablePlacement = { viewModel.requestDiningTablePlacement() }
                            )
                        }

                        composable(ResortTab.ACCOUNT.route) {
                            VipMembershipScreen(
                                uiState = uiState,
                                onTapDigitalKey = { viewModel.tapDigitalSuiteKey() },
                                onCallButler = { viewModel.summonButler() },
                                onServiceRequested = { viewModel.requestButlerService(it) },
                                onSendButlerMessage = { viewModel.sendButlerMessage(it) }
                            )
                        }
                    }

                    LuxuryToastBanner(
                        toast = uiState.toastBanner,
                        onDismiss = { viewModel.dismissToast() },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    )
                }
            }
        }
    }

    if (showNotifications) {
        NotificationsSheet(
            notifications = uiState.notifications,
            onMarkAllRead = { viewModel.markAllNotificationsRead() },
            onDismiss = { showNotifications = false }
        )
    }
}
