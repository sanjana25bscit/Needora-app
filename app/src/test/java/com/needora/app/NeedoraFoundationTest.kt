package com.needora.app

import com.needora.app.data.preferences.ThemeMode
import com.needora.app.ui.navigation.NeedoraDestination
import com.needora.app.ui.screens.home.HomeUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class NeedoraFoundationTest {
    @Test
    fun homeUiState_usesExpectedDefaults() {
        val state = HomeUiState()
        assertEquals("Needora", state.appName)
        assertEquals("com.needora.app", state.applicationId)
        assertEquals("1.0.0", state.versionName)
    }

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
    }
}
