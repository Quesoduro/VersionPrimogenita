package com.example.data.cloud

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudPriceReport(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val category: String = "ABASTOS",
    val productName: String = "",
    val storeName: String = "",
    val sector: String = "Centro",
    val priceUsd: Double = 0.0,
    val priceBs: Double = 0.0,
    val note: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudTransitReport(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val routeName: String = "",
    val routeType: String = "BUSETA",
    val reportType: String = "DISPONIBLE",
    val fareBs: Double = 0.0,
    val note: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudStationReport(
    @DocumentId val id: String = "",
    val stationName: String = "",
    val stationType: String = "GASOLINA",
    val sector: String = "Centro",
    val lat: Double = 10.4600,
    val lng: Double = -64.1850,
    val status: String = "SIN_COLA",
    val note: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudCulturalEvent(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val category: String = "CULTURA",
    val title: String = "",
    val venue: String = "",
    val sector: String = "Centro",
    val eventDateText: String = "",
    val eventMillis: Long = 0L,
    val description: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudBusinessPromotion(
    @DocumentId val id: String = "",
    val businessId: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val title: String = "",
    val description: String = "",
    val priceRef: String = "",
    val photoDataUrl: String? = null,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudChatThread(
    @DocumentId val id: String = "",
    val participants: List<String> = emptyList(),
    val ownerName: String = "",
    val peerName: String = "",
    val contextType: String = "CLASSIFIED",
    val contextId: String = "",
    val contextTitle: String = "",
    val lastMessage: String = "",
    val lastSenderId: String = "",
    val offerAmount: String? = null,
    val lastReadBy: Map<String, Timestamp>? = null,
    val typingBy: Map<String, Timestamp>? = null,
    val archivedBy: List<String>? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val offerAmount: String? = null,
    val photoDataUrl: String? = null,
    val audioDataUrl: String? = null,
    val audioDurationSec: Int? = null,
    val pinLat: Double? = null,
    val pinLng: Double? = null,
    val pinLabel: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudModerationReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val targetType: String = "COMMUNITY_POST",
    val targetId: String = "",
    val targetLabel: String = "",
    val reason: String = "INFO_FALSA",
    val details: String = "",
    val status: String = "OPEN",
    val resolutionNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudTourProgress(
    @DocumentId val id: String = "",
    val spotId: String = "",
    val visited: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class InAppAlertItem(
    val id: String,
    val sector: String,
    val topic: String,
    val title: String,
    val body: String,
    val timestampMillis: Long
)

@Keep
@IgnoreExtraProperties
data class CloudPublicProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val displayName: String = "",
    val photoDataUrl: String? = null,
    val occupation: String = "",
    val bio: String = "",
    val badge: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudMarketListing(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoDataUrl: String? = null,
    val type: String = "PRODUCT",
    val title: String = "",
    val description: String = "",
    val priceUsd: Double = 0.0,
    val zone: String = "Centro",
    val whatsapp: String? = null,
    val photoDataUrl: String? = null,
    val photoUrls: List<String>? = null,
    val acceptsSwap: Boolean = false,
    val status: String = "ACTIVE",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudCommunityComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoDataUrl: String? = null,
    val replyToCommentId: String? = null,
    val replyToAuthor: String? = null,
    val replyToAuthorUid: String? = null,
    val replyToText: String? = null,
    val text: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudCommentReaction(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val commentId: String = "",
    val postId: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudGlobalChatMessage(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoDataUrl: String? = null,
    val authorBadge: String? = null,
    val replyToId: String? = null,
    val replyToAuthor: String? = null,
    val replyToText: String? = null,
    val mentions: List<String>? = null,
    val sector: String? = null,
    val photoDataUrl: String? = null,
    val reactions: Map<String, List<String>>? = null,
    val pinned: Boolean = false,
    val text: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudMarketRating(
    @DocumentId val id: String = "",
    val chatId: String = "",
    val listingId: String = "",
    val raterUid: String = "",
    val targetUid: String = "",
    val raterName: String = "",
    val rating: Int = 5,
    val comment: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudServiceHistory(
    @DocumentId val id: String = "",
    val sectorId: String = "",
    val sectorName: String = "",
    val serviceType: String = "AGUA",
    val status: String = "ACTIVO",
    val dayKey: String = "",
    val note: String? = null,
    val authorUid: String = "",
    val authorName: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudBoatReport(
    @DocumentId val id: String = "",
    val routeName: String = "",
    val boatOrOperator: String = "",
    val departureText: String = "",
    val status: String = "SALIENDO",
    val fareRef: String? = null,
    val note: String? = null,
    val authorUid: String = "",
    val authorName: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudTechnicianAvailability(
    @DocumentId val id: String = "",
    val uid: String = "",
    val displayName: String = "",
    val tradeCategory: String = "TECNICO",
    val zone: String = "Centro",
    val whatsapp: String = "",
    val note: String? = null,
    val photoDataUrl: String? = null,
    val availableNow: Boolean = false,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudLostAndFound(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoDataUrl: String? = null,
    val category: String = "MASCOTA",
    val title: String = "",
    val description: String = "",
    val zone: String = "Centro",
    val contactWa: String? = null,
    val photoDataUrl: String? = null,
    val status: String = "ACTIVO",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudTrafficAlert(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val alertType: String = "LLUVIA",
    val severity: String = "MODERADA",
    val sector: String = "Centro",
    val description: String = "",
    val lat: Double = 10.4600,
    val lng: Double = -64.1850,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudCommunityPoll(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val question: String = "",
    val sector: String = "Centro",
    val options: List<String> = emptyList(),
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudPollVote(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val pollId: String = "",
    val optionIndex: Int = 0,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ActivityFeedItem(
    val id: String,
    val type: String, // POST_LIKE, POST_COMMENT, COMMENT_REPLY, COMMENT_LIKE, GLOBAL_MENTION
    val actorUid: String,
    val actorName: String,
    val actorPhotoDataUrl: String? = null,
    val title: String,
    val subtitle: String,
    val timestampMillis: Long,
    val postId: String? = null,
    val isMention: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class CloudMedicineReport(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val medicineName: String = "",
    val pharmacyName: String = "",
    val sector: String = "Centro",
    val priceUsd: Double = 0.0,
    val priceBs: Double = 0.0,
    val stockStatus: String = "DISPONIBLE",
    val note: String? = null,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudBeachReport(
    @DocumentId val id: String = "",
    val beachId: String = "",
    val beachName: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val cleanlinessRating: Int = 4,
    val parkingInfo: String = "",
    val toldoPriceUsd: Double = 0.0,
    val lunchPriceUsd: Double = 0.0,
    val note: String? = null,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class ContributorRankEntry(
    val uid: String,
    val displayName: String,
    val photoDataUrl: String?,
    val badge: String,
    val score: Int,
    val levelTitle: String,
    val breakdown: String
)

@Keep
@IgnoreExtraProperties
data class CloudJobOffer(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoDataUrl: String? = null,
    val title: String = "",
    val company: String = "",
    val sector: String = "Comercio",
    val municipality: String = "Cumaná",
    val modality: String = "Presencial",
    val salaryRef: String = "",
    val description: String = "",
    val requirements: String = "",
    val whatsapp: String? = null,
    val status: String = "ACTIVA", // ACTIVA, CERRADA
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
