package com.example.data.cloud

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PrimogenitaCloudRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Inicia sesión con Google para sincronizar con la nube.")
        }
        return uid
    }

    private fun currentUidOrNull(): String? = auth.currentUser?.uid?.takeIf { it.isNotBlank() }

    private fun sanitizeId(raw: String): String {
        return raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "item_${System.currentTimeMillis()}" }
    }

    // --- Real-time Observation (Strictly gated when signed in) ---

    fun observeCommunityPosts(): Flow<List<CloudCommunityPost>> = flow {
        val uid = requireUserId()
        val path = "community_posts"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudCommunityPost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeReviews(): Flow<List<CloudBusinessReview>> = flow {
        val uid = requireUserId()
        val path = "business_reviews"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudBusinessReview::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeClassifieds(): Flow<List<CloudClassifiedAd>> = flow {
        val uid = requireUserId()
        val path = "classifieds"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudClassifiedAd::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBusinesses(): Flow<List<CloudBusiness>> = flow {
        val uid = requireUserId()
        val path = "businesses"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudBusiness::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSectorSchedules(): Flow<List<CloudSectorSchedule>> = flow {
        val uid = requireUserId()
        val path = "sector_schedules"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudSectorSchedule::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.sectorName }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeNewsReactions(): Flow<List<CloudNewsReaction>> = flow {
        val uid = requireUserId()
        val path = "news_reactions"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudNewsReaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeNewsComments(): Flow<List<CloudNewsComment>> = flow {
        val uid = requireUserId()
        val path = "news_comments"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudNewsComment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCommunityReactions(): Flow<List<CloudCommunityReaction>> = flow {
        val uid = requireUserId()
        val path = "community_reactions"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudCommunityReaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- Mutations returning Result<T> ---

    suspend fun saveUserProfile(
        displayName: String,
        trade: String,
        phone: String,
        bio: String,
        exchangeRate: Double
    ): Result<Unit> {
        var docPath = "users/${currentUidOrNull() ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(80).ifBlank { "Vecino Cumanés" }
            val cleanTrade = trade.trim().take(80)
            val cleanPhone = phone.trim().take(30)
            val cleanBio = bio.trim().take(500)
            val safeRate = exchangeRate.coerceIn(0.1, 99999.0)

            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "trade" to cleanTrade,
                        "phone" to cleanPhone,
                        "bio" to cleanBio,
                        "exchangeRate" to safeRate,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanName,
                        "trade" to cleanTrade,
                        "phone" to cleanPhone,
                        "bio" to cleanBio,
                        "exchangeRate" to safeRate,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setFavorite(itemId: String, itemType: String, favorite: Boolean): Result<Unit> {
        val safeItemId = sanitizeId(itemId)
        var docPath = "users/${currentUidOrNull() ?: "unauthenticated"}/favorites/$safeItemId"
        return try {
            val uid = requireUserId()
            val validType = if (itemType in listOf("BUSINESS", "JOB", "EVENT")) itemType else "BUSINESS"
            val docRef = db.collection("users").document(uid).collection("favorites").document(safeItemId)
            docPath = docRef.path
            if (favorite) {
                docRef.set(
                    mapOf(
                        "itemId" to safeItemId,
                        "itemType" to validType,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setLikedPost(postId: String, liked: Boolean): Result<Unit> {
        val safePostId = sanitizeId(postId)
        var docPath = "users/${currentUidOrNull() ?: "unauthenticated"}/liked_posts/$safePostId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("liked_posts").document(safePostId)
            docPath = docRef.path
            if (liked) {
                docRef.set(
                    mapOf(
                        "postId" to safePostId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitJobApplication(
        jobId: String,
        jobTitle: String,
        companyName: String,
        applicantName: String,
        applicantPhone: String,
        summary: String
    ): Result<Unit> {
        val safeJobId = sanitizeId(jobId)
        var docPath = "users/${currentUidOrNull() ?: "unauthenticated"}/applications/$safeJobId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("applications").document(safeJobId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "jobId" to safeJobId,
                    "jobTitle" to jobTitle.trim().take(120).ifBlank { "Postulación" },
                    "companyName" to companyName.trim().take(120).ifBlank { "Empresa local" },
                    "applicantName" to applicantName.trim().take(80).ifBlank { "Postulante" },
                    "applicantPhone" to applicantPhone.trim().take(30).ifBlank { "Sin teléfono" },
                    "summary" to summary.trim().take(500).ifBlank { "Interesado en la vacante en Cumaná." },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishCommunityPost(
        postId: String,
        authorName: String,
        postType: String,
        sector: String,
        title: String,
        body: String,
        eventDate: String?,
        photoDataUrl: String? = null,
        authorPhotoDataUrl: String? = null
    ): Result<Unit> {
        val safeId = sanitizeId(postId)
        var docPath = "community_posts/$safeId"
        return try {
            val uid = requireUserId()
            val validType = if (postType in listOf("RECOMENDACION", "PREGUNTA", "FOTO", "REPORTE", "EVENTO")) postType else "RECOMENDACION"
            val docRef = db.collection("community_posts").document(safeId)
            docPath = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "authorId" to uid,
                "authorName" to authorName.trim().take(80).ifBlank { "Vecino" },
                "postType" to validType,
                "sector" to sector.trim().take(60).ifBlank { "Centro" },
                "title" to title.trim().take(120),
                "body" to body.trim().take(1000),
                "visibility" to "PUBLIC",
                "eventDate" to eventDate?.trim()?.take(60)?.takeIf { it.isNotEmpty() },
                "photoDataUrl" to photoDataUrl?.takeIf { it.isNotBlank() && it.length <= 250_000 },
                "authorPhotoDataUrl" to authorPhotoDataUrl?.takeIf { it.isNotBlank() && it.length <= 250_000 },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishBusinessReview(
        businessId: String,
        authorName: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        val safeBizId = sanitizeId(businessId)
        val reviewId = "rev_${System.currentTimeMillis()}"
        var docPath = "business_reviews/$reviewId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("business_reviews").document(reviewId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to authorName.trim().take(80).ifBlank { "Usuario" },
                    "businessId" to safeBizId,
                    "rating" to rating.coerceIn(1, 5).toLong(),
                    "comment" to comment.trim().take(500),
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishClassifiedAd(
        adId: String,
        ownerName: String,
        category: String,
        title: String,
        description: String,
        priceRef: String,
        sector: String,
        whatsapp: String
    ): Result<Unit> {
        val safeId = sanitizeId(adId)
        var docPath = "classifieds/$safeId"
        return try {
            val uid = requireUserId()
            val validCat = if (category in listOf("VENTA", "TECNICO")) category else "VENTA"
            val docRef = db.collection("classifieds").document(safeId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "ownerId" to uid,
                    "ownerName" to ownerName.trim().take(80).ifBlank { "Vecino" },
                    "category" to validCat,
                    "title" to title.trim().take(120),
                    "description" to description.trim().take(600),
                    "priceRef" to priceRef.trim().take(40).ifBlank { "Consultar" },
                    "sector" to sector.trim().take(60).ifBlank { "Centro" },
                    "whatsapp" to whatsapp.trim().take(25),
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertBusiness(
        businessId: String,
        isNew: Boolean,
        name: String,
        category: String,
        sector: String,
        address: String,
        lat: Double,
        lng: Double,
        hoursSummary: String,
        weeklyHours: String,
        openNow: Boolean,
        onDuty: Boolean,
        whatsapp: String,
        phone: String,
        paymentMethods: String,
        pagoMovilData: String,
        catalogPreview: String,
        description: String,
        photoUrl: String?
    ): Result<Unit> {
        val safeId = sanitizeId(businessId)
        var docPath = "businesses/$safeId"
        return try {
            val uid = requireUserId()
            val allowedCats = listOf("FARMACIA", "COMIDA", "REPUESTOS", "SERVICIOS", "BANCO", "TURISMO", "PLAYA", "TIENDA")
            val validCat = if (category in allowedCats) category else "TIENDA"
            val docRef = db.collection("businesses").document(safeId)
            docPath = docRef.path
            val safeLat = lat.coerceIn(10.00, 10.82)
            val safeLng = lng.coerceIn(-64.58, -61.80)
            val baseFields = mutableMapOf<String, Any?>(
                "name" to name.trim().take(120),
                "category" to validCat,
                "sector" to sector.trim().take(60).ifBlank { "Centro" },
                "address" to address.trim().take(200),
                "lat" to safeLat,
                "lng" to safeLng,
                "hoursSummary" to hoursSummary.trim().take(100).ifBlank { "Abierto hoy" },
                "weeklyHours" to weeklyHours.trim().take(400).ifBlank { "Lun–Sáb: 8:00 a. m. – 6:00 p. m." },
                "openNow" to openNow,
                "onDuty" to onDuty,
                "whatsapp" to whatsapp.trim().take(25),
                "phone" to phone.trim().take(25),
                "paymentMethods" to paymentMethods.trim().take(150).ifBlank { "Pago Móvil,Efectivo" },
                "pagoMovilData" to pagoMovilData.trim().take(150).takeIf { it.isNotEmpty() },
                "catalogPreview" to catalogPreview.trim().take(1500).takeIf { it.isNotEmpty() },
                "description" to description.trim().take(600).ifBlank { "Comercio local de Cumaná." },
                "photoUrl" to photoUrl?.trim()?.take(500)?.takeIf { it.startsWith("https://") },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!isNew) {
                val snap = docRef.get().await()
                if (snap.exists() && snap.getString("ownerId") == uid) {
                    docRef.update(baseFields.filterValues { it != null }).await()
                    return Result.success(Unit)
                }
            }
            baseFields["ownerId"] = uid
            baseFields["visibility"] = "PUBLIC"
            baseFields["createdAt"] = FieldValue.serverTimestamp()
            docRef.set(baseFields.filterValues { it != null }).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBusiness(businessId: String): Result<Unit> {
        val safeId = sanitizeId(businessId)
        var docPath = "businesses/$safeId"
        return try {
            requireUserId()
            val docRef = db.collection("businesses").document(safeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSectorSchedule(
        sectorId: String,
        sectorName: String,
        waterStatus: String,
        waterNote: String,
        powerStatus: String,
        powerNote: String,
        gasNote: String,
        reporterName: String
    ): Result<Unit> {
        val safeId = sanitizeId(sectorId)
        var docPath = "sector_schedules/$safeId"
        return try {
            val uid = requireUserId()
            val allowed = listOf("ACTIVO", "PARCIAL", "CORTE", "SIN_REPORTE")
            val validWater = if (waterStatus in allowed) waterStatus else "SIN_REPORTE"
            val validPower = if (powerStatus in allowed) powerStatus else "SIN_REPORTE"
            val docRef = db.collection("sector_schedules").document(safeId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "waterStatus" to validWater,
                        "waterNote" to waterNote.trim().take(200),
                        "powerStatus" to validPower,
                        "powerNote" to powerNote.trim().take(200),
                        "gasNote" to gasNote.trim().take(200),
                        "reporterId" to uid,
                        "reporterName" to reporterName.trim().take(80).ifBlank { "Vecino" },
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "sectorName" to sectorName.trim().take(60).ifBlank { "Centro" },
                        "waterStatus" to validWater,
                        "waterNote" to waterNote.trim().take(200),
                        "powerStatus" to validPower,
                        "powerNote" to powerNote.trim().take(200),
                        "gasNote" to gasNote.trim().take(200),
                        "reporterId" to uid,
                        "reporterName" to reporterName.trim().take(80).ifBlank { "Vecino" },
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleNewsLike(newsId: String, liked: Boolean): Result<Unit> {
        val safeNewsId = sanitizeId(newsId)
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Inicia sesión con Google para dar like."))
        val reactionId = "${safeNewsId}_$uid"
        var docPath = "news_reactions/$reactionId"
        return try {
            val docRef = db.collection("news_reactions").document(reactionId)
            docPath = docRef.path
            if (liked) {
                docRef.set(
                    mapOf(
                        "authorId" to uid,
                        "newsId" to safeNewsId,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishNewsComment(
        newsId: String,
        authorName: String,
        comment: String
    ): Result<Unit> {
        val safeNewsId = sanitizeId(newsId)
        val commentId = "nc_${System.currentTimeMillis()}"
        var docPath = "news_comments/$commentId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("news_comments").document(commentId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to authorName.trim().take(80).ifBlank { "Vecino" },
                    "newsId" to safeNewsId,
                    "comment" to comment.trim().take(500),
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNewsComment(commentId: String): Result<Unit> {
        val safeId = sanitizeId(commentId)
        var docPath = "news_comments/$safeId"
        return try {
            requireUserId()
            val docRef = db.collection("news_comments").document(safeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleCommunityLike(postId: String, liked: Boolean): Result<Unit> {
        val safePostId = sanitizeId(postId)
        var docPath = "community_reactions/${safePostId}_${currentUidOrNull() ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val reactionId = "${safePostId}_$uid"
            val docRef = db.collection("community_reactions").document(reactionId)
            docPath = docRef.path
            if (liked) {
                docRef.set(
                    mapOf(
                        "authorId" to uid,
                        "postId" to safePostId,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityPost(postId: String): Result<Unit> {
        val safeId = sanitizeId(postId)
        var docPath = "community_posts/$safeId"
        return try {
            requireUserId()
            val docRef = db.collection("community_posts").document(safeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}


