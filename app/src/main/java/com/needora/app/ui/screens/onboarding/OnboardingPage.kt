package com.needora.app.ui.screens.onboarding

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backpack
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.PhoneInTalk
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.needora.app.ui.theme.AlertCritical
import com.needora.app.ui.theme.AlertCriticalBg
import com.needora.app.ui.theme.AlertWarning
import com.needora.app.ui.theme.AlertWarningBg
import com.needora.app.ui.theme.NeedoraBluePrimary
import com.needora.app.ui.theme.StatusInfo
import com.needora.app.ui.theme.StatusInfoBg

data class OnboardingHighlight(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val accentColor: Color? = null,
    val accentBg: Color? = null,
)

data class OnboardingPage(
    val stepLabel: String,
    val title: String,
    val subtitle: String,
    val heroIcon: ImageVector,
    val highlights: List<OnboardingHighlight>,
    val showPriorityLegend: Boolean = false,
)

object NeedoraOnboardingContent {
    val pages: List<OnboardingPage> = listOf(
        OnboardingPage(
            stepLabel = "01 • Prevention",
            title = "Stay Ahead with Disaster Prevention",
            subtitle = "Early awareness helps you protect your family and avoid high-risk areas before conditions worsen.",
            heroIcon = Icons.Outlined.Shield,
            highlights = listOf(
                OnboardingHighlight(
                    icon = Icons.Outlined.Campaign,
                    title = "Real-Time Hazard Advisories",
                    description = "Monitor flood watches, storm warnings, and local safety updates in one place.",
                ),
                OnboardingHighlight(
                    icon = Icons.Outlined.LocationOn,
                    title = "Safe Zone Awareness",
                    description = "Identify open shelters, safe routes, and relief hubs away from affected zones.",
                ),
                OnboardingHighlight(
                    icon = Icons.Outlined.CheckCircle,
                    title = "Preventive Safety Guidance",
                    description = "Follow practical steps to secure documents, power backup, and clean water early.",
                ),
            ),
        ),
        OnboardingPage(
            stepLabel = "02 • Preparedness",
            title = "Be Ready Before Emergencies Strike",
            subtitle = "Simple preparation reduces panic and ensures essential supplies and contacts are always within reach.",
            heroIcon = Icons.Outlined.Backpack,
            highlights = listOf(
                OnboardingHighlight(
                    icon = Icons.Outlined.MedicalServices,
                    title = "72-Hour Essential Kit",
                    description = "Track water, dry food, flashlights, prescriptions, and first-aid items using the checklist.",
                ),
                OnboardingHighlight(
                    icon = Icons.Outlined.HomeWork,
                    title = "Know Nearby Shelters",
                    description = "Browse verified shelters, clinics, and water hubs with live availability badges.",
                ),
                OnboardingHighlight(
                    icon = Icons.Outlined.PhoneInTalk,
                    title = "One-Tap Emergency Lines",
                    description = "Quickly reach 112, Disaster Management (1078), Ambulance (108), and Rescue teams.",
                ),
            ),
        ),
        OnboardingPage(
            stepLabel = "03 • Prioritization",
            title = "Fair Relief Request Prioritization",
            subtitle = "Requests are organized by urgency so life-saving aid reaches the most vulnerable people first.",
            heroIcon = Icons.Outlined.PriorityHigh,
            showPriorityLegend = true,
            highlights = listOf(
                OnboardingHighlight(
                    icon = Icons.Outlined.PriorityHigh,
                    title = "Critical — Immediate Response",
                    description = "Life-safety rescues, urgent medical needs, oxygen, and stranded residents.",
                    accentColor = AlertCritical,
                    accentBg = AlertCriticalBg,
                ),
                OnboardingHighlight(
                    icon = Icons.Outlined.Timeline,
                    title = "High — Rapid Relief",
                    description = "Drinking water shortages, family food rations, and urgent shelter space.",
                    accentColor = AlertWarning,
                    accentBg = AlertWarningBg,
                ),
                OnboardingHighlight(
                    icon = Icons.Outlined.CheckCircle,
                    title = "Standard — Scheduled Support",
                    description = "Non-urgent bedding, hygiene packs, and routine supply follow-ups.",
                    accentColor = StatusInfo,
                    accentBg = StatusInfoBg,
                ),
            ),
        ),
    )

    val defaultAccent: Color = NeedoraBluePrimary
}
