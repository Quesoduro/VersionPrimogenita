package com.example.data.cloud

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val trade: String = "",
    val phone: String = "",
    val bio: String = "",
    val exchangeRate: Double = 54.80,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudBusiness(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val category: String = "TIENDA",
    val sector: String = "Centro",
    val address: String = "",
    val lat: Double = 10.4539,
    val lng: Double = -64.1825,
    val hoursSummary: String = "",
    val weeklyHours: String = "",
    val openNow: Boolean = true,
    val onDuty: Boolean = false,
    val whatsapp: String = "",
    val phone: String = "",
    val paymentMethods: String = "Pago Móvil,Efectivo",
    val pagoMovilData: String? = null,
    val catalogPreview: String? = null,
    val description: String = "",
    val photoUrl: String? = null,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudSectorSchedule(
    @DocumentId val id: String = "",
    val sectorName: String = "",
    val waterStatus: String = "SIN_REPORTE",
    val waterNote: String = "",
    val powerStatus: String = "SIN_REPORTE",
    val powerNote: String = "",
    val gasNote: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudFavorite(
    @DocumentId val id: String = "",
    val itemId: String = "",
    val itemType: String = "BUSINESS",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudLikedPost(
    @DocumentId val id: String = "",
    val postId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudJobApplication(
    @DocumentId val id: String = "",
    val jobId: String = "",
    val jobTitle: String = "",
    val companyName: String = "",
    val applicantName: String = "",
    val applicantPhone: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudCommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val postType: String = "RECOMENDACION",
    val sector: String = "Centro",
    val title: String = "",
    val body: String = "",
    val visibility: String = "PUBLIC",
    val eventDate: String? = null,
    val photoDataUrl: String? = null,
    val authorPhotoDataUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudBusinessReview(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val businessId: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudClassifiedAd(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val category: String = "VENTA",
    val title: String = "",
    val description: String = "",
    val priceRef: String = "",
    val sector: String = "Centro",
    val whatsapp: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudNewsReaction(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val newsId: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudNewsComment(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val newsId: String = "",
    val comment: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudCommunityReaction(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val postId: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)
