package com.needora.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.needora.app.data.repository.SampleDisasterData
import com.needora.app.domain.model.ChecklistItem
import com.needora.app.domain.model.DisasterAlert
import com.needora.app.domain.model.EmergencyContact
import com.needora.app.domain.model.ReliefCategory
import com.needora.app.domain.model.ReliefRequest
import com.needora.app.domain.model.ReliefResource
import com.needora.app.domain.model.RequestStatus
import com.needora.app.domain.model.ResourceAvailability
import com.needora.app.domain.model.UrgencyLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NeedoraDashboardUiState(
    val alerts: List<DisasterAlert> = SampleDisasterData.alerts,
    val resources: List<ReliefResource> = SampleDisasterData.resources,
    val requests: List<ReliefRequest> = SampleDisasterData.initialRequests,
    val emergencyContacts: List<EmergencyContact> = SampleDisasterData.emergencyContacts,
    val checklist: List<ChecklistItem> = SampleDisasterData.safetyChecklist,
    val selectedCategory: ReliefCategory? = null,
    val resourceSearchQuery: String = "",
) {
    val openShelterCount: Int
        get() = resources.count {
            it.category == ReliefCategory.SHELTER && it.availability != ResourceAvailability.FULL
        }

    val activeRequestCount: Int
        get() = requests.count { it.status != RequestStatus.RESOLVED }

    val filteredResources: List<ReliefResource>
        get() = resources.filter { resource ->
            val matchesCategory = selectedCategory == null || resource.category == selectedCategory
            val query = resourceSearchQuery.trim()
            val matchesQuery = query.isEmpty() ||
                resource.name.contains(query, ignoreCase = true) ||
                resource.location.contains(query, ignoreCase = true) ||
                resource.capacityNote.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }

    val checkedItemCount: Int
        get() = checklist.count { it.isChecked }
}

class NeedoraDashboardViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(NeedoraDashboardUiState())
    val uiState: StateFlow<NeedoraDashboardUiState> = _uiState.asStateFlow()

    private var nextRequestNumber = 1043

    fun selectCategory(category: ReliefCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateResourceSearch(query: String) {
        _uiState.update { it.copy(resourceSearchQuery = query) }
    }

    fun submitReliefRequest(
        title: String,
        category: ReliefCategory,
        location: String,
        urgency: UrgencyLevel,
        details: String,
    ): Boolean {
        val cleanTitle = title.trim()
        val cleanLocation = location.trim()
        if (cleanTitle.isEmpty() || cleanLocation.isEmpty()) return false

        val newRequest = ReliefRequest(
            id = "REQ-${nextRequestNumber++}",
            title = cleanTitle,
            category = category,
            location = cleanLocation,
            urgency = urgency,
            details = details.trim().ifEmpty { "Support requested via Needora app." },
            status = RequestStatus.PENDING,
            timestamp = "Just now",
        )

        _uiState.update { state ->
            state.copy(requests = listOf(newRequest) + state.requests)
        }
        return true
    }

    fun toggleChecklistItem(itemId: String) {
        _uiState.update { state ->
            state.copy(
                checklist = state.checklist.map { item ->
                    if (item.id == itemId) item.copy(isChecked = !item.isChecked) else item
                },
            )
        }
    }
}
