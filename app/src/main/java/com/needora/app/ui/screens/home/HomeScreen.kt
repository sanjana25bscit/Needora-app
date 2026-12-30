package com.needora.app.ui.screens.home

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PhoneInTalk
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.needora.app.R
import com.needora.app.domain.model.AdvisoryLevel
import com.needora.app.domain.model.DisasterAlert
import com.needora.app.domain.model.PreparednessResource
import com.needora.app.domain.model.ReliefCategory
import com.needora.app.domain.model.ReliefRequest
import com.needora.app.domain.model.UrgencyLevel
import com.needora.app.ui.components.CategoryIconBadge
import com.needora.app.ui.components.NeedoraCard
import com.needora.app.ui.components.NeedoraTopBar
import com.needora.app.ui.components.QuickActionCard
import com.needora.app.ui.components.SectionHeader
import com.needora.app.ui.components.StatusPill
import com.needora.app.ui.theme.AlertCritical
import com.needora.app.ui.theme.AlertCriticalBg
import com.needora.app.ui.theme.AlertWarning
import com.needora.app.ui.theme.AlertWarningBg
import com.needora.app.ui.theme.NeedoraBluePrimary
import com.needora.app.ui.theme.NeedoraBluePrimaryDark
import com.needora.app.ui.theme.PureWhite
import com.needora.app.ui.theme.StatusInfo
import com.needora.app.ui.theme.StatusInfoBg
import com.needora.app.ui.theme.StatusSafe
import com.needora.app.ui.theme.StatusSafeBg
import com.needora.app.ui.viewmodel.NeedoraDashboardUiState
import com.needora.app.ui.viewmodel.NeedoraDashboardViewModel

@Composable
fun HomeScreen(
    viewModel: NeedoraDashboardViewModel,
    onOpenSettings: () -> Unit,
    onOpenResources: (ReliefCategory?) -> Unit,
    onOpenRequests: () -> Unit,
    onOpenEmergency: () -> Unit,
    userName: String? = null,
    onOpenAccount: () -> Unit = onOpenSettings,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var selectedGuide by remember { mutableStateOf<PreparednessResource?>(null) }

    val firstName = userName
        ?.trim()
        ?.split(" ")
        ?.firstOrNull()
        ?.takeIf { it.isNotBlank() }

    HomeContent(
        uiState = uiState,
        greetingTitle = if (firstName != null) "Hello, $firstName" else stringResource(R.string.app_name),
        onOpenSettings = onOpenSettings,
        onOpenAccount = onOpenAccount,
        onOpenResources = onOpenResources,
        onOpenRequests = onOpenRequests,
        onOpenEmergency = onOpenEmergency,
        onCallEmergency = {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))
            context.startActivity(intent)
        },
        onAcknowledgeAlert = viewModel::acknowledgeAlert,
        onRestoreAlerts = viewModel::restoreAllAlerts,
        onOpenGuide = { selectedGuide = it },
    )

    selectedGuide?.let { guide ->
        PreparednessGuideDialog(
            guide = guide,
            onDismiss = { selectedGuide = null },
        )
    }
}

