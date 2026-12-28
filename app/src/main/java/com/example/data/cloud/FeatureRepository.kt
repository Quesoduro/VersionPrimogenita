package com.example.data.cloud

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FeatureRepository(private val db: FirebaseFirestore) {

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

    private fun currentName(fallback: String = "Vecino"): String =
        auth.currentUser?.displayName?.trim()?.take(80)?.ifBlank { fallback } ?: fallback

    fun isModerator(): Boolean =
        auth.currentUser?.email.equals("jorgemiguelkhayami@gmail.com", ignoreCase = true)

    // --- #12 Confirmations ---

    fun observeConfirmations(): Flow<List<CloudConfirmation>> = flow {
        requireUid()
        emitAll(
            db.collection("confirmations")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudConfirmation::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun toggleConfirmation(
        targetType: String,
        targetId: String,
        currentlyConfirmed: Boolean
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanType = if (targetType in listOf("TRAFFIC_ALERT", "COMMUNITY_POST", "STATION_REPORT")) targetType else "TRAFFIC_ALERT"
        val cleanTarget = safeId(targetId)
        val docId = safeId("${cleanType}_${cleanTarget}_$uid")
        val ref = db.collection("confirmations").document(docId)
        if (currentlyConfirmed) {
            ref.delete().await()
        } else {
            ref.set(
                mapOf(
                    "targetType" to cleanType,
                    "targetId" to cleanTarget,
                    "authorUid" to uid,
                    "authorName" to currentName(),
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    // --- #14 Neighborhood / Condo Private Groups ---

    fun observeMyNeighborhoodGroups(): Flow<List<CloudNeighborhoodGroup>> = flow {
        val uid = requireUid()
        emitAll(
            db.collection("neighborhood_groups")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudNeighborhoodGroup::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeNeighborhoodGroupMessages(groupId: String): Flow<List<CloudNeighborhoodGroupMessage>> = flow {
        requireUid()
        emitAll(
            db.collection("neighborhood_groups")
                .document(safeId(groupId))
                .collection("messages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudNeighborhoodGroupMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun createNeighborhoodGroup(name: String, sector: String, description: String): Result<CloudNeighborhoodGroup> =
        runCatching {
            val uid = requireUid()
            val ownerName = currentName()
            val invite = "SUC-${UUID.randomUUID().toString().replace("-", "").take(6).uppercase()}"
            val docId = "grp_${UUID.randomUUID().toString().replace("-", "").take(14)}"
            val payload = mapOf(
                "name" to name.trim().take(80),
                "sector" to sector.trim().take(60).ifBlank { "Centro" },
                "description" to description.trim().take(300),
                "inviteCode" to invite,
                "ownerUid" to uid,
                "ownerName" to ownerName,
                "memberUids" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("neighborhood_groups").document(docId).set(payload).await()
            CloudNeighborhoodGroup(
                id = docId,
                name = name.trim().take(80),
                sector = sector.trim().take(60),
                description = description.trim().take(300),
                inviteCode = invite,
                ownerUid = uid,
                ownerName = ownerName,
                memberUids = listOf(uid)
            )
        }

    suspend fun joinNeighborhoodGroupByCode(code: String): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanCode = code.trim().uppercase()
        require(cleanCode.length >= 4) { "Código de invitación inválido" }
        val query = db.collection("neighborhood_groups")
            .whereEqualTo("inviteCode", cleanCode)
            .get()
            .await()
        val doc = query.documents.firstOrNull()
            ?: throw IllegalArgumentException("No encontramos un grupo con el código $cleanCode")
        doc.reference.update(
            mapOf(
                "memberUids" to FieldValue.arrayUnion(uid),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun sendNeighborhoodGroupMessage(groupId: String, text: String, urgent: Boolean): Result<Unit> =
        runCatching {
            val uid = requireUid()
            val cleanText = text.trim().take(500)
            require(cleanText.isNotBlank()) { "Escribe un mensaje" }
            val grpRef = db.collection("neighborhood_groups").document(safeId(groupId))
            val msgId = "gm_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            grpRef.collection("messages").document(msgId).set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to currentName(),
                    "text" to cleanText,
                    "urgent" to urgent,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            grpRef.update("updatedAt", FieldValue.serverTimestamp()).await()
        }

    // --- #15 Emergency Panic Alerts ---

    fun observePanicAlerts(): Flow<List<CloudPanicAlert>> = flow {
        requireUid()
        emitAll(
            db.collection("panic_alerts")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudPanicAlert::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun triggerPanicAlert(sector: String, note: String, lat: Double, lng: Double): Result<Unit> =
        runCatching {
            val uid = requireUid()
            val id = "sos_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            db.collection("panic_alerts").document(id).set(
                mapOf(
                    "authorUid" to uid,
                    "authorName" to currentName(),
                    "sector" to sector.trim().take(60).ifBlank { "Centro" },
                    "note" to note.trim().take(250).ifBlank { "Emergencia vecinal activada" },
                    "lat" to lat.coerceIn(10.00, 10.82),
                    "lng" to lng.coerceIn(-64.58, -61.80),
                    "active" to true,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun resolvePanicAlert(alertId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("panic_alerts").document(safeId(alertId))
            .update("active", false)
            .await()
    }

    // --- #16 Pet Adoptions ---

    fun observePetAdoptions(): Flow<List<CloudPetAdoption>> = flow {
        requireUid()
        emitAll(
            db.collection("pet_adoptions")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudPetAdoption::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun publishPetAdoption(
        petName: String,
        species: String,
        ageLabel: String,
        sector: String,
        vaccinesInfo: String,
        shelterName: String,
        whatsapp: String,
        description: String,
        photoDataUrl: String?
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "pet_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val safeSpecies = if (species in listOf("PERRO", "GATO", "OTRO")) species else "PERRO"
        val data = mutableMapOf<String, Any>(
            "authorUid" to uid,
            "authorName" to currentName(),
            "petName" to petName.trim().take(60),
            "species" to safeSpecies,
            "ageLabel" to ageLabel.trim().take(40),
            "sector" to sector.trim().take(60).ifBlank { "Centro" },
            "vaccinesInfo" to vaccinesInfo.trim().take(120),
            "shelterName" to shelterName.trim().take(80),
            "whatsapp" to whatsapp.filter { it.isDigit() || it == '+' }.take(25),
            "description" to description.trim().take(500),
            "status" to "DISPONIBLE",
            "visibility" to "PUBLIC",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!photoDataUrl.isNullOrBlank() && photoDataUrl.length <= 250_000) {
            data["photoDataUrl"] = photoDataUrl
        }
        db.collection("pet_adoptions").document(id).set(data).await()
    }

    suspend fun togglePetAdoptionStatus(id: String, currentStatus: String): Result<Unit> = runCatching {
        requireUid()
        val next = if (currentStatus == "ADOPTADO") "DISPONIBLE" else "ADOPTADO"
        db.collection("pet_adoptions").document(safeId(id)).update(
            mapOf("status" to next, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }

    suspend fun deletePetAdoption(id: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("pet_adoptions").document(safeId(id)).delete().await()
    }

    // --- #17 Blood Bank Urgent Requests ---

    fun observeBloodRequests(): Flow<List<CloudBloodRequest>> = flow {
        requireUid()
        emitAll(
            db.collection("blood_requests")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudBloodRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun publishBloodRequest(
        bloodType: String,
        patientName: String,
        hospital: String,
        unitsNeeded: Int,
        urgency: String,
        whatsapp: String,
        note: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "bld_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val validTypes = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-")
        db.collection("blood_requests").document(id).set(
            mapOf(
                "authorUid" to uid,
                "authorName" to currentName(),
                "bloodType" to (if (bloodType in validTypes) bloodType else "O+"),
                "patientName" to patientName.trim().take(80),
                "hospital" to hospital.trim().take(100).ifBlank { "HUAPA Cumaná" },
                "unitsNeeded" to unitsNeeded.coerceIn(1, 20),
                "urgency" to (if (urgency in listOf("CRITICA", "URGENTE", "NORMAL")) urgency else "URGENTE"),
                "whatsapp" to whatsapp.filter { it.isDigit() || it == '+' }.take(25),
                "note" to note.trim().take(300),
                "status" to "ACTIVO",
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun toggleBloodRequestStatus(id: String, currentStatus: String): Result<Unit> = runCatching {
        requireUid()
        val next = if (currentStatus == "CUBIERTO") "ACTIVO" else "CUBIERTO"
        db.collection("blood_requests").document(safeId(id)).update(
            mapOf("status" to next, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }

    suspend fun deleteBloodRequest(id: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("blood_requests").document(safeId(id)).delete().await()
    }

    // --- #18 Trash Truck Schedule & Live Reports ---

    fun observeTrashReports(): Flow<List<CloudTrashReport>> = flow {
        requireUid()
        emitAll(
            db.collection("trash_reports")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudTrashReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun publishTrashReport(sector: String, dayLabel: String, status: String, note: String): Result<Unit> =
        runCatching {
            val uid = requireUid()
            val id = "trsh_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val safeStatus = if (status in listOf("PASANDO_AHORA", "PASO_HOY", "RETRASADO")) status else "PASANDO_AHORA"
            db.collection("trash_reports").document(id).set(
                mapOf(
                    "authorUid" to uid,
                    "authorName" to currentName(),
                    "sector" to sector.trim().take(60).ifBlank { "Centro" },
                    "dayLabel" to dayLabel.trim().take(60),
                    "status" to safeStatus,
                    "note" to note.trim().take(250),
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun deleteTrashReport(id: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("trash_reports").document(safeId(id)).delete().await()
    }

    // --- #19 Gratitude Wall ---

    fun observeGratitudeWall(): Flow<List<CloudGratitudeEntry>> = flow {
        requireUid()
        emitAll(
            db.collection("gratitude_wall")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudGratitudeEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun publishGratitude(
        recipientName: String,
        sector: String,
        category: String,
        message: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "grt_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val safeCat = if (category in listOf("TRASLADO", "MEDICINA", "HERRAMIENTA", "AYUDA")) category else "AYUDA"
        db.collection("gratitude_wall").document(id).set(
            mapOf(
                "authorUid" to uid,
                "authorName" to currentName(),
                "recipientName" to recipientName.trim().take(80),
                "sector" to sector.trim().take(60).ifBlank { "Centro" },
                "category" to safeCat,
                "message" to message.trim().take(400),
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteGratitude(id: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("gratitude_wall").document(safeId(id)).delete().await()
    }

    // --- #23 Shared Shopping Lists ---

    fun observeMyShoppingLists(): Flow<List<CloudShoppingList>> = flow {
        val uid = requireUid()
        emitAll(
            db.collection("shopping_lists")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudShoppingList::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun createShoppingList(title: String, items: List<String>): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "lst_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        val code = "CMP-${UUID.randomUUID().toString().replace("-", "").take(5).uppercase()}"
        val cleanItems = items.map { it.trim().take(60) }.filter { it.isNotBlank() }.distinct().take(40)
        db.collection("shopping_lists").document(id).set(
            mapOf(
                "ownerUid" to uid,
                "ownerName" to currentName(),
                "title" to title.trim().take(80).ifBlank { "Compras del hogar" },
                "items" to cleanItems,
                "checkedItems" to emptyList<String>(),
                "shareCode" to code,
                "memberUids" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun updateShoppingListItems(id: String, items: List<String>, checkedItems: List<String>): Result<Unit> =
        runCatching {
            requireUid()
            db.collection("shopping_lists").document(safeId(id)).update(
                mapOf(
                    "items" to items.take(40),
                    "checkedItems" to checkedItems.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun joinShoppingListByCode(code: String): Result<Unit> = runCatching {
        val uid = requireUid()
        val clean = code.trim().uppercase()
        val snap = db.collection("shopping_lists").whereEqualTo("shareCode", clean).get().await()
        val doc = snap.documents.firstOrNull()
            ?: throw IllegalArgumentException("Lista no encontrada para el código $clean")
        doc.reference.update(
            mapOf(
                "memberUids" to FieldValue.arrayUnion(uid),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    // --- #26 Service & Clinic Appointments ---

    fun observeMyServiceBookings(): Flow<List<CloudServiceBooking>> = flow {
        val uid = requireUid()
        emitAll(
            db.collection("service_bookings")
                .whereEqualTo("clientUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudServiceBooking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun createServiceBooking(
        businessId: String,
        businessName: String,
        providerUid: String,
        serviceName: String,
        dateSlot: String,
        note: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "bk_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        db.collection("service_bookings").document(id).set(
            mapOf(
                "businessId" to safeId(businessId),
                "businessName" to businessName.trim().take(100),
                "providerUid" to safeId(providerUid.ifBlank { "seed" }),
                "clientUid" to uid,
                "clientName" to currentName(),
                "serviceName" to serviceName.trim().take(80),
                "dateSlot" to dateSlot.trim().take(60),
                "status" to "PENDIENTE",
                "note" to note.trim().take(250),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    // --- #27 Trade Repair Quotes ---

    fun observeTradeRequests(): Flow<List<CloudTradeRequest>> = flow {
        requireUid()
        emitAll(
            db.collection("trade_requests")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudTradeRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeTradeQuotes(): Flow<List<CloudTradeQuote>> = flow {
        requireUid()
        emitAll(
            db.collection("trade_quotes")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudTradeQuote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.estimatedUsd }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun publishTradeRequest(category: String, title: String, sector: String, description: String): Result<Unit> =
        runCatching {
            val uid = requireUid()
            val id = "trq_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            db.collection("trade_requests").document(id).set(
                mapOf(
                    "authorUid" to uid,
                    "authorName" to currentName(),
                    "category" to category.trim().take(40),
                    "title" to title.trim().take(100),
                    "sector" to sector.trim().take(60).ifBlank { "Centro" },
                    "description" to description.trim().take(500),
                    "status" to "ABIERTA",
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun submitTradeQuote(
        requestId: String,
        requestAuthorUid: String,
        estimatedUsd: Double,
        note: String,
        whatsapp: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "tq_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        db.collection("trade_quotes").document(id).set(
            mapOf(
                "requestId" to safeId(requestId),
                "requestAuthorUid" to safeId(requestAuthorUid),
                "technicianUid" to uid,
                "technicianName" to currentName("Técnico"),
                "estimatedUsd" to estimatedUsd.coerceIn(0.0, 50_000.0),
                "note" to note.trim().take(300),
                "whatsapp" to whatsapp.filter { it.isDigit() || it == '+' }.take(25),
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteTradeRequest(id: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("trade_requests").document(safeId(id)).delete().await()
    }

    // --- #39 Boat & Toldo Reservations ---

    fun observeTourBookings(): Flow<List<CloudTourBooking>> = flow {
        requireUid()
        emitAll(
            db.collection("tour_bookings")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudTourBooking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun createTourBooking(
        targetName: String,
        bookingType: String,
        dateText: String,
        peopleCount: Int,
        whatsapp: String,
        note: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val id = "tb_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val safeType = if (bookingType == "TOLDO_PLAYA") "TOLDO_PLAYA" else "PASEO_LANCHA"
        db.collection("tour_bookings").document(id).set(
            mapOf(
                "authorUid" to uid,
                "authorName" to currentName(),
                "targetName" to targetName.trim().take(80),
                "bookingType" to safeType,
                "dateText" to dateText.trim().take(60),
                "peopleCount" to peopleCount.coerceIn(1, 30),
                "whatsapp" to whatsapp.filter { it.isDigit() || it == '+' }.take(25),
                "note" to note.trim().take(250),
                "status" to "SOLICITADA",
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    // --- #47 Merchant / Employer Verification Requests ---

    fun observeVerificationRequests(): Flow<List<CloudVerificationRequest>> = flow {
        val uid = requireUid()
        val query = if (isModerator()) {
            db.collection("verification_requests")
        } else {
            db.collection("verification_requests").whereEqualTo("applicantUid", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudVerificationRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun submitVerificationRequest(
        accountType: String,
        businessId: String,
        businessName: String,
        documentRef: String,
        whatsapp: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val email = auth.currentUser?.email.orEmpty()
        val id = "vr_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        db.collection("verification_requests").document(id).set(
            mapOf(
                "applicantUid" to uid,
                "applicantName" to currentName(),
                "applicantEmail" to email.take(100),
                "accountType" to (if (accountType == "EMPLEADOR") "EMPLEADOR" else "COMERCIO"),
                "businessId" to safeId(businessId),
                "businessName" to businessName.trim().take(100),
                "documentRef" to documentRef.trim().take(120),
                "whatsapp" to whatsapp.filter { it.isDigit() || it == '+' }.take(25),
                "status" to "PENDING",
                "reviewNote" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun resolveVerificationRequest(requestId: String, approved: Boolean, reviewNote: String): Result<Unit> =
        runCatching {
            requireUid()
            val status = if (approved) "APPROVED" else "REJECTED"
            val ref = db.collection("verification_requests").document(safeId(requestId))
            val snap = ref.get().await()
            ref.update(
                mapOf(
                    "status" to status,
                    "reviewNote" to reviewNote.trim().take(250),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (approved) {
                val bizId = snap.getString("businessId").orEmpty()
                if (bizId.isNotBlank()) {
                    runCatching {
                        db.collection("businesses").document(safeId(bizId)).update(
                            mapOf("verified" to true, "updatedAt" to FieldValue.serverTimestamp())
                        ).await()
                    }
                }
                val applicantUid = snap.getString("applicantUid").orEmpty()
                if (applicantUid.isNotBlank()) {
                    runCatching {
                        db.collection("public_profiles").document(safeId(applicantUid)).update(
                            mapOf("badge" to "Verificado", "updatedAt" to FieldValue.serverTimestamp())
                        ).await()
                    }
                }
            }
        }

    // --- App Release / Beta Auto & Manual Updates ---

    fun observeLatestRelease(): Flow<CloudAppRelease?> = flow {
        requireUid()
        emitAll(
            db.collection("app_releases")
                .document("latest")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) {
                        null
                    } else {
                        snap.toObject(
                            CloudAppRelease::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
                }
                .catch { emit(null) }
        )
    }

    suspend fun fetchLatestReleaseOnce(): Result<CloudAppRelease?> = runCatching {
        requireUid()
        val snap = db.collection("app_releases").document("latest").get().await()
        if (!snap.exists()) {
            null
        } else {
            snap.toObject(
                CloudAppRelease::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
        }
    }

    suspend fun publishAppRelease(
        latestVersionName: String,
        latestVersionCode: Int,
        minSupportedVersionCode: Int,
        downloadUrl: String,
        releaseNotes: String,
        mandatory: Boolean
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        if (!isModerator()) {
            throw SecurityException("Solo el moderador puede publicar nuevas versiones.")
        }
        val cleanUrl = downloadUrl.trim().take(500)
        if (cleanUrl.isNotEmpty() && !cleanUrl.startsWith("https://")) {
            throw IllegalArgumentException("El enlace de descarga debe iniciar con https://")
        }
        val cleanVersionCode = latestVersionCode.coerceIn(1, 100000)
        val cleanMinCode = minSupportedVersionCode.coerceIn(1, cleanVersionCode)
        db.collection("app_releases").document("latest").set(
            mapOf(
                "latestVersionName" to latestVersionName.trim().take(32).ifBlank { "0.1" },
                "latestVersionCode" to cleanVersionCode,
                "minSupportedVersionCode" to cleanMinCode,
                "downloadUrl" to cleanUrl,
                "releaseNotes" to releaseNotes.trim().take(1000),
                "mandatory" to mandatory,
                "visibility" to "PUBLIC",
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }
}
