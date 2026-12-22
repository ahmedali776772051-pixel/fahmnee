package com.example.forsati

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.forsati.layouts.ForsatiAdaptiveScaffold
import com.example.forsati.screens.AgentScreen
import com.example.forsati.screens.ApplicationsScreen
import com.example.forsati.screens.CvAssistantScreen
import com.example.forsati.screens.DiscoverScreen
import com.example.forsati.screens.HomeScreen
import com.example.forsati.screens.OpportunityDetailScreen
import com.example.forsati.screens.ProfileScreen
import com.example.forsati.screens.SavedScreen
import com.example.forsati.screens.SettingsScreen
import com.example.forsati.state.ForsatiViewModel
import com.example.forsati.theme.ForsatiAppTheme
import com.example.forsati.utils.ForsatiRoutes

@Composable
fun ForsatiApp(
    viewModel: ForsatiViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ForsatiRoutes.HOME

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeStatusMessage()
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    ForsatiAppTheme(themePreference = uiState.settings.themePreference) {
        ForsatiAdaptiveScaffold(
            currentRoute = currentRoute,
            snackbarHostState = snackbarHostState,
            onNavigate = ::navigateTopLevel
        ) {
            NavHost(
                navController = navController,
                startDestination = ForsatiRoutes.HOME
            ) {
                composable(ForsatiRoutes.HOME) {
                    HomeScreen(
                        uiState = uiState,
                        onStartSearch = { query ->
                            viewModel.updateDiscoverQuery(query)
                            viewModel.selectDiscoverCategory(null)
                            navigateTopLevel(ForsatiRoutes.DISCOVER)
                        },
                        onCategorySelected = { category ->
                            viewModel.updateDiscoverQuery("")
                            viewModel.selectDiscoverCategory(category)
                            navigateTopLevel(ForsatiRoutes.DISCOVER)
                        },
                        onOpenOpportunity = { id ->
                            navController.navigate(ForsatiRoutes.detail(id))
                        },
                        onToggleSave = viewModel::toggleSaved,
                        onOpenAgent = { navigateTopLevel(ForsatiRoutes.AGENT) },
                        onOpenDiscover = { navigateTopLevel(ForsatiRoutes.DISCOVER) },
                        onOpenCvAssistant = { navigateTopLevel(ForsatiRoutes.CV_ASSISTANT) },
                        onOpenProfile = { navigateTopLevel(ForsatiRoutes.PROFILE) },
                        onOpenSettings = { navigateTopLevel(ForsatiRoutes.SETTINGS) }
                    )
                }

                composable(ForsatiRoutes.DISCOVER) {
                    DiscoverScreen(
                        uiState = uiState,
                        onQueryChange = viewModel::updateDiscoverQuery,
                        onSelectCategory = viewModel::selectDiscoverCategory,
                        onToggleRemoteOnly = viewModel::toggleDiscoverRemoteOnly,
                        onClearFilters = viewModel::clearDiscoverFilters,
                        onOpenOpportunity = { id ->
                            navController.navigate(ForsatiRoutes.detail(id))
                        },
                        onToggleSave = viewModel::toggleSaved
                    )
                }

                composable(ForsatiRoutes.AGENT) {
                    AgentScreen(
                        uiState = uiState,
                        onSendMessage = viewModel::sendAgentMessage,
                        onResetConversation = viewModel::resetAgentConversation,
                        onOpenOpportunity = { id ->
                            navController.navigate(ForsatiRoutes.detail(id))
                        },
                        onToggleSave = viewModel::toggleSaved
                    )
                }

                composable(
                    route = ForsatiRoutes.DETAIL,
                    arguments = listOf(navArgument("opportunityId") { type = NavType.StringType })
                ) { entry ->
                    val oppId = entry.arguments?.getString("opportunityId") ?: ""
                    OpportunityDetailScreen(
                        opportunityId = oppId,
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onToggleSave = viewModel::toggleSaved,
                        onAddApplication = { id ->
                            viewModel.addOrOpenApplication(id)
                        },
                        onTailorCv = { opp ->
                            viewModel.tailorCvForOpportunity(opp)
                            navigateTopLevel(ForsatiRoutes.CV_ASSISTANT)
                        }
                    )
                }

                composable(ForsatiRoutes.SAVED) {
                    SavedScreen(
                        uiState = uiState,
                        onOpenOpportunity = { id ->
                            navController.navigate(ForsatiRoutes.detail(id))
                        },
                        onToggleSave = viewModel::toggleSaved,
                        onGoDiscover = { navigateTopLevel(ForsatiRoutes.DISCOVER) }
                    )
                }

                composable(ForsatiRoutes.APPLICATIONS) {
                    ApplicationsScreen(
                        uiState = uiState,
                        onOpenOpportunity = { id ->
                            navController.navigate(ForsatiRoutes.detail(id))
                        },
                        onUpdateStatus = viewModel::updateApplicationStatus,
                        onUpdateNote = viewModel::updateApplicationNote,
                        onRemoveApplication = viewModel::removeApplication,
                        onGoDiscover = { navigateTopLevel(ForsatiRoutes.DISCOVER) }
                    )
                }

                composable(ForsatiRoutes.CV_ASSISTANT) {
                    CvAssistantScreen(
                        uiState = uiState,
                        onUpdateDraft = viewModel::updateCvDraft,
                        onCopiedMessage = viewModel::showMessage
                    )
                }

                composable(ForsatiRoutes.PROFILE) {
                    ProfileScreen(
                        uiState = uiState,
                        onSaveProfile = viewModel::updateProfile,
                        onOpenCvAssistant = { navigateTopLevel(ForsatiRoutes.CV_ASSISTANT) },
                        onOpenSettings = { navigateTopLevel(ForsatiRoutes.SETTINGS) }
                    )
                }

                composable(ForsatiRoutes.SETTINGS) {
                    SettingsScreen(
                        uiState = uiState,
                        onSelectTheme = viewModel::setThemePreference,
                        onToggleReminders = viewModel::toggleLocalReminders,
                        onToggleDemoBadges = viewModel::toggleDemoBadges,
                        onToggleCompactCards = viewModel::toggleCompactCards,
                        onResetDemoData = viewModel::resetDemoData
                    )
                }
            }
        }
    }
}