@Composable
private fun HomeContent(
    uiState: NeedoraDashboardUiState,
    greetingTitle: String,
    onOpenSettings: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenResources: (ReliefCategory?) -> Unit,
    onOpenRequests: () -> Unit,
    onOpenEmergency: () -> Unit,
    onCallEmergency: () -> Unit,
    onAcknowledgeAlert: (String) -> Unit,
    onRestoreAlerts: () -> Unit,
    onOpenGuide: (PreparednessResource) -> Unit,
) {
    val activeAlerts = uiState.activeAlerts

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NeedoraTopBar(
                title = greetingTitle,
                subtitle = stringResource(R.string.app_tagline),
                actions = {
                    IconButton(onClick = onOpenAccount) {
                        Icon(
                            imageVector = Icons.Outlined.AccountCircle,
                            contentDescription = "Account",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero Dashboard Summary Banner
            item {
                HeroStatusBanner(
                    alertCount = activeAlerts.size,
                    openShelterCount = uiState.openShelterCount,
                    activeRequestCount = uiState.activeRequestCount,
                    readinessPercent = (uiState.preparednessProgress * 100).toInt(),
                    onRequestHelp = onOpenRequests,
                    onCallSos = onCallEmergency,
                )
            }

            // Quick Actions Grid
            item {
                SectionHeader(title = "Quick Actions")
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        QuickActionCard(
                            title = "Find Shelter",
                            subtitle = "${uiState.openShelterCount} open nearby",
                            icon = Icons.Outlined.HomeWork,
                            onClick = { onOpenResources(ReliefCategory.SHELTER) },
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionCard(
                            title = "Food & Water",
                            subtitle = "Supply hubs",
                            icon = Icons.Outlined.Restaurant,
                            onClick = { onOpenResources(ReliefCategory.FOOD_WATER) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        QuickActionCard(
                            title = "Medical Aid",
                            subtitle = "Clinics & triage",
                            icon = Icons.Outlined.LocalHospital,
                            onClick = { onOpenResources(ReliefCategory.MEDICAL) },
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionCard(
                            title = "Submit Request",
                            subtitle = "Priority aid form",
                            icon = Icons.Outlined.AddCircleOutline,
                            onClick = onOpenRequests,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Disaster Alerts Section
            item {
                SectionHeader(
                    title = "Disaster Alerts (${activeAlerts.size})",
                    actionLabel = if (uiState.acknowledgedAlertIds.isNotEmpty()) "Restore All" else null,
                    onActionClick = if (uiState.acknowledgedAlertIds.isNotEmpty()) onRestoreAlerts else null,
                )
            }

            if (activeAlerts.isEmpty()) {
                item {
                    NeedoraCard(
                        containerColor = StatusSafeBg,
                        borderColor = StatusSafe.copy(alpha = 0.28f),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = StatusSafe,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "All alerts reviewed",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = StatusSafe,
                                )
                                Text(
                                    text = "Tap Restore All to view recent advisories again.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = StatusSafe.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }
            } else {
                items(activeAlerts, key = { it.id }) { alert ->
                    AdvisoryCard(
                        alert = alert,
                        onAcknowledge = { onAcknowledgeAlert(alert.id) },
                    )
                }
            }

            // Relief Requests Section
            item {
                SectionHeader(
                    title = "Relief Requests",
                    actionLabel = "Manage All",
                    onActionClick = onOpenRequests,
                )
                Spacer(modifier = Modifier.height(8.dp))
                RequestSummaryStrip(
                    activeCount = uiState.activeRequestCount,
                    resolvedCount = uiState.resolvedRequestCount,
                    onNewRequest = onOpenRequests,
                )
            }

            items(uiState.requests.take(2), key = { it.id }) { request ->
                RecentRequestSummaryCard(
                    request = request,
                    onClick = onOpenRequests,
                )
            }

            // Preparedness Resources Section
            item {
                SectionHeader(
                    title = "Preparedness Resources",
                    actionLabel = "Checklist",
                    onActionClick = onOpenEmergency,
                )
                Spacer(modifier = Modifier.height(8.dp))
                PreparednessProgressCard(
                    checkedCount = uiState.checkedItemCount,
                    totalCount = uiState.checklist.size,
                    progress = uiState.preparednessProgress,
                    onOpenChecklist = onOpenEmergency,
                )
            }

            items(uiState.preparednessResources, key = { it.id }) { guide ->
                PreparednessResourceCard(
                    guide = guide,
                    onClick = { onOpenGuide(guide) },
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun HeroStatusBanner(
    alertCount: Int,
    openShelterCount: Int,
    activeRequestCount: Int,
    readinessPercent: Int,
    onRequestHelp: () -> Unit,
    onCallSos: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 3.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(NeedoraBluePrimaryDark, NeedoraBluePrimary),
                    ),
                )
                .padding(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Relief Response Hub",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                            )
                            Text(
                                text = "Local coordination status: Active",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite.copy(alpha = 0.85f),
                            )
                        }
                    }
                    StatusPill(
                        label = "LIVE",
                        contentColor = NeedoraBluePrimaryDark,
                        containerColor = PureWhite,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HeroMetric(label = "Alerts", value = alertCount.toString(), modifier = Modifier.weight(1f))
                    HeroMetric(label = "Shelters", value = openShelterCount.toString(), modifier = Modifier.weight(1f))
                    HeroMetric(label = "Requests", value = activeRequestCount.toString(), modifier = Modifier.weight(1f))
                    HeroMetric(label = "Ready", value = "$readinessPercent%", modifier = Modifier.weight(1f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onRequestHelp,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PureWhite,
                            contentColor = NeedoraBluePrimaryDark,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            text = "Request Aid",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    OutlinedButton(
                        onClick = onCallSos,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhoneInTalk,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Call 112",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = PureWhite.copy(alpha = 0.14f),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite.copy(alpha = 0.85f),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AdvisoryCard(
    alert: DisasterAlert,
    onAcknowledge: () -> Unit,
) {
    val (accent, badgeBg, icon) = when (alert.level) {
        AdvisoryLevel.EMERGENCY -> Triple(AlertCritical, AlertCriticalBg, Icons.Outlined.WarningAmber)
        AdvisoryLevel.WARNING -> Triple(AlertWarning, AlertWarningBg, Icons.Outlined.WarningAmber)
        AdvisoryLevel.WATCH -> Triple(StatusInfo, StatusInfoBg, Icons.Outlined.Campaign)
    }

    NeedoraCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
                StatusPill(
                    label = alert.level.label,
                    contentColor = accent,
                    containerColor = badgeBg,
                )
            }
            Text(
                text = alert.issuedAt,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = alert.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = alert.region,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = alert.message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = onAcknowledge) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Mark Read", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun RequestSummaryStrip(
    activeCount: Int,
    resolvedCount: Int,
    onNewRequest: () -> Unit,
) {
    NeedoraCard(
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Column {
                    Text(
                        text = activeCount.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Active",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column {
                    Text(
                        text = resolvedCount.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = StatusSafe,
                    )
                    Text(
                        text = "Resolved",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Button(
                onClick = onNewRequest,
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("New Request", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun RecentRequestSummaryCard(
    request: ReliefRequest,
    onClick: () -> Unit,
) {
    val (urgencyColor, urgencyBg) = when (request.urgency) {
        UrgencyLevel.CRITICAL -> AlertCritical to AlertCriticalBg
        UrgencyLevel.HIGH -> AlertWarning to AlertWarningBg
        UrgencyLevel.STANDARD -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer
    }

    NeedoraCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CategoryIconBadge(category = request.category)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = request.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${request.id} • ${request.location}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            StatusPill(
                label = request.urgency.label,
                contentColor = urgencyColor,
                containerColor = urgencyBg,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = request.status.label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "${(request.status.progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { request.status.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primaryContainer,
        )
    }
}

@Composable
private fun PreparednessProgressCard(
    checkedCount: Int,
    totalCount: Int,
    progress: Float,
    onOpenChecklist: () -> Unit,
) {
    NeedoraCard(onClick = onOpenChecklist) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Checklist,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Emergency Readiness Checklist",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "$checkedCount of $totalCount essential steps completed",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StatusPill(
                label = "${(progress * 100).toInt()}%",
                contentColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primaryContainer,
        )
    }
}

@Composable
private fun PreparednessResourceCard(
    guide: PreparednessResource,
    onClick: () -> Unit,
) {
    NeedoraCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = guide.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = guide.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusPill(
                        label = guide.category,
                        contentColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    )
                    Text(
                        text = guide.readTime,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun PreparednessGuideDialog(
    guide: PreparednessResource,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = guide.category,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = guide.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = guide.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                guide.actionSteps.forEachIndexed { index, step ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Got It")
            }
        },
    )
}
