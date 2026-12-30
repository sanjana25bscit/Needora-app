package com.needora.app.domain.model

enum class ReliefCategory(val label: String) {
    SHELTER("Shelter"),
    FOOD_WATER("Food & Water"),
    MEDICAL("Medical"),
    RESCUE("Rescue"),
}

enum class UrgencyLevel(val label: String) {
    STANDARD("Standard"),
    HIGH("High"),
    CRITICAL("Critical"),
}

enum class RequestStatus(val label: String, val progress: Float) {
    PENDING("Submitted", 0.25f),
    IN_PROGRESS("In Review", 0.55f),
    DISPATCHED("Dispatched", 0.8f),
    RESOLVED("Resolved", 1f),
}

enum class AdvisoryLevel(val label: String) {
    WATCH("Watch"),
    WARNING("Warning"),
    EMERGENCY("Emergency"),
}

enum class ResourceAvailability(val label: String) {
    OPEN("Open"),
    LIMITED("Limited"),
    FULL("Full"),
}

data class DisasterAlert(
    val id: String,
    val title: String,
    val region: String,
    val message: String,
    val issuedAt: String,
    val level: AdvisoryLevel,
)

data class ReliefResource(
    val id: String,
    val name: String,
    val category: ReliefCategory,
    val location: String,
    val distanceKm: String,
    val availability: ResourceAvailability,
    val capacityNote: String,
    val contactNumber: String,
)

data class ReliefRequest(
    val id: String,
    val title: String,
    val category: ReliefCategory,
    val location: String,
    val urgency: UrgencyLevel,
    val details: String,
    val status: RequestStatus,
    val timestamp: String,
)

data class EmergencyContact(
    val id: String,
    val name: String,
    val number: String,
    val description: String,
)

data class ChecklistItem(
    val id: String,
    val phase: String,
    val title: String,
    val isChecked: Boolean = false,
)

data class PreparednessResource(
    val id: String,
    val title: String,
    val category: String,
    val readTime: String,
    val summary: String,
    val actionSteps: List<String>,
)
