package com.needora.app

import com.needora.app.data.preferences.ThemeMode
import com.needora.app.domain.model.ReliefCategory
import com.needora.app.domain.model.UrgencyLevel
import com.needora.app.ui.navigation.NeedoraDestination
import com.needora.app.ui.screens.onboarding.NeedoraOnboardingContent
import com.needora.app.ui.viewmodel.NeedoraDashboardViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NeedoraFoundationTest {
    @Test
    fun themeMode_fromStoredValue_fallsBackToSystem() {
        assertEquals(ThemeMode.DARK, ThemeMode.fromStoredValue("dark"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStoredValue("LIGHT"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStoredValue(null))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStoredValue("unknown"))
    }

    @Test
    fun navigationDestinations_haveUniqueRoutes() {
        val routes = NeedoraDestination.entries.map { it.route }
        assertEquals(routes.size, routes.toSet().size)
        assertEquals(4, NeedoraDestination.bottomNavItems.size)
        assertFalse(NeedoraDestination.bottomNavItems.contains(NeedoraDestination.SPLASH))
        assertFalse(NeedoraDestination.bottomNavItems.contains(NeedoraDestination.ONBOARDING))
        assertFalse(NeedoraDestination.bottomNavItems.contains(NeedoraDestination.LOGIN))
        assertFalse(NeedoraDestination.bottomNavItems.contains(NeedoraDestination.REGISTER))
        assertFalse(NeedoraDestination.bottomNavItems.contains(NeedoraDestination.LOGOUT))
    }

    @Test
    fun onboardingPages_coverPreventionPreparednessAndPrioritization() {
        val pages = NeedoraOnboardingContent.pages
        assertEquals(3, pages.size)
        assertTrue(pages[0].stepLabel.contains("Prevention", ignoreCase = true))
        assertTrue(pages[1].stepLabel.contains("Preparedness", ignoreCase = true))
        assertTrue(pages[2].stepLabel.contains("Prioritization", ignoreCase = true))
        assertTrue(pages.all { it.highlights.isNotEmpty() && it.title.isNotBlank() && it.subtitle.isNotBlank() })
    }

    @Test
    fun dashboardViewModel_filtersResourcesByCategoryAndQuery() {
        val vm = NeedoraDashboardViewModel()
        vm.selectCategory(ReliefCategory.SHELTER)
        assertTrue(vm.uiState.value.filteredResources.all { it.category == ReliefCategory.SHELTER })

        vm.updateResourceSearch("Westside")
        assertEquals(1, vm.uiState.value.filteredResources.size)
    }

    @Test
    fun dashboardViewModel_submitsValidReliefRequestAndRejectsBlank() {
        val vm = NeedoraDashboardViewModel()
        val initialCount = vm.uiState.value.requests.size

        assertFalse(
            vm.submitReliefRequest(
                title = "  ",
                category = ReliefCategory.FOOD_WATER,
                location = "Zone A",
                urgency = UrgencyLevel.HIGH,
                details = "",
            ),
        )
        assertEquals(initialCount, vm.uiState.value.requests.size)

        assertTrue(
            vm.submitReliefRequest(
                title = "Water supply needed",
                category = ReliefCategory.FOOD_WATER,
                location = "Zone A",
                urgency = UrgencyLevel.HIGH,
                details = "Need 2 cases",
            ),
        )
        assertEquals(initialCount + 1, vm.uiState.value.requests.size)
        assertEquals("Water supply needed", vm.uiState.value.requests.first().title)
    }

    @Test
    fun dashboardViewModel_togglesChecklistItem() {
        val vm = NeedoraDashboardViewModel()
        val firstId = vm.uiState.value.checklist.first().id
        assertEquals(0, vm.uiState.value.checkedItemCount)

        vm.toggleChecklistItem(firstId)
        assertEquals(1, vm.uiState.value.checkedItemCount)

        vm.toggleChecklistItem(firstId)
        assertEquals(0, vm.uiState.value.checkedItemCount)
    }

    @Test
    fun dashboardViewModel_acknowledgesAndRestoresAlerts() {
        val vm = NeedoraDashboardViewModel()
        val total = vm.uiState.value.alerts.size
        val firstId = vm.uiState.value.alerts.first().id

        vm.acknowledgeAlert(firstId)
        assertEquals(total - 1, vm.uiState.value.activeAlerts.size)

        vm.restoreAllAlerts()
        assertEquals(total, vm.uiState.value.activeAlerts.size)
        assertTrue(vm.uiState.value.preparednessResources.isNotEmpty())
    }
}
