package com.needora.app.ui.screens.home

import com.needora.app.BuildConfig

data class HomeUiState(
    val appName: String = "Needora",
    val applicationId: String = BuildConfig.APPLICATION_ID,
    val versionName: String = BuildConfig.VERSION_NAME,
    val subtitle: String = "Project foundation is configured and ready for features.",
)
