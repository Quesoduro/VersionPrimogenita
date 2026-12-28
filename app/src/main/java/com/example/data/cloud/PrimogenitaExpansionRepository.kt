package com.example.data.cloud

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class PrimogenitaExpansionRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUid(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Inicia sesión con Google para continuar.")

    private fun safeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            .ifBlank { "id_${UUID.randomUUID().toString().take(8)}" }

    private fun isModeratorEmail(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals("jorgemiguelkhayami@gmail.com", ignoreCase = true)
    }

    // --- Real-time Public Flows ---

    fun observePriceReports(): Flow<List<CloudPriceReport>> = flow {
        requireUid()
        emitAll(
            db.collection("price_reports")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudPriceReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeTransitReports(): Flow<List<CloudTransitReport>> = flow {
        requireUid()
        emitAll(
            db.collection("transit_reports")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudTransitReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeStationReports(): Flow<List<CloudStationReport>> = flow {
        requireUid()
        emitAll(
            db.collection("station_reports")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudStationReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeCulturalEvents(): Flow<List<CloudCulturalEvent>> = flow {
        requireUid()
        emitAll(
            db.collection("cultural_events")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudCulturalEvent::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.eventMillis }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeBusinessPromotions(): Flow<List<CloudBusinessPromotion>> = flow {
        requireUid()
        emitAll(
            db.collection("business_promotions")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudBusinessPromotion::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeVerifiedBusinessIds(): Flow<Set<String>> = flow {
        requireUid()
        emitAll(
            db.collection("businesses")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.documents
                        .filter { it.getBoolean("verified") == true }
                        .map { it.id }
                        .toSet()
                }
                .catch { emit(emptySet()) }
        )
    }

    // --- Real-time Private / Scoped Flows ---

    fun observeMyChats(): Flow<List<CloudChatThread>> = flow {
        val uid = requireUid()
        emitAll(
            db.collection("chats")
                .whereArrayContains("participants", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudChatThread::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeChatMessages(chatId: String): Flow<List<CloudChatMessage>> = flow {
        requireUid()
        emitAll(
            db.collection("chats")
                .document(safeId(chatId))
                .collection("messages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeModerationReports(): Flow<List<CloudModerationReport>> = flow {
        val uid = requireUid()
        val query = if (isModeratorEmail()) {
            db.collection("moderation_reports")
        } else {
            db.collection("moderation_reports").whereEqualTo("reporterId", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudModerationReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeTourProgress(): Flow<Set<String>> = flow {
        val uid = requireUid()
        emitAll(
            db.collection("users")
                .document(uid)
                .collection("tour_progress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudTourProgress::class.java)
                        .filter { it.visited }
                        .map { it.spotId }
                        .toSet()
                }
                .catch { emit(emptySet()) }
        )
    }

    fun observeAlertPreferences(): Flow<Triple<List<String>, List<String>, Set<String>>> = flow {
        val uid = requireUid()
        emitAll(
            db.collection("users").document(uid).snapshots().map { doc ->
                @Suppress("UNCHECKED_CAST")
                val sectors = (doc.get("subscribedSectors") as? List<String>).orEmpty()
                @Suppress("UNCHECKED_CAST")
                val topics = (doc.get("alertTopics") as? List<String>).orEmpty()
                @Suppress("UNCHECKED_CAST")
                val savedEvents = (doc.get("savedEventIds") as? List<String>).orEmpty().toSet()
                Triple(sectors, topics, savedEvents)
            }.catch { emit(Triple(emptyList(), emptyList(), emptySet())) }
        )
    }

    // --- Writes ---

    suspend fun saveAlertPreferences(sectors: List<String>, topics: List<String>): Result<Unit> =
        runCatching {
            val uid = requireUid()
            val name = auth.currentUser?.displayName?.take(80)?.ifBlank { "Vecino" } ?: "Vecino"
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "subscribedSectors" to sectors.take(25),
                        "alertTopics" to topics.take(10),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to name,
                        "subscribedSectors" to sectors.take(25),
                        "alertTopics" to topics.take(10),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

    suspend fun toggleSavedEventId(eventId: String, currentIds: Set<String>): Result<Set<String>> =
        runCatching {
            val uid = requireUid()
            val name = auth.currentUser?.displayName?.take(80)?.ifBlank { "Vecino" } ?: "Vecino"
            val next = currentIds.toMutableSet().apply {
                if (!add(eventId)) remove(eventId)
            }.take(100).toSet()
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "savedEventIds" to next.toList(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to name,
                        "savedEventIds" to next.toList(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            next
        }

    suspend fun publishPriceReport(
        category: String,
        productName: String,
        storeName: String,
        sector: String,
        priceUsd: Double,
        priceBs: Double,
        note: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val name = auth.currentUser?.displayName?.take(80)?.ifBlank { "Vecino" } ?: "Vecino"
        val id = "pr_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        db.collection("price_reports").document(id).set(
            mapOf(
                "authorId" to uid,
                "authorName" to name,
                "category" to category,
                "productName" to productName.trim().take(100),
                "storeName" to storeName.trim().take(100),
                "sector" to sector.trim().take(60),
                "priceUsd" to priceUsd.coerceIn(0.0, 100000.0),
                "priceBs" to priceBs.coerceIn(0.0, 100000000.0),
                "note" to note.trim().take(200),
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deletePriceReport(id: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("price_reports").document(safeId(id)).delete().await()
    }

    suspend fun publishTransitReport(
        routeName: String,
        routeType: String,
        reportType: String,
        fareBs: Double,
        note: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val name = auth.currentUser?.displayName?.take(80)?.ifBlank { "Vecino" } ?: "Vecino"
        val id = "tr_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        db.collection("transit_reports").document(id).set(
            mapOf(
                "authorId" to uid,
                "authorName" to name,
                "routeName" to routeName.trim().take(100),
                "routeType" to routeType,
                "reportType" to reportType,
                "fareBs" to fareBs.coerceIn(0.0, 1000000.0),
                "note" to note.trim().take(250),
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun upsertStationReport(
        stationId: String,
        stationName: String,
        stationType: String,
        sector: String,
        lat: Double,
        lng: Double,
        status: String,
        note: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val name = auth.currentUser?.displayName?.take(80)?.ifBlank { "Vecino" } ?: "Vecino"
        val docRef = db.collection("station_reports").document(safeId(stationId))
        val snap = docRef.get().await()
        if (snap.exists()) {
            docRef.update(
                mapOf(
                    "status" to status,
                    "note" to note.trim().take(250),
                    "reporterId" to uid,
                    "reporterName" to name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            docRef.set(
                mapOf(
                    "stationName" to stationName.trim().take(100),
                    "stationType" to stationType,
                    "sector" to sector.trim().take(60),
                    "lat" to lat.coerceIn(10.00, 10.82),
                    "lng" to lng.coerceIn(-64.58, -61.80),
                    "status" to status,
                    "note" to note.trim().take(250),
                    "reporterId" to uid,
                    "reporterName" to name,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun publishCulturalEvent(
        category: String,
        title: String,
        venue: String,
        sector: String,
        eventDateText: String,
        eventMillis: Long,
        description: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val name = auth.currentUser?.displayName?.take(80)?.ifBlank { "Vecino" } ?: "Vecino"
        val id = "ev_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        db.collection("cultural_events").document(id).set(
            mapOf(
                "authorId" to uid,
                "authorName" to name,
                "category" to category,
                "title" to title.trim().take(120),
                "venue" to venue.trim().take(120),
                "sector" to sector.trim().take(60),
                "eventDateText" to eventDateText.trim().take(80),
                "eventMillis" to eventMillis.coerceAtLeast(1L),
                "description" to description.trim().take(600),
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteCulturalEvent(eventId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("cultural_events").document(safeId(eventId)).delete().await()
    }

    suspend fun publishBusinessPromo(
        businessId: String,
        title: String,
        description: String,
        priceRef: String,
        photoDataUrl: String?
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val name = auth.currentUser?.displayName?.take(80)?.ifBlank { "Comercio" } ?: "Comercio"
        val id = "promo_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val data = mutableMapOf<String, Any>(
            "businessId" to safeId(businessId),
            "ownerId" to uid,
            "ownerName" to name,
            "title" to title.trim().take(100),
            "description" to description.trim().take(400),
            "priceRef" to priceRef.trim().take(40),
            "visibility" to "PUBLIC",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!photoDataUrl.isNullOrBlank() && photoDataUrl.length <= 250_000) {
            data["photoDataUrl"] = photoDataUrl
        }
        db.collection("business_promotions").document(id).set(data).await()
    }

    suspend fun deleteBusinessPromo(promoId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("business_promotions").document(safeId(promoId)).delete().await()
    }

    suspend fun openOrCreateChat(
        peerUserId: String,
        peerName: String,
        contextType: String,
        contextId: String,
        contextTitle: String,
        initialMessage: String,
        offerAmount: String?
    ): Result<CloudChatThread> = runCatching {
        val myUid = requireUid()
        val myName = auth.currentUser?.displayName?.take(80)?.ifBlank { "Vecino" } ?: "Vecino"
        val cleanPeerId = peerUserId.ifBlank { throw IllegalArgumentException("Destinatario no disponible") }
        if (cleanPeerId == myUid) {
            throw IllegalArgumentException("Esta publicación pertenece a tu propia cuenta.")
        }
        val sorted = listOf(myUid, cleanPeerId).sorted()
        val chatId = safeId("${sorted[0].take(16)}_${sorted[1].take(16)}_${contextId.take(24)}")
        val docRef = db.collection("chats").document(chatId)
        val snap = docRef.get().await()
        val safeContextTitle = contextTitle.trim().take(120).ifBlank { "Chat privado" }
        val msgText = initialMessage.trim().take(400).ifBlank { "Hola, me interesa: $safeContextTitle" }

        if (!snap.exists()) {
            val threadData = mutableMapOf<String, Any>(
                "participants" to sorted,
                "ownerName" to peerName.trim().take(80).ifBlank { "Vecino" },
                "peerName" to myName,
                "contextType" to contextType,
                "contextId" to safeId(contextId),
                "contextTitle" to safeContextTitle,
                "lastMessage" to msgText,
                "lastSenderId" to myUid,
                "lastReadBy" to mapOf(myUid to FieldValue.serverTimestamp()),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!offerAmount.isNullOrBlank()) {
                threadData["offerAmount"] = offerAmount.trim().take(40)
            }
            docRef.set(threadData).await()
        } else if (initialMessage.isNotBlank()) {
            val updateData = mutableMapOf<String, Any>(
                "lastMessage" to msgText,
                "lastSenderId" to myUid,
                "lastReadBy.$myUid" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!offerAmount.isNullOrBlank()) {
                updateData["offerAmount"] = offerAmount.trim().take(40)
            }
            docRef.update(updateData).await()
        }

        if (initialMessage.isNotBlank() || !snap.exists()) {
            val msgId = "msg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val msgData = mutableMapOf<String, Any>(
                "senderId" to myUid,
                "senderName" to myName,
                "text" to msgText,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (!offerAmount.isNullOrBlank()) {
                msgData["offerAmount"] = offerAmount.trim().take(40)
            }
            docRef.collection("messages").document(msgId).set(msgData).await()
        }

        val fresh = docRef.get().await()
        fresh.toObject(CloudChatThread::class.java) ?: CloudChatThread(
            id = chatId,
            participants = sorted,
            ownerName = peerName,
            peerName = myName,
            contextType = contextType,
            contextId = safeId(contextId),
            contextTitle = contextTitle,
            lastMessage = msgText,
            lastSenderId = myUid,
            offerAmount = offerAmount
        )
    }

    suspend fun sendChatMessage(
        chatId: String,
        text: String,
        offerAmount: String?,
        photoDataUrl: String? = null,
        audioDataUrl: String? = null,
        audioDurationSec: Int? = null,
        pinLat: Double? = null,
        pinLng: Double? = null,
        pinLabel: String? = null
    ): Result<Unit> = runCatching {
        val myUid = requireUid()
        val myName = auth.currentUser?.displayName?.take(80)?.ifBlank { "Vecino" } ?: "Vecino"
        val cleanText = text.trim().take(800)
        val hasPhoto = !photoDataUrl.isNullOrBlank() && photoDataUrl.length <= 250_000
        val hasAudio = !audioDataUrl.isNullOrBlank() && audioDataUrl.length <= 250_000
        val hasPin = pinLat != null && pinLng != null
        if (!photoDataUrl.isNullOrBlank() && !hasPhoto) {
            throw IllegalArgumentException("La imagen excede el límite permitido para el chat")
        }
        if (cleanText.isBlank() && !hasPhoto && !hasAudio && !hasPin) return@runCatching
        val preview = when {
            cleanText.isNotBlank() -> cleanText
            hasPin -> "📍 Ubicación: ${pinLabel?.ifBlank { null } ?: "Punto de entrega"}"
            hasAudio -> "Nota de voz (${audioDurationSec ?: 1}s)"
            hasPhoto -> "Foto"
            else -> ""
        }
        val ref = db.collection("chats").document(safeId(chatId))
        val msgId = "msg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val msgData = mutableMapOf<String, Any>(
            "senderId" to myUid,
            "senderName" to myName,
            "text" to cleanText,
            "createdAt" to FieldValue.serverTimestamp()
        )
        val threadUpdate = mutableMapOf<String, Any>(
            "lastMessage" to preview.take(400),
            "lastSenderId" to myUid,
            "lastReadBy.$myUid" to FieldValue.serverTimestamp(),
            "typingBy.$myUid" to Timestamp(0L, 0),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!offerAmount.isNullOrBlank()) {
            msgData["offerAmount"] = offerAmount.trim().take(40)
            threadUpdate["offerAmount"] = offerAmount.trim().take(40)
        }
        if (hasPhoto) {
            msgData["photoDataUrl"] = photoDataUrl!!
        }
        if (hasAudio) {
            msgData["audioDataUrl"] = audioDataUrl!!
            msgData["audioDurationSec"] = (audioDurationSec ?: 1).coerceIn(0, 30)
        }
        if (hasPin) {
            msgData["pinLat"] = pinLat!!.coerceIn(10.00, 10.82)
            msgData["pinLng"] = pinLng!!.coerceIn(-64.58, -61.80)
            msgData["pinLabel"] = (pinLabel ?: "Punto en Sucre").trim().take(80)
        }
        ref.collection("messages").document(msgId).set(msgData).await()
        ref.update(threadUpdate).await()
    }

    suspend fun setChatArchived(chatId: String, archived: Boolean): Result<Unit> = runCatching {
        val myUid = requireUid()
        val op = if (archived) FieldValue.arrayUnion(myUid) else FieldValue.arrayRemove(myUid)
        db.collection("chats").document(safeId(chatId))
            .update("archivedBy", op)
            .await()
    }

    suspend fun markChatRead(chatId: String): Result<Unit> = runCatching {
        val myUid = requireUid()
        db.collection("chats").document(safeId(chatId))
            .update("lastReadBy.$myUid", FieldValue.serverTimestamp())
            .await()
    }

    suspend fun setChatTyping(chatId: String, typing: Boolean): Result<Unit> = runCatching {
        val myUid = requireUid()
        val value: Any = if (typing) FieldValue.serverTimestamp() else Timestamp(0L, 0)
        db.collection("chats").document(safeId(chatId))
            .update("typingBy.$myUid", value)
            .await()
    }

    suspend fun submitModerationReport(
        targetType: String,
        targetId: String,
        targetLabel: String,
        reason: String,
        details: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val name = auth.currentUser?.displayName?.take(80)?.ifBlank { "Vecino" } ?: "Vecino"
        val id = "rep_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        db.collection("moderation_reports").document(id).set(
            mapOf(
                "reporterId" to uid,
                "reporterName" to name,
                "targetType" to targetType,
                "targetId" to safeId(targetId),
                "targetLabel" to targetLabel.trim().take(120).ifBlank { "Elemento" },
                "reason" to reason,
                "details" to details.trim().take(400),
                "status" to "OPEN",
                "resolutionNote" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun resolveModerationReport(
        reportId: String,
        newStatus: String,
        resolutionNote: String
    ): Result<Unit> = runCatching {
        requireUid()
        db.collection("moderation_reports").document(safeId(reportId)).update(
            mapOf(
                "status" to newStatus,
                "resolutionNote" to resolutionNote.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun setBusinessVerified(businessId: String, verified: Boolean): Result<Unit> =
        runCatching {
            requireUid()
            db.collection("businesses").document(safeId(businessId)).update(
                mapOf(
                    "verified" to verified,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun setTourSpotVisited(spotId: String, visited: Boolean): Result<Unit> =
        runCatching {
            val uid = requireUid()
            val cleanId = safeId(spotId)
            db.collection("users").document(uid)
                .collection("tour_progress").document(cleanId)
                .set(
                    mapOf(
                        "spotId" to cleanId,
                        "visited" to visited,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                ).await()
        }

    // --- Public Profiles & Avatar ---

    fun observePublicProfiles(): Flow<Map<String, CloudPublicProfile>> = flow {
        requireUid()
        emitAll(
            db.collection("public_profiles")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudPublicProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).associateBy { it.uid.ifBlank { it.id } }
                }
                .catch { emit(emptyMap()) }
        )
    }

    suspend fun upsertMyPublicProfile(
        displayName: String,
        occupation: String,
        bio: String,
        photoDataUrl: String? = null
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanName = displayName.trim().take(80).ifBlank { "Vecino Cumanés" }
        val cleanOcc = occupation.trim().take(80)
        val cleanBio = bio.trim().take(300)
        val cleanPhoto = photoDataUrl?.takeIf { it.isNotBlank() && it.length <= 250_000 }
        val docRef = db.collection("public_profiles").document(uid)
        val snap = docRef.get().await()
        if (snap.exists()) {
            val updates = mutableMapOf<String, Any>(
                "displayName" to cleanName,
                "occupation" to cleanOcc,
                "bio" to cleanBio,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.getString("badge") == null) updates["badge"] = ""
            if (cleanPhoto != null) updates["photoDataUrl"] = cleanPhoto
            docRef.update(updates).await()
        } else {
            val payload = mutableMapOf<String, Any>(
                "uid" to uid,
                "displayName" to cleanName,
                "occupation" to cleanOcc,
                "bio" to cleanBio,
                "badge" to "",
                "visibility" to "PUBLIC",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanPhoto != null) payload["photoDataUrl"] = cleanPhoto
            docRef.set(payload).await()
        }
    }

    suspend fun updateMyAvatar(photoDataUrl: String): Result<Unit> = runCatching {
        val uid = requireUid()
        require(photoDataUrl.isNotBlank() && photoDataUrl.length <= 250_000) { "Foto demasiado grande o no válida" }
        val fallbackName = auth.currentUser?.displayName?.take(80)?.ifBlank { "Vecino Cumanés" } ?: "Vecino Cumanés"
        val docRef = db.collection("public_profiles").document(uid)
        val snap = docRef.get().await()
        if (snap.exists()) {
            val safeName = snap.getString("displayName")?.trim()?.take(80)?.ifBlank { fallbackName } ?: fallbackName
            val safeOcc = snap.getString("occupation")?.take(80).orEmpty()
            val safeBio = snap.getString("bio")?.take(300).orEmpty()
            val updates = mutableMapOf<String, Any>(
                "displayName" to safeName,
                "occupation" to safeOcc,
                "bio" to safeBio,
                "photoDataUrl" to photoDataUrl,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.getString("badge") == null) updates["badge"] = ""
            docRef.update(updates).await()
        } else {
            docRef.set(
                mapOf(
                    "uid" to uid,
                    "displayName" to fallbackName,
                    "photoDataUrl" to photoDataUrl,
                    "occupation" to "",
                    "bio" to "",
                    "badge" to "",
                    "visibility" to "PUBLIC",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun setPublicProfileBadge(targetUid: String, badge: String): Result<Unit> = runCatching {
        requireUid()
        val docRef = db.collection("public_profiles").document(safeId(targetUid))
        docRef.update(
            mapOf(
                "badge" to badge.trim().take(40),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    // --- Mercado (Products & Services) ---

    fun observeMarketListings(): Flow<List<CloudMarketListing>> = flow {
        requireUid()
        emitAll(
            db.collection("market_listings")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudMarketListing::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun publishMarketListing(
        authorName: String,
        authorPhotoDataUrl: String?,
        type: String,
        title: String,
        description: String,
        priceUsd: Double,
        zone: String,
        whatsapp: String?,
        photoDataUrl: String?,
        acceptsSwap: Boolean = false,
        photoDataUrls: List<String> = emptyList()
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "mk_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val allowed = listOf("PRODUCT", "SERVICE", "RENT_ROOM", "RENT_LOCAL", "RENT_VEHICLE", "SWAP")
        val safeType = if (type in allowed) type else "PRODUCT"
        val validPhotos = (listOfNotNull(photoDataUrl) + photoDataUrls)
            .filter { it.isNotBlank() && it.length <= 250_000 }
            .distinct()
            .take(4)
        val data = mutableMapOf<String, Any>(
            "authorUid" to uid,
            "authorName" to authorName.trim().take(80).ifBlank { "Vecino" },
            "type" to safeType,
            "title" to title.trim().take(100),
            "description" to description.trim().take(600),
            "priceUsd" to priceUsd.coerceIn(0.0, 1_000_000.0),
            "zone" to zone.trim().take(60).ifBlank { "Centro" },
            "acceptsSwap" to (acceptsSwap || safeType == "SWAP"),
            "status" to "ACTIVE",
            "visibility" to "PUBLIC",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!authorPhotoDataUrl.isNullOrBlank() && authorPhotoDataUrl.length <= 250_000) {
            data["authorPhotoDataUrl"] = authorPhotoDataUrl
        }
        val cleanWa = whatsapp?.filter { it.isDigit() || it == '+' }?.take(25)
        if (!cleanWa.isNullOrBlank()) {
            data["whatsapp"] = cleanWa
        }
        if (validPhotos.isNotEmpty()) {
            data["photoDataUrl"] = validPhotos.first()
            data["photoUrls"] = validPhotos
        }
        db.collection("market_listings").document(id).set(data).await()
    }

    suspend fun updateMarketListingStatus(listingId: String, status: String): Result<Unit> =
        runCatching {
            requireUid()
            val safeStatus = if (status == "SOLD") "SOLD" else "ACTIVE"
            db.collection("market_listings").document(safeId(listingId)).update(
                mapOf(
                    "status" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun deleteMarketListing(listingId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("market_listings").document(safeId(listingId)).delete().await()
    }

    // --- Community Post Comments ---

    fun observeCommunityComments(): Flow<List<CloudCommunityComment>> = flow {
        requireUid()
        emitAll(
            db.collection("community_comments")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudCommunityComment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun publishCommunityComment(
        postId: String,
        authorName: String,
        authorPhotoDataUrl: String?,
        text: String,
        replyTo: CloudCommunityComment? = null
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "cc_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val data = mutableMapOf<String, Any>(
            "postId" to safeId(postId),
            "authorUid" to uid,
            "authorName" to authorName.trim().take(80).ifBlank { "Vecino" },
            "text" to text.trim().take(500),
            "visibility" to "PUBLIC",
            "createdAt" to FieldValue.serverTimestamp()
        )
        if (!authorPhotoDataUrl.isNullOrBlank() && authorPhotoDataUrl.length <= 250_000) {
            data["authorPhotoDataUrl"] = authorPhotoDataUrl
        }
        if (replyTo != null && replyTo.id.isNotBlank()) {
            data["replyToCommentId"] = replyTo.id.take(128)
            data["replyToAuthor"] = replyTo.authorName.trim().take(80).ifBlank { "Vecino" }
            if (replyTo.authorUid.isNotBlank()) {
                data["replyToAuthorUid"] = replyTo.authorUid.take(128)
            }
            data["replyToText"] = replyTo.text.trim().take(160)
        }
        db.collection("community_comments").document(id).set(data).await()
    }

    suspend fun deleteCommunityComment(commentId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("community_comments").document(safeId(commentId)).delete().await()
    }

    // --- Community Comment Reactions (Likes) ---

    fun observeCommentReactions(): Flow<List<CloudCommentReaction>> = flow {
        requireUid()
        emitAll(
            db.collection("comment_reactions")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudCommentReaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun toggleCommentReaction(
        commentId: String,
        postId: String,
        currentlyLiked: Boolean
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanCommentId = safeId(commentId)
        val cleanPostId = safeId(postId)
        val reactionId = "${cleanCommentId}_$uid"
        val ref = db.collection("comment_reactions").document(reactionId)
        if (currentlyLiked) {
            ref.delete().await()
        } else {
            ref.set(
                mapOf(
                    "authorId" to uid,
                    "commentId" to cleanCommentId,
                    "postId" to cleanPostId,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    // --- Global Chat ---

    fun observeGlobalChat(): Flow<List<CloudGlobalChatMessage>> = flow {
        requireUid()
        emitAll(
            db.collection("global_chat")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudGlobalChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun sendGlobalChatMessage(
        authorName: String,
        authorPhotoDataUrl: String?,
        authorBadge: String?,
        text: String,
        replyToId: String? = null,
        replyToAuthor: String? = null,
        replyToText: String? = null,
        mentions: List<String> = emptyList(),
        sector: String? = null,
        photoDataUrl: String? = null
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "gc_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val data = mutableMapOf<String, Any>(
            "authorUid" to uid,
            "authorName" to authorName.trim().take(80).ifBlank { "Vecino" },
            "text" to text.trim().take(500).ifBlank { if (!photoDataUrl.isNullOrBlank()) "Foto" else "" },
            "visibility" to "PUBLIC",
            "createdAt" to FieldValue.serverTimestamp()
        )
        if (!authorPhotoDataUrl.isNullOrBlank() && authorPhotoDataUrl.length <= 250_000) {
            data["authorPhotoDataUrl"] = authorPhotoDataUrl
        }
        if (!authorBadge.isNullOrBlank()) {
            data["authorBadge"] = authorBadge.trim().take(40)
        }
        if (!replyToId.isNullOrBlank()) {
            data["replyToId"] = replyToId.take(128)
            data["replyToAuthor"] = replyToAuthor.orEmpty().take(80)
            data["replyToText"] = replyToText.orEmpty().take(160)
        }
        if (mentions.isNotEmpty()) {
            data["mentions"] = mentions.distinct().take(10)
        }
        val cleanSector = sector?.trim()?.take(60)
        if (!cleanSector.isNullOrBlank() && cleanSector != "Toda Cumaná" && cleanSector != "Todos") {
            data["sector"] = cleanSector
        }
        if (!photoDataUrl.isNullOrBlank() && photoDataUrl.length <= 250_000) {
            data["photoDataUrl"] = photoDataUrl
        }
        db.collection("global_chat").document(id).set(data).await()
    }

    suspend fun toggleGlobalChatReaction(
        messageId: String,
        emoji: String,
        currentReactions: Map<String, List<String>>
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val nextMap = currentReactions.mapValues { it.value.toMutableList() }.toMutableMap()
        val list = nextMap.getOrPut(emoji) { mutableListOf() }
        if (uid in list) list.remove(uid) else list.add(uid)
        if (list.isEmpty()) nextMap.remove(emoji)
        db.collection("global_chat").document(safeId(messageId))
            .update("reactions", nextMap)
            .await()
    }

    suspend fun setGlobalChatPinned(messageId: String, pinned: Boolean): Result<Unit> = runCatching {
        requireUid()
        db.collection("global_chat").document(safeId(messageId))
            .update("pinned", pinned)
            .await()
    }

    suspend fun deleteGlobalChatMessage(messageId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("global_chat").document(safeId(messageId)).delete().await()
    }

    // --- Market Favorites ---

    fun observeMarketFavoriteIds(): Flow<Set<String>> = flow {
        val uid = requireUid()
        emitAll(
            db.collection("users").document(uid).collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.documents
                        .filter { it.getString("itemType") == "MARKET_LISTING" }
                        .map { it.id }
                        .toSet()
                }
                .catch { emit(emptySet()) }
        )
    }

    suspend fun toggleMarketFavorite(listingId: String, currentlyFavorite: Boolean): Result<Unit> =
        runCatching {
            val uid = requireUid()
            val cleanId = safeId(listingId)
            val ref = db.collection("users").document(uid).collection("favorites").document(cleanId)
            if (currentlyFavorite) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "itemId" to cleanId,
                        "itemType" to "MARKET_LISTING",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

    // --- Market Ratings (gated by existing MARKET chat thread) ---

    fun observeMarketRatings(): Flow<List<CloudMarketRating>> = flow {
        requireUid()
        emitAll(
            db.collection("market_ratings")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudMarketRating::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun submitMarketRating(
        chatId: String,
        listingId: String,
        targetUid: String,
        raterName: String,
        rating: Int,
        comment: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanChatId = safeId(chatId)
        val ratingId = safeId("${cleanChatId}_$uid")
        db.collection("market_ratings").document(ratingId).set(
            mapOf(
                "chatId" to cleanChatId,
                "listingId" to safeId(listingId),
                "raterUid" to uid,
                "targetUid" to safeId(targetUid),
                "raterName" to raterName.trim().take(80).ifBlank { "Vecino" },
                "rating" to rating.coerceIn(1, 5),
                "comment" to comment.trim().take(400),
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    // --- Service Outage History (7-day chart & heatmap) ---

    fun observeServiceHistory(): Flow<List<CloudServiceHistory>> = flow {
        requireUid()
        emitAll(
            db.collection("service_history")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudServiceHistory::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun recordServiceHistory(
        sectorId: String,
        sectorName: String,
        serviceType: String,
        status: String,
        note: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val name = auth.currentUser?.displayName?.take(80)?.ifBlank { "Vecino" } ?: "Vecino"
        val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val id = "sh_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val data = mutableMapOf<String, Any>(
            "sectorId" to safeId(sectorId),
            "sectorName" to sectorName.trim().take(60),
            "serviceType" to serviceType,
            "status" to status,
            "dayKey" to dayKey,
            "note" to note.trim().take(200),
            "authorUid" to uid,
            "authorName" to name,
            "visibility" to "PUBLIC",
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("service_history").document(id).set(data).await()
    }

    // --- Mochima Boat Live Reports ---

    fun observeBoatReports(): Flow<List<CloudBoatReport>> = flow {
        requireUid()
        emitAll(
            db.collection("boat_reports")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudBoatReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun publishBoatReport(
        routeName: String,
        boatOrOperator: String,
        departureText: String,
        status: String,
        fareRef: String,
        note: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val name = auth.currentUser?.displayName?.take(80)?.ifBlank { "Vecino" } ?: "Vecino"
        val id = "br_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        db.collection("boat_reports").document(id).set(
            mapOf(
                "routeName" to routeName.trim().take(100),
                "boatOrOperator" to boatOrOperator.trim().take(80),
                "departureText" to departureText.trim().take(80),
                "status" to status,
                "fareRef" to fareRef.trim().take(40),
                "note" to note.trim().take(250),
                "authorUid" to uid,
                "authorName" to name,
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteBoatReport(reportId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("boat_reports").document(safeId(reportId)).delete().await()
    }

    // --- Live Technician Availability ---

    fun observeTechnicianAvailability(): Flow<List<CloudTechnicianAvailability>> = flow {
        requireUid()
        emitAll(
            db.collection("technician_availability")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudTechnicianAvailability::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun upsertTechnicianAvailability(
        displayName: String,
        tradeCategory: String,
        zone: String,
        whatsapp: String,
        note: String,
        photoDataUrl: String?,
        availableNow: Boolean
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanWa = whatsapp.filter { it.isDigit() || it == '+' }.take(25)
        val data = mutableMapOf<String, Any>(
            "uid" to uid,
            "displayName" to displayName.trim().take(80).ifBlank { "Técnico" },
            "tradeCategory" to tradeCategory,
            "zone" to zone.trim().take(60).ifBlank { "Centro" },
            "whatsapp" to cleanWa,
            "note" to note.trim().take(200),
            "availableNow" to availableNow,
            "visibility" to "PUBLIC",
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!photoDataUrl.isNullOrBlank() && photoDataUrl.length <= 250_000) {
            data["photoDataUrl"] = photoDataUrl
        }
        db.collection("technician_availability").document(uid).set(data).await()
    }

    // --- Lost & Found, Pets & Urgent Donations ---

    fun observeLostAndFound(): Flow<List<CloudLostAndFound>> = flow {
        requireUid()
        emitAll(
            db.collection("lost_and_found")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudLostAndFound::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun publishLostAndFound(
        authorName: String,
        authorPhotoDataUrl: String?,
        category: String,
        title: String,
        description: String,
        zone: String,
        contactWa: String?,
        photoDataUrl: String?
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "lf_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val safeCat = if (category in listOf("MASCOTA", "OBJETO", "DONACION", "MEDICINA")) category else "OBJETO"
        val data = mutableMapOf<String, Any>(
            "authorUid" to uid,
            "authorName" to authorName.trim().take(80).ifBlank { "Vecino" },
            "category" to safeCat,
            "title" to title.trim().take(100),
            "description" to description.trim().take(600),
            "zone" to zone.trim().take(60).ifBlank { "Centro" },
            "status" to "ACTIVO",
            "visibility" to "PUBLIC",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!authorPhotoDataUrl.isNullOrBlank() && authorPhotoDataUrl.length <= 250_000) {
            data["authorPhotoDataUrl"] = authorPhotoDataUrl
        }
        val cleanWa = contactWa?.filter { it.isDigit() || it == '+' }?.take(25)
        if (!cleanWa.isNullOrBlank()) data["contactWa"] = cleanWa
        if (!photoDataUrl.isNullOrBlank() && photoDataUrl.length <= 250_000) {
            data["photoDataUrl"] = photoDataUrl
        }
        db.collection("lost_and_found").document(id).set(data).await()
    }

    suspend fun updateLostAndFoundStatus(itemId: String, status: String): Result<Unit> = runCatching {
        requireUid()
        val safe = if (status == "RESUELTO") "RESUELTO" else "ACTIVO"
        db.collection("lost_and_found").document(safeId(itemId)).update(
            mapOf("status" to safe, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }

    suspend fun deleteLostAndFound(itemId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("lost_and_found").document(safeId(itemId)).delete().await()
    }

    // --- Live Rain, High Tide & Traffic Alerts ---

    fun observeTrafficAlerts(): Flow<List<CloudTrafficAlert>> = flow {
        requireUid()
        emitAll(
            db.collection("traffic_alerts")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudTrafficAlert::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun publishTrafficAlert(
        authorName: String,
        alertType: String,
        severity: String,
        sector: String,
        description: String,
        lat: Double,
        lng: Double
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "ta_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val safeType = if (alertType in listOf("LLUVIA", "MAREA_ALTA", "TRAFICO", "CHOQUE", "CIERRE_VIA")) alertType else "TRAFICO"
        val safeSev = if (severity in listOf("LEVE", "MODERADA", "ALTA")) severity else "MODERADA"
        db.collection("traffic_alerts").document(id).set(
            mapOf(
                "authorUid" to uid,
                "authorName" to authorName.trim().take(80).ifBlank { "Vecino" },
                "alertType" to safeType,
                "severity" to safeSev,
                "sector" to sector.trim().take(60).ifBlank { "Centro" },
                "description" to description.trim().take(300),
                "lat" to lat.coerceIn(10.00, 10.82),
                "lng" to lng.coerceIn(-64.58, -61.80),
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteTrafficAlert(alertId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("traffic_alerts").document(safeId(alertId)).delete().await()
    }

    // --- Neighborhood Polls & Votes ---

    fun observeCommunityPolls(): Flow<List<CloudCommunityPoll>> = flow {
        requireUid()
        emitAll(
            db.collection("community_polls")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudCommunityPoll::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observePollVotes(): Flow<List<CloudPollVote>> = flow {
        requireUid()
        emitAll(
            db.collection("poll_votes")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudPollVote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun publishCommunityPoll(
        authorName: String,
        question: String,
        sector: String,
        options: List<String>
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "poll_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val cleanOptions = options.map { it.trim().take(80) }.filter { it.isNotBlank() }.distinct().take(5)
        require(cleanOptions.size >= 2) { "Agrega al menos 2 opciones" }
        db.collection("community_polls").document(id).set(
            mapOf(
                "authorUid" to uid,
                "authorName" to authorName.trim().take(80).ifBlank { "Vecino" },
                "question" to question.trim().take(180),
                "sector" to sector.trim().take(60).ifBlank { "Centro" },
                "options" to cleanOptions,
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteCommunityPoll(pollId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("community_polls").document(safeId(pollId)).delete().await()
    }

    suspend fun voteInPoll(pollId: String, optionIndex: Int): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanPollId = safeId(pollId)
        val voteId = "${cleanPollId}_$uid"
        db.collection("poll_votes").document(voteId).set(
            mapOf(
                "authorId" to uid,
                "pollId" to cleanPollId,
                "optionIndex" to optionIndex.coerceIn(0, 4),
                "visibility" to "PUBLIC",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    // --- Pharmacy Medicine Stock Reports ---

    fun observeMedicineReports(): Flow<List<CloudMedicineReport>> = flow {
        requireUid()
        emitAll(
            db.collection("medicine_reports")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudMedicineReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun publishMedicineReport(
        authorName: String,
        medicineName: String,
        pharmacyName: String,
        sector: String,
        priceUsd: Double,
        priceBs: Double,
        stockStatus: String,
        note: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "med_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val safeStatus = if (stockStatus in listOf("DISPONIBLE", "POCAS_UNIDADES", "AGOTADO")) stockStatus else "DISPONIBLE"
        val data = mutableMapOf<String, Any>(
            "authorUid" to uid,
            "authorName" to authorName.trim().take(80).ifBlank { "Vecino" },
            "medicineName" to medicineName.trim().take(100),
            "pharmacyName" to pharmacyName.trim().take(100),
            "sector" to sector.trim().take(60).ifBlank { "Centro" },
            "priceUsd" to priceUsd.coerceIn(0.0, 10_000.0),
            "priceBs" to priceBs.coerceIn(0.0, 10_000_000.0),
            "stockStatus" to safeStatus,
            "visibility" to "PUBLIC",
            "createdAt" to FieldValue.serverTimestamp()
        )
        val cleanNote = note.trim().take(200)
        if (cleanNote.isNotBlank()) data["note"] = cleanNote
        db.collection("medicine_reports").document(id).set(data).await()
    }

    suspend fun deleteMedicineReport(reportId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("medicine_reports").document(safeId(reportId)).delete().await()
    }

    // --- Beach & Gastronomy Live Reports ---

    fun observeBeachReports(): Flow<List<CloudBeachReport>> = flow {
        requireUid()
        emitAll(
            db.collection("beach_reports")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudBeachReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun publishBeachReport(
        beachId: String,
        beachName: String,
        authorName: String,
        cleanlinessRating: Int,
        parkingInfo: String,
        toldoPriceUsd: Double,
        lunchPriceUsd: Double,
        note: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "brv_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val data = mutableMapOf<String, Any>(
            "beachId" to safeId(beachId),
            "beachName" to beachName.trim().take(80).ifBlank { "Playa" },
            "authorUid" to uid,
            "authorName" to authorName.trim().take(80).ifBlank { "Vecino" },
            "cleanlinessRating" to cleanlinessRating.coerceIn(1, 5),
            "parkingInfo" to parkingInfo.trim().take(120),
            "toldoPriceUsd" to toldoPriceUsd.coerceIn(0.0, 500.0),
            "lunchPriceUsd" to lunchPriceUsd.coerceIn(0.0, 500.0),
            "visibility" to "PUBLIC",
            "createdAt" to FieldValue.serverTimestamp()
        )
        val cleanNote = note.trim().take(250)
        if (cleanNote.isNotBlank()) data["note"] = cleanNote
        db.collection("beach_reports").document(id).set(data).await()
    }

    suspend fun deleteBeachReport(reportId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("beach_reports").document(safeId(reportId)).delete().await()
    }

    // --- Employer Job Offers (job_offers) ---

    fun observeJobOffers(): Flow<List<CloudJobOffer>> = flow {
        requireUid()
        emitAll(
            db.collection("job_offers")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudJobOffer::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareBy<CloudJobOffer> { if (it.status == "ACTIVA") 0 else 1 }
                            .thenByDescending { it.createdAt?.toDate()?.time ?: 0L }
                    )
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun publishJobOffer(
        authorName: String,
        authorPhotoDataUrl: String?,
        title: String,
        company: String,
        sector: String,
        municipality: String,
        modality: String,
        salaryRef: String,
        description: String,
        requirements: String,
        whatsapp: String?
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "job_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val allowedSectors = listOf("Comercio", "Salud", "Tecnología", "Oficios", "Turismo", "Educación", "Logística", "Gastronomía", "Otro")
        val safeSector = if (sector in allowedSectors) sector else "Comercio"
        val allowedModalities = listOf("Presencial", "Medio tiempo", "Por turnos", "Remoto", "Por proyecto")
        val safeModality = if (modality in allowedModalities) modality else "Presencial"
        val data = mutableMapOf<String, Any>(
            "authorUid" to uid,
            "authorName" to authorName.trim().take(80).ifBlank { "Empleador" },
            "title" to title.trim().take(100),
            "company" to company.trim().take(100),
            "sector" to safeSector,
            "municipality" to municipality.trim().take(60).ifBlank { "Cumaná" },
            "modality" to safeModality,
            "salaryRef" to salaryRef.trim().take(60).ifBlank { "A convenir" },
            "description" to description.trim().take(600),
            "requirements" to requirements.trim().take(400),
            "status" to "ACTIVA",
            "visibility" to "PUBLIC",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!authorPhotoDataUrl.isNullOrBlank() && authorPhotoDataUrl.length <= 250_000) {
            data["authorPhotoDataUrl"] = authorPhotoDataUrl
        }
        val cleanWa = whatsapp?.filter { it.isDigit() || it == '+' }?.take(25)
        if (!cleanWa.isNullOrBlank()) {
            data["whatsapp"] = cleanWa
        }
        db.collection("job_offers").document(id).set(data).await()
    }

    suspend fun updateJobOfferStatus(offerId: String, status: String): Result<Unit> = runCatching {
        requireUid()
        val safeStatus = if (status == "CERRADA") "CERRADA" else "ACTIVA"
        db.collection("job_offers").document(safeId(offerId)).update(
            mapOf(
                "status" to safeStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteJobOffer(offerId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("job_offers").document(safeId(offerId)).delete().await()
    }
}
