package com.needora.app.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.needora.app.di.AppContainer
import com.needora.app.domain.model.ReliefCategory
import com.needora.app.ui.components.NeedoraBottomBar
import com.needora.app.ui.screens.auth.AuthViewModel
import com.needora.app.ui.screens.auth.LoginScreen
import com.needora.app.ui.screens.auth.LogoutScreen
import com.needora.app.ui.screens.auth.RegisterScreen
import com.needora.app.ui.screens.emergency.EmergencyScreen
import com.needora.app.ui.screens.home.HomeScreen
import com.needora.app.ui.screens.onboarding.OnboardingScreen
import com.needora.app.ui.screens.requests.RequestsScreen
import com.needora.app.ui.screens.resources.ResourcesScreen
import com.needora.app.ui.screens.settings.SettingsScreen
import com.needora.app.ui.screens.settings.SettingsViewModel
import com.needora.app.ui.screens.splash.SplashScreen
import com.needora.app.ui.viewmodel.NeedoraDashboardViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun NeedoraNavHost(
    navController: NavHostController,
    appContainer: AppContainer,
) {
    val dashboardViewModel: NeedoraDashboardViewModel = viewModel()
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.provideFactory(appContainer.authRepository),
    )
    val authSession by authViewModel.sessionState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = NeedoraDestination.bottomNavItems.any { it.route == currentRoute }
    val coroutineScope = rememberCoroutineScope()

    var hasCompletedOnboarding by remember { mutableStateOf<Boolean?>(null) }
    var isInitiallyLoggedIn by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(appContainer) {
        hasCompletedOnboarding = appContainer.userPreferencesRepository.userPreferencesFlow
            .first()
            .hasCompletedOnboarding
        isInitiallyLoggedIn = appContainer.authRepository.sessionFlow
            .first()
            .isLoggedIn
    }

    val navigateToTab: (NeedoraDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openResourcesWithCategory: (ReliefCategory?) -> Unit = { category ->
        dashboardViewModel.selectCategory(category)
        navigateToTab(NeedoraDestination.RESOURCES)
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NeedoraBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = navigateToTab,
                )
            }
        },
    ) { outerPadding ->
        Box(modifier = Modifier.padding(bottom = outerPadding.calculateBottomPadding())) {
            NavHost(
                navController = navController,
                startDestination = NeedoraDestination.SPLASH.route,
                enterTransition = { fadeIn(animationSpec = tween(320)) },
                exitTransition = { fadeOut(animationSpec = tween(260)) },
            ) {
                composable(
                    route = NeedoraDestination.SPLASH.route,
                    exitTransition = { fadeOut(animationSpec = tween(420)) },
                ) {
                    SplashScreen(
                        onSplashFinished = {
                            val destination = when {
                                hasCompletedOnboarding != true -> NeedoraDestination.ONBOARDING.route
                                isInitiallyLoggedIn == true || authSession.isLoggedIn -> NeedoraDestination.HOME.route
                                else -> NeedoraDestination.LOGIN.route
                            }
                            navController.navigate(destination) {
                                popUpTo(NeedoraDestination.SPLASH.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(
                    route = NeedoraDestination.ONBOARDING.route,
                    exitTransition = { fadeOut(animationSpec = tween(340)) },
                ) {
                    OnboardingScreen(
                        onFinished = {
                            hasCompletedOnboarding = true
                            coroutineScope.launch {
                                appContainer.userPreferencesRepository.setHasCompletedOnboarding(true)
                            }
                            if (navController.previousBackStackEntry?.destination?.route == NeedoraDestination.SETTINGS.route) {
                                navController.popBackStack()
                            } else {
                                val nextRoute = if (isInitiallyLoggedIn == true || authSession.isLoggedIn) {
                                    NeedoraDestination.HOME.route
                                } else {
                                    NeedoraDestination.LOGIN.route
                                }
                                navController.navigate(nextRoute) {
                                    popUpTo(NeedoraDestination.ONBOARDING.route) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        },
                    )
                }

                composable(route = NeedoraDestination.LOGIN.route) {
                    LoginScreen(
                        viewModel = authViewModel,
                        onLoginSuccess = {
                            isInitiallyLoggedIn = true
                            navController.navigate(NeedoraDestination.HOME.route) {
                                popUpTo(NeedoraDestination.LOGIN.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onNavigateToRegister = {
                            navController.navigate(NeedoraDestination.REGISTER.route) {
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(route = NeedoraDestination.REGISTER.route) {
                    RegisterScreen(
                        viewModel = authViewModel,
                        onRegisterSuccess = {
                            isInitiallyLoggedIn = true
                            navController.navigate(NeedoraDestination.HOME.route) {
                                popUpTo(NeedoraDestination.LOGIN.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onNavigateToLogin = {
                            navController.popBackStack()
                        },
                    )
                }

                composable(route = NeedoraDestination.LOGOUT.route) {
                    LogoutScreen(
                        viewModel = authViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onLoggedOut = {
                            isInitiallyLoggedIn = false
                            navController.navigate(NeedoraDestination.LOGIN.route) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(route = NeedoraDestination.HOME.route) {
                    HomeScreen(
                        viewModel = dashboardViewModel,
                        onOpenSettings = {
                            navController.navigate(NeedoraDestination.SETTINGS.route) {
                                launchSingleTop = true
                            }
                        },
                        onOpenResources = openResourcesWithCategory,
                        onOpenRequests = { navigateToTab(NeedoraDestination.REQUESTS) },
                        onOpenEmergency = { navigateToTab(NeedoraDestination.EMERGENCY) },
                        userName = authSession.user?.fullName,
                        onOpenAccount = {
                            navController.navigate(NeedoraDestination.LOGOUT.route) {
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(route = NeedoraDestination.RESOURCES.route) {
                    ResourcesScreen(viewModel = dashboardViewModel)
                }

                composable(route = NeedoraDestination.REQUESTS.route) {
                    RequestsScreen(viewModel = dashboardViewModel)
                }

                composable(route = NeedoraDestination.EMERGENCY.route) {
                    EmergencyScreen(viewModel = dashboardViewModel)
                }

                composable(route = NeedoraDestination.SETTINGS.route) {
                    val viewModel: SettingsViewModel = viewModel(
                        factory = SettingsViewModel.provideFactory(appContainer.userPreferencesRepository),
                    )
                    SettingsScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onReplayOnboarding = {
                            navController.navigate(NeedoraDestination.ONBOARDING.route) {
                                launchSingleTop = true
                            }
                        },
                        currentUserName = authSession.user?.fullName,
                        currentUserEmail = authSession.user?.email,
                        onOpenAccountLogout = {
                            navController.navigate(NeedoraDestination.LOGOUT.route) {
                                launchSingleTop = true
                            }
                        },
                    )
                }
            }
        }
    }
}
