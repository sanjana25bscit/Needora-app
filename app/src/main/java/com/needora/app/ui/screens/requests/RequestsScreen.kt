package com.needora.app.ui.screens.requests

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.needora.app.domain.model.ReliefCategory
import com.needora.app.domain.model.ReliefRequest
import com.needora.app.domain.model.RequestStatus
import com.needora.app.domain.model.UrgencyLevel
import com.needora.app.ui.components.CategoryIconBadge
import com.needora.app.ui.components.NeedoraCard
import com.needora.app.ui.components.NeedoraTopBar
import com.needora.app.ui.components.StatusPill
import com.needora.app.ui.theme.AlertCritical
import com.needora.app.ui.theme.AlertCriticalBg
import com.needora.app.ui.theme.AlertWarning
import com.needora.app.ui.theme.AlertWarningBg
import com.needora.app.ui.theme.StatusInfo
import com.needora.app.ui.theme.StatusInfoBg
import com.needora.app.ui.theme.StatusSafe
import com.needora.app.ui.theme.StatusSafeBg
import com.needora.app.ui.viewmodel.NeedoraDashboardViewModel
import kotlinx.coroutines.launch

@Composable
fun RequestsScreen(
    viewModel: NeedoraDashboardViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showNewRequestDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NeedoraTopBar(
                title = "Relief Requests",
                subtitle = "${uiState.activeRequestCount} active • ${uiState.requests.size} total",
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showNewRequestDialog = true },
                icon = { Icon(imageVector = Icons.Filled.Add, contentDescription = null) },
                text = { Text("New Request", fontWeight = FontWeight.SemiBold) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(uiState.requests, key = { it.id }) { request ->
                RequestCard(request = request)
            }
        }
    }

    if (showNewRequestDialog) {
        NewRequestDialog(
            onDismiss = { showNewRequestDialog = false },
            onSubmit = { title, category, location, urgency, details ->
                val created = viewModel.submitReliefRequest(
                    title = title,
                    category = category,
                    location = location,
                    urgency = urgency,
                    details = details,
                )
                if (created) {
                    showNewRequestDialog = false
                    scope.launch {
                        snackbarHostState.showSnackbar("Relief request submitted")
                    }
                }
            },
        )
    }
}

@Composable
private fun RequestCard(request: ReliefRequest) {
    val (statusColor, statusBg) = when (request.status) {
        RequestStatus.RESOLVED -> StatusSafe to StatusSafeBg
        RequestStatus.DISPATCHED -> StatusInfo to StatusInfoBg
        RequestStatus.IN_PROGRESS -> AlertWarning to AlertWarningBg
        RequestStatus.PENDING -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer
    }

    val (urgencyColor, urgencyBg) = when (request.urgency) {
        UrgencyLevel.CRITICAL -> AlertCritical to AlertCriticalBg
        UrgencyLevel.HIGH -> AlertWarning to AlertWarningBg
        UrgencyLevel.STANDARD -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceVariant
    }

    NeedoraCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CategoryIconBadge(category = request.category)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = request.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${request.id} • ${request.timestamp}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StatusPill(
                label = request.status.label,
                contentColor = statusColor,
                containerColor = statusBg,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = request.details,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = request.location,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            StatusPill(
                label = request.urgency.label,
                contentColor = urgencyColor,
                containerColor = urgencyBg,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = { request.status.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = statusColor,
            trackColor = statusBg,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewRequestDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, ReliefCategory, String, UrgencyLevel, String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ReliefCategory.FOOD_WATER) }
    var urgency by remember { mutableStateOf(UrgencyLevel.HIGH) }
    var validationError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Submit Relief Request",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = false
                    },
                    label = { Text("What do you need?") },
                    isError = validationError && title.isBlank(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = {
                        location = it
                        validationError = false
                    },
                    label = { Text("Location / Landmark") },
                    isError = validationError && location.isBlank(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ReliefCategory.entries.forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item.label) },
                        )
                    }
                }
                Text(
                    text = "Urgency",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    UrgencyLevel.entries.forEach { level ->
                        FilterChip(
                            selected = urgency == level,
                            onClick = { urgency = level },
                            label = { Text(level.label) },
                        )
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Additional details (optional)") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (validationError) {
                    Text(
                        text = "Please enter both the request title and location.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank() || location.isBlank()) {
                        validationError = true
                    } else {
                        onSubmit(title, category, location, urgency, details)
                    }
                },
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
