package com.needora.app.data.repository

import com.needora.app.domain.model.AdvisoryLevel
import com.needora.app.domain.model.ChecklistItem
import com.needora.app.domain.model.DisasterAlert
import com.needora.app.domain.model.EmergencyContact
import com.needora.app.domain.model.PreparednessResource
import com.needora.app.domain.model.ReliefCategory
import com.needora.app.domain.model.ReliefRequest
import com.needora.app.domain.model.ReliefResource
import com.needora.app.domain.model.RequestStatus
import com.needora.app.domain.model.ResourceAvailability
import com.needora.app.domain.model.UrgencyLevel

object SampleDisasterData {
    val alerts = listOf(
        DisasterAlert(
            id = "alert-1",
            title = "Heavy Rainfall & Flood Watch",
            region = "Coastal & Low-Lying Zones",
            message = "Avoid flooded underpasses and move essentials to higher ground. Community shelters are open with drinking water and first aid.",
            issuedAt = "Updated 15 min ago",
            level = AdvisoryLevel.WARNING,
        ),
        DisasterAlert(
            id = "alert-2",
            title = "Mobile Water Distribution Active",
            region = "North District & Ward 4",
            message = "Clean drinking water tankers are stationed near Central High School and Riverfront Park until 8:00 PM.",
            issuedAt = "Updated 1 hr ago",
            level = AdvisoryLevel.WATCH,
        ),
        DisasterAlert(
            id = "alert-3",
            title = "Power Restoration Advisory",
            region = "East Sector",
            message = "Emergency crews are restoring feeder lines. Keep phones charged and use flashlights instead of open flames.",
            issuedAt = "Updated 2 hrs ago",
            level = AdvisoryLevel.WATCH,
        ),
    )

    val resources = listOf(
        ReliefResource(
            id = "res-1",
            name = "Central Civic Relief Shelter",
            category = ReliefCategory.SHELTER,
            location = "120 Harbor Ave, Zone A",
            distanceKm = "1.2 km",
            availability = ResourceAvailability.OPEN,
            capacityNote = "84 beds available",
            contactNumber = "1070",
        ),
        ReliefResource(
            id = "res-2",
            name = "City General Mobile Clinic",
            category = ReliefCategory.MEDICAL,
            location = "Park Square, Sector 2",
            distanceKm = "1.8 km",
            availability = ResourceAvailability.OPEN,
            capacityNote = "First aid, triage & prescriptions",
            contactNumber = "108",
        ),
        ReliefResource(
            id = "res-3",
            name = "Community Food & Water Hub",
            category = ReliefCategory.FOOD_WATER,
            location = "St. Mary Hall, Main Rd",
            distanceKm = "2.4 km",
            availability = ResourceAvailability.OPEN,
            capacityNote = "Dry rations & clean water kits",
            contactNumber = "1078",
        ),
        ReliefResource(
            id = "res-4",
            name = "Westside High School Shelter",
            category = ReliefCategory.SHELTER,
            location = "45 Westridge Blvd",
            distanceKm = "3.6 km",
            availability = ResourceAvailability.LIMITED,
            capacityNote = "12 family spaces left",
            contactNumber = "1070",
        ),
        ReliefResource(
            id = "res-5",
            name = "Riverfront Rescue Dispatch",
            category = ReliefCategory.RESCUE,
            location = "Dock Gate 3, North Canal",
            distanceKm = "4.1 km",
            availability = ResourceAvailability.OPEN,
            capacityNote = "Boat & rapid-response team on call",
            contactNumber = "112",
        ),
        ReliefResource(
            id = "res-6",
            name = "District Pediatric Aid Point",
            category = ReliefCategory.MEDICAL,
            location = "88 Lakeview Rd",
            distanceKm = "4.9 km",
            availability = ResourceAvailability.LIMITED,
            capacityNote = "Infant care & emergency oxygen",
            contactNumber = "108",
        ),
    )

