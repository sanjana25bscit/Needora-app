package com.needora.app.ui.screens.home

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
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.PhoneInTalk
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WarningAmber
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.needora.app.R
import com.needora.app.domain.model.AdvisoryLevel
import com.needora.app.domain.model.DisasterAlert
import com.needora.app.domain.model.ReliefCategory
import com.needora.app.domain.model.ReliefRequest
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
import com.needora.app.ui.viewmodel.NeedoraDashboardUiState
import com.needora.app.ui.viewmodel.NeedoraDashboardViewModel

@Composable
fun HomeScreen(
    viewModel: NeedoraDashboardViewModel,
    onOpenSettings: () -> Unit,
    onOpenResources: (ReliefCategory?) -> Unit,
    onOpenRequests: () -> Unit,
    onOpenEmergency: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(
        uiState = uiState,
        onOpenSettings = onOpenSettings,
        onOpenResources = onOpenResources,
        onOpenRequests = onOpenRequests,
        onOpenEmergency = onOpenEmergency,
    )
}

@Composable
private fun HomeContent(
    uiState: NeedoraDashboardUiState,
    onOpenSettings: () -> Unit,
    onOpenResources: (ReliefCategory?) -> Unit,
    onOpenRequests: () -> Unit,
    onOpenEmergency: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NeedoraTopBar(
                title = stringResource(R.string.app_name),
                subtitle = stringResource(R.string.app_tagline),
                actions = {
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
            item {
                HeroStatusBanner(
                    alertCount = uiState.alerts.size,
                    openShelterCount = uiState.openShelterCount,
                    activeRequestCount = uiState.activeRequestCount,
                    onRequestHelp = onOpenRequests,
                    onCallEmergency = onOpenEmergency,
                )
            }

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
                            title = "Request Help",
                            subtitle = "Submit aid need",
                            icon = Icons.Outlined.AddCircleOutline,
                            onClick = onOpenRequests,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Active Advisories",
                    actionLabel = "All Resources",
                    onActionClick = { onOpenResources(null) },
                )
            }

            items(uiState.alerts.take(2), key = { it.id }) { alert ->
                AdvisoryCard(alert = alert)
            }

            item {
                SectionHeader(
                    title = "Recent Requests",
                    actionLabel = "Manage",
                    onActionClick = onOpenRequests,
                )
            }

            items(uiState.requests.take(2), key = { it.id }) { request ->
                RecentRequestSummaryCard(
                    request = request,
                    onClick = onOpenRequests,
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
    onRequestHelp: () -> Unit,
    onCallEmergency: () -> Unit,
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HeroMetric(label = "Advisories", value = alertCount.toString(), modifier = Modifier.weight(1f))
                    HeroMetric(label = "Shelters", value = openShelterCount.toString(), modifier = Modifier.weight(1f))
                    HeroMetric(label = "Active", value = activeRequestCount.toString(), modifier = Modifier.weight(1f))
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
                        onClick = onCallEmergency,
                        modifier = Modifier.weight(1f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PureWhite.copy(alpha = 0.7f)),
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
                            text = "SOS Lines",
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
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = PureWhite.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun AdvisoryCard(alert: DisasterAlert) {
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
    }
}

@Composable
private fun RecentRequestSummaryCard(
    request: ReliefRequest,
    onClick: () -> Unit,
) {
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
                )
                Text(
                    text = "${request.id} • ${request.location}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StatusPill(
                label = request.status.label,
                contentColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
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
