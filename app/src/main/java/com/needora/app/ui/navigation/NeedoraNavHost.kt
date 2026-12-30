package com.needora.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.needora.app.di.AppContainer
import com.needora.app.ui.screens.home.HomeScreen
import com.needora.app.ui.screens.home.HomeViewModel
import com.needora.app.ui.screens.settings.SettingsScreen
import com.needora.app.ui.screens.settings.SettingsViewModel

@Composable
fun NeedoraNavHost(
    navController: NavHostController,
    appContainer: AppContainer,
) {
    NavHost(
        navController = navController,
        startDestination = NeedoraDestination.HOME.route,
    ) {
        composable(route = NeedoraDestination.HOME.route) {
            val viewModel: HomeViewModel = viewModel()
            HomeScreen(
                viewModel = viewModel,
                onOpenSettings = {
                    navController.navigate(NeedoraDestination.SETTINGS.route) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(route = NeedoraDestination.SETTINGS.route) {
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.provideFactory(appContainer.userPreferencesRepository),
            )
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