    val initialRequests = listOf(
        ReliefRequest(
            id = "REQ-1042",
            title = "Clean drinking water for 4 families",
            category = ReliefCategory.FOOD_WATER,
            location = "Block C, Riverside Colony",
            urgency = UrgencyLevel.HIGH,
            details = "Road access is partially submerged; requesting bottled water crates.",
            status = RequestStatus.DISPATCHED,
            timestamp = "Today, 11:20 AM",
        ),
        ReliefRequest(
            id = "REQ-1039",
            title = "First-aid kit & insulin cold pack",
            category = ReliefCategory.MEDICAL,
            location = "14 Maple Street, Apt 3B",
            urgency = UrgencyLevel.CRITICAL,
            details = "Power outage since morning; elderly resident needs medical cooling pack.",
            status = RequestStatus.IN_PROGRESS,
            timestamp = "Today, 09:45 AM",
        ),
        ReliefRequest(
            id = "REQ-1028",
            title = "Temporary shelter bedding",
            category = ReliefCategory.SHELTER,
            location = "Central Civic Shelter",
            urgency = UrgencyLevel.STANDARD,
            details = "2 extra blankets and mats received by relief desk.",
            status = RequestStatus.RESOLVED,
            timestamp = "Yesterday, 06:10 PM",
        ),
    )

    val emergencyContacts = listOf(
        EmergencyContact("ec-1", "National Emergency", "112", "All-in-one life-safety emergency line"),
        EmergencyContact("ec-2", "Disaster Management", "1078", "Flood, cyclone & evacuation coordination"),
        EmergencyContact("ec-3", "Ambulance & Medical", "108", "Emergency medical transport & triage"),
        EmergencyContact("ec-4", "Fire & Rescue", "101", "Fire response & trapped-person rescue"),
        EmergencyContact("ec-5", "Police Control Room", "100", "Law enforcement & road-safety support"),
        EmergencyContact("ec-6", "Relief Helpline", "1070", "Shelter status & supply inquiries"),
    )

    val safetyChecklist = listOf(
        ChecklistItem("chk-1", "Emergency Kit", "3 days of clean drinking water & dry food"),
        ChecklistItem("chk-2", "Emergency Kit", "Flashlight, spare batteries & power bank"),
        ChecklistItem("chk-3", "Emergency Kit", "First-aid kit & essential prescriptions"),
        ChecklistItem("chk-4", "Family Plan", "Store important IDs in a waterproof pouch"),
        ChecklistItem("chk-5", "Family Plan", "Confirm nearest open shelter & meeting point"),
        ChecklistItem("chk-6", "Safety", "Keep phone charged and alerts enabled"),
    )

    val preparednessResources = listOf(
        PreparednessResource(
            id = "prep-1",
            title = "72-Hour Emergency Kit",
            category = "Supplies",
            readTime = "3 min read",
            summary = "Core essentials every household should pack before an evacuation.",
            actionSteps = listOf(
                "Pack at least 3 liters of drinking water per person per day.",
                "Include ready-to-eat dry food, energy bars, and a manual opener.",
                "Store a flashlight, spare batteries, power bank, and basic first-aid kit.",
                "Add a 7-day supply of essential prescriptions and hygiene items.",
            ),
        ),
        PreparednessResource(
            id = "prep-2",
            title = "Flood & Heavy Rain Safety",
            category = "Prevention",
            readTime = "2 min read",
            summary = "Practical steps to stay safe during waterlogging and flash-flood watches.",
            actionSteps = listOf(
                "Never walk, swim, or drive through flooded streets or underpasses.",
                "Move electronics, medicines, and important documents to upper shelves.",
                "Turn off main electrical breakers if water enters ground-floor rooms.",
                "Follow official advisories and head to higher ground early.",
            ),
        ),
        PreparednessResource(
            id = "prep-3",
            title = "Family Evacuation Plan",
            category = "Preparedness",
            readTime = "3 min read",
            summary = "Coordinate safe meeting points and emergency communication ahead of time.",
            actionSteps = listOf(
                "Choose one nearby meeting point and one outside the affected neighborhood.",
                "Save emergency numbers (112, 1078, 108) on paper in your bag.",
                "Keep photocopies of IDs and medical records in a waterproof pouch.",
                "Check in with neighbors who are elderly or need mobility assistance.",
            ),
        ),
        PreparednessResource(
            id = "prep-4",
            title = "Shelter Check-In Guide",
            category = "Relief",
            readTime = "2 min read",
            summary = "What to bring and expect when arriving at a community relief shelter.",
            actionSteps = listOf(
                "Confirm open bed status on Needora Resources before traveling.",
                "Carry basic clothing, personal medicines, and baby/elder care items.",
                "Register your family headcount at the shelter intake desk.",
                "Submit special medical or dietary needs as a High/Critical request.",
            ),
        ),
    )
}
