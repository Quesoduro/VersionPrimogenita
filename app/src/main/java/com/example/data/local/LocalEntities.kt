package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "businesses")
data class BusinessEntity(
    @PrimaryKey val id: String,
    val ownerId: String = "seed",
    val name: String,
    val category: String, // FARMACIA, COMIDA, REPUESTOS, SERVICIOS, BANCO, TURISMO, PLAYA, TIENDA
    val sector: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    val hoursSummary: String,
    val weeklyHours: String,
    val openNow: Boolean,
    val onDuty: Boolean,
    val whatsapp: String,
    val phone: String,
    val paymentMethods: String,
    val pagoMovilData: String,
    val catalogPreview: String, // "Item::$Price||Item::$Price"
    val description: String,
    val rating: Float,
    val reviewCount: Int,
    val featured: Boolean,
    val favorite: Boolean,
    val imageKey: String, // fallback local drawable key: "hero", "beach", "historic", ""
    val photoUrl: String = "" // live Wikimedia Commons HTTPS photo or local Photo Picker URI
)

@Entity(tableName = "news_items")
data class NewsEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val body: String,
    val category: String, // SERVICIOS, TRAFICO, CULTURA, DEPORTES, COMUNIDAD
    val sector: String,
    val timeLabel: String,
    val urgent: Boolean,
    val imageKey: String,
    val sortOrder: Int,
    val source: String = "Redacción Cumaná",
    val linkUrl: String = "",
    val videoUrl: String = "",
    val imageUrl: String = "",
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val liked: Boolean = false
)

@Entity(tableName = "job_postings")
data class JobEntity(
    @PrimaryKey val id: String,
    val title: String,
    val company: String,
    val sector: String,
    val neighborhood: String,
    val modality: String,
    val salaryRef: String,
    val description: String,
    val requirements: String,
    val whatsapp: String,
    val featured: Boolean,
    val applied: Boolean,
    val sortOrder: Int,
    val sourcePortal: String = "Local",
    val applyUrl: String = "",
    val publishedLabel: String = "Activa",
    val isWebListing: Boolean = false
)

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val postType: String,
    val sector: String,
    val title: String,
    val body: String,
    val timeLabel: String,
    val likesCount: Int,
    val commentsCount: Int,
    val liked: Boolean,
    val eventDate: String,
    val interested: Boolean,
    val photoUri: String,
    val imageKey: String,
    val synced: Boolean,
    val createdAtMillis: Long,
    val photoDataUrl: String = "",
    val authorPhotoDataUrl: String = ""
)

@Entity(tableName = "emergency_contacts")
data class EmergencyEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val sector: String,
    val address: String,
    val phone: String,
    val schedule: String
)

@Entity(tableName = "transit_routes")
data class TransitRouteEntity(
    @PrimaryKey val id: String,
    val code: String,
    val name: String,
    val colorHex: String,
    val stops: String,
    val schedule: String,
    val fareRef: String,
    val frequency: String
)

@Entity(tableName = "classified_ads")
data class ClassifiedEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val ownerName: String,
    val category: String,
    val title: String,
    val description: String,
    val priceRef: String,
    val sector: String,
    val whatsapp: String,
    val synced: Boolean,
    val createdAtMillis: Long
)

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val id: Int = 1,
    val tempC: Double,
    val feelsLikeC: Double,
    val humidityPct: Int,
    val windKmh: Double,
    val uvIndex: Double,
    val rainChancePct: Int,
    val maxTempC: Double,
    val minTempC: Double,
    val conditionLabel: String,
    val waveHeightM: Double,
    val seaTempC: Double,
    val seaConditionLabel: String,
    val updatedLabel: String
)

@Entity(tableName = "beach_guide")
data class BeachGuideEntity(
    @PrimaryKey val id: String,
    val name: String,
    val zone: String, // Cumaná / Parque Nacional Mochima
    val accessInfo: String,
    val boatSchedule: String,
    val description: String,
    val lat: Double,
    val lng: Double,
    val imageKey: String,
    val photoUrl: String = ""
)

@Entity(tableName = "sector_schedules")
data class SectorScheduleEntity(
    @PrimaryKey val sectorId: String,
    val sectorName: String,
    val waterStatus: String, // ACTIVO, PARCIAL, CORTE, SIN_REPORTE
    val waterNote: String,
    val powerStatus: String,
    val powerNote: String,
    val gasNote: String,
    val reporterName: String,
    val updatedLabel: String
)

@Entity(tableName = "user_profile_local")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String,
    val trade: String,
    val phone: String,
    val bio: String,
    val exchangeRate: Double,
    val euroRate: Double,
    val alertsServicios: Boolean,
    val alertsTrafico: Boolean,
    val alertsCultura: Boolean,
    val alertsComunidad: Boolean,
    val lastSyncLabel: String
)
