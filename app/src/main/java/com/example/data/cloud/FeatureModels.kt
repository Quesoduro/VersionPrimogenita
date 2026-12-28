package com.example.data.cloud

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

// #12 Crowd confirmations on outages, traffic, fuel & community posts
@Keep
@IgnoreExtraProperties
data class CloudConfirmation(
    @DocumentId val id: String = "",
    val targetType: String = "TRAFFIC_ALERT", // TRAFFIC_ALERT | COMMUNITY_POST | STATION_REPORT
    val targetId: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val visibility: String = "PUBLIC",
    val createdAt: Timestamp? = null
)

// #14 Condo / Consejo Comunal private groups with invite code
@Keep
@IgnoreExtraProperties
data class CloudNeighborhoodGroup(
    @DocumentId val id: String = "",
    val name: String = "",
    val sector: String = "",
    val description: String = "",
    val inviteCode: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val memberUids: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudNeighborhoodGroupMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val urgent: Boolean = false,
    val createdAt: Timestamp? = null
)

// #15 Emergency Panic Alert to trusted contacts & nearby neighbors
@Keep
@IgnoreExtraProperties
data class CloudPanicAlert(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val sector: String = "",
    val note: String = "",
    val lat: Double = 10.45397,
    val lng: Double = -64.18256,
    val active: Boolean = true,
    val visibility: String = "PUBLIC",
    val createdAt: Timestamp? = null
)

// #16 Animal Adoption Campaigns
@Keep
@IgnoreExtraProperties
data class CloudPetAdoption(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val petName: String = "",
    val species: String = "PERRO", // PERRO | GATO | OTRO
    val ageLabel: String = "",
    val sector: String = "",
    val vaccinesInfo: String = "",
    val shelterName: String = "",
    val whatsapp: String = "",
    val description: String = "",
    val photoDataUrl: String? = null,
    val status: String = "DISPONIBLE", // DISPONIBLE | ADOPTADO
    val visibility: String = "PUBLIC",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

// #17 Urgent Blood Donor Requests
@Keep
@IgnoreExtraProperties
data class CloudBloodRequest(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val bloodType: String = "O+", // O+, O-, A+, A-, B+, B-, AB+, AB-
    val patientName: String = "",
    val hospital: String = "HUAPA Cumaná",
    val unitsNeeded: Int = 2,
    val urgency: String = "URGENTE",
    val whatsapp: String = "",
    val note: String = "",
    val status: String = "ACTIVO", // ACTIVO | CUBIERTO
    val visibility: String = "PUBLIC",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

// #18 Urban Trash Truck Reports
@Keep
@IgnoreExtraProperties
data class CloudTrashReport(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val sector: String = "",
    val dayLabel: String = "",
    val status: String = "PASANDO_AHORA", // PASANDO_AHORA | PASO_HOY | RETRASADO
    val note: String = "",
    val visibility: String = "PUBLIC",
    val createdAt: Timestamp? = null
)

// #19 Neighborhood Gratitude Wall
@Keep
@IgnoreExtraProperties
data class CloudGratitudeEntry(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val recipientName: String = "",
    val sector: String = "",
    val category: String = "AYUDA", // TRASLADO | MEDICINA | HERRAMIENTA | AYUDA
    val message: String = "",
    val visibility: String = "PUBLIC",
    val createdAt: Timestamp? = null
)

// #23 Shared Shopping Lists
@Keep
@IgnoreExtraProperties
data class CloudShoppingList(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val title: String = "",
    val items: List<String> = emptyList(),
    val checkedItems: List<String> = emptyList(),
    val shareCode: String = "",
    val memberUids: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

// #26 Service & Clinic Appointments
@Keep
@IgnoreExtraProperties
data class CloudServiceBooking(
    @DocumentId val id: String = "",
    val businessId: String = "",
    val businessName: String = "",
    val providerUid: String = "",
    val clientUid: String = "",
    val clientName: String = "",
    val serviceName: String = "",
    val dateSlot: String = "",
    val status: String = "PENDIENTE", // PENDIENTE | CONFIRMADA | COMPLETADA | CANCELADA
    val note: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

// #27 Trade Repair Requests & Technician Quotes
@Keep
@IgnoreExtraProperties
data class CloudTradeRequest(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val category: String = "PLOMERIA",
    val title: String = "",
    val sector: String = "",
    val description: String = "",
    val status: String = "ABIERTA", // ABIERTA | ASIGNADA | CERRADA
    val visibility: String = "PUBLIC",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudTradeQuote(
    @DocumentId val id: String = "",
    val requestId: String = "",
    val requestAuthorUid: String = "",
    val technicianUid: String = "",
    val technicianName: String = "",
    val estimatedUsd: Double = 0.0,
    val note: String = "",
    val whatsapp: String = "",
    val visibility: String = "PUBLIC",
    val createdAt: Timestamp? = null
)

// #39 Mochima & San Luis Boat / Toldo Reservations
@Keep
@IgnoreExtraProperties
data class CloudTourBooking(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val targetName: String = "",
    val bookingType: String = "PASEO_LANCHA", // PASEO_LANCHA | TOLDO_PLAYA
    val dateText: String = "",
    val peopleCount: Int = 2,
    val whatsapp: String = "",
    val note: String = "",
    val status: String = "SOLICITADA", // SOLICITADA | CONFIRMADA | CANCELADA
    val visibility: String = "PUBLIC",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

// #47 Merchant / Employer Verification Requests
@Keep
@IgnoreExtraProperties
data class CloudVerificationRequest(
    @DocumentId val id: String = "",
    val applicantUid: String = "",
    val applicantName: String = "",
    val applicantEmail: String = "",
    val accountType: String = "COMERCIO", // COMERCIO | EMPLEADOR
    val businessId: String = "",
    val businessName: String = "",
    val documentRef: String = "",
    val whatsapp: String = "",
    val status: String = "PENDING", // PENDING | APPROVED | REJECTED
    val reviewNote: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

// Beta & Production App Release metadata for automatic/manual update checks
@Keep
@IgnoreExtraProperties
data class CloudAppRelease(
    @DocumentId val id: String = "",
    val latestVersionName: String = "0.1",
    val latestVersionCode: Int = 1,
    val minSupportedVersionCode: Int = 1,
    val downloadUrl: String = "",
    val releaseNotes: String = "",
    val mandatory: Boolean = false,
    val visibility: String = "PUBLIC",
    val updatedBy: String = "",
    val updatedAt: Timestamp? = null
)
