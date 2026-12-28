package com.example.data.cloud

import com.example.util.PreparedReelVideo
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import java.util.Date

class SocialRepository(private val db: FirebaseFirestore) {

    private fun pairId(uidA: String, uidB: String): String =
        if (uidA < uidB) "${uidA}_$uidB" else "${uidB}_$uidA"

    fun listenIncomingRequests(myUid: String, onUpdate: (List<CloudFriendRequest>) -> Unit): ListenerRegistration =
        db.collection("friend_requests")
            .whereEqualTo("toUid", myUid)
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                val items = snap.documents.mapNotNull { it.toObject(CloudFriendRequest::class.java) }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                onUpdate(items)
            }

    fun listenOutgoingRequests(myUid: String, onUpdate: (List<CloudFriendRequest>) -> Unit): ListenerRegistration =
        db.collection("friend_requests")
            .whereEqualTo("fromUid", myUid)
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                val items = snap.documents.mapNotNull { it.toObject(CloudFriendRequest::class.java) }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                onUpdate(items)
            }

    fun listenFriendships(myUid: String, onUpdate: (List<CloudFriendship>) -> Unit): ListenerRegistration =
        db.collection("friendships")
            .whereArrayContains("users", myUid)
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                onUpdate(snap.documents.mapNotNull { it.toObject(CloudFriendship::class.java) })
            }

    fun listenProfilePosts(onUpdate: (List<CloudProfilePost>) -> Unit): ListenerRegistration =
        db.collection("profile_posts")
            .whereEqualTo("visibility", "PUBLIC")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(80)
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                onUpdate(snap.documents.mapNotNull { it.toObject(CloudProfilePost::class.java) })
            }

    fun listenProfilePostLikes(onUpdate: (List<CloudProfilePostLike>) -> Unit): ListenerRegistration =
        db.collection("profile_post_likes")
            .whereEqualTo("visibility", "PUBLIC")
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                onUpdate(snap.documents.mapNotNull { it.toObject(CloudProfilePostLike::class.java) })
            }

    fun listenProfilePostComments(onUpdate: (List<CloudProfilePostComment>) -> Unit): ListenerRegistration =
        db.collection("profile_post_comments")
            .whereEqualTo("visibility", "PUBLIC")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limit(200)
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                onUpdate(snap.documents.mapNotNull { it.toObject(CloudProfilePostComment::class.java) })
            }

    fun listenReels(onUpdate: (List<CloudReel>) -> Unit): ListenerRegistration =
        db.collection("reels")
            .whereEqualTo("visibility", "PUBLIC")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                onUpdate(snap.documents.mapNotNull { doc ->
                    doc.toObject(CloudReel::class.java)?.takeIf { it.ready }
                })
            }

    fun listenReelLikes(onUpdate: (List<CloudReelLike>) -> Unit): ListenerRegistration =
        db.collection("reel_likes")
            .whereEqualTo("visibility", "PUBLIC")
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                onUpdate(snap.documents.mapNotNull { it.toObject(CloudReelLike::class.java) })
            }

    suspend fun sendFriendRequest(
        fromUid: String,
        fromName: String,
        fromPhotoDataUrl: String,
        toUid: String,
        toName: String
    ): Result<Unit> = runCatching {
        val now = Timestamp(Date())
        val docId = "${fromUid}_$toUid"
        db.collection("friend_requests").document(docId).set(
            hashMapOf(
                "fromUid" to fromUid,
                "fromName" to fromName.take(80),
                "fromPhotoDataUrl" to fromPhotoDataUrl.take(240_000),
                "toUid" to toUid,
                "toName" to toName.take(80),
                "status" to "PENDING",
                "createdAt" to now,
                "updatedAt" to now
            )
        ).await()
    }

    suspend fun respondFriendRequest(req: CloudFriendRequest, accept: Boolean): Result<Unit> = runCatching {
        val now = Timestamp(Date())
        db.collection("friend_requests").document(req.id).update(
            mapOf(
                "status" to if (accept) "ACCEPTED" else "REJECTED",
                "updatedAt" to now
            )
        ).await()
        if (accept) {
            val users = listOf(req.fromUid, req.toUid).sorted()
            db.collection("friendships").document(pairId(req.fromUid, req.toUid)).set(
                hashMapOf(
                    "users" to users,
                    "createdAt" to now
                )
            ).await()
        }
    }

    suspend fun removeFriend(myUid: String, friendUid: String): Result<Unit> = runCatching {
        db.collection("friendships").document(pairId(myUid, friendUid)).delete().await()
    }

    suspend fun publishProfilePost(
        authorUid: String,
        authorName: String,
        authorPhotoDataUrl: String,
        text: String,
        photoDataUrl: String?,
        sector: String,
        audience: String
    ): Result<Unit> = runCatching {
        val now = Timestamp(Date())
        val data = hashMapOf<String, Any>(
            "authorUid" to authorUid,
            "authorName" to authorName.take(80),
            "text" to text.trim().take(1500),
            "sector" to sector.take(60),
            "audience" to if (audience == "PUBLIC") "PUBLIC" else "FRIENDS",
            "visibility" to "PUBLIC",
            "createdAt" to now,
            "updatedAt" to now
        )
        if (authorPhotoDataUrl.isNotBlank() && authorPhotoDataUrl.length <= 240_000) {
            data["authorPhotoDataUrl"] = authorPhotoDataUrl
        }
        if (!photoDataUrl.isNullOrBlank() && photoDataUrl.length <= 240_000) {
            data["photoDataUrl"] = photoDataUrl
        }
        db.collection("profile_posts").add(data).await()
    }

    suspend fun deleteProfilePost(postId: String): Result<Unit> = runCatching {
        db.collection("profile_posts").document(postId).delete().await()
    }

    suspend fun toggleProfilePostLike(postId: String, uid: String, currentlyLiked: Boolean): Result<Unit> = runCatching {
        val ref = db.collection("profile_post_likes").document("${postId}_$uid")
        if (currentlyLiked) {
            ref.delete().await()
        } else {
            ref.set(
                hashMapOf(
                    "postId" to postId,
                    "authorUid" to uid,
                    "visibility" to "PUBLIC",
                    "createdAt" to Timestamp(Date())
                )
            ).await()
        }
    }

    suspend fun addProfilePostComment(
        postId: String,
        authorUid: String,
        authorName: String,
        text: String
    ): Result<Unit> = runCatching {
        db.collection("profile_post_comments").add(
            hashMapOf(
                "postId" to postId,
                "authorUid" to authorUid,
                "authorName" to authorName.take(80),
                "text" to text.trim().take(500),
                "visibility" to "PUBLIC",
                "createdAt" to Timestamp(Date())
            )
        ).await()
    }

    suspend fun uploadChunkedReel(
        authorUid: String,
        authorName: String,
        authorPhotoDataUrl: String,
        caption: String,
        sector: String,
        prepared: PreparedReelVideo,
        onProgress: (Float) -> Unit
    ): Result<String> = runCatching {
        require(prepared.fileSizeBytes in 1..MAX_REEL_FILE_SIZE_BYTES) { "Máximo 10 MB por video." }
        require(prepared.chunks.size in 1..55) { "Máximo 10 MB por video." }

        val reelRef = db.collection("reels").document()
        val data = hashMapOf<String, Any>(
            "authorUid" to authorUid,
            "authorName" to authorName.take(80),
            "caption" to caption.trim().take(300),
            "sector" to sector.take(60),
            "uploadType" to "CHUNKS",
            "chunkCount" to prepared.chunks.size,
            "mimeType" to prepared.mimeType.take(40),
            "fileSizeBytes" to prepared.fileSizeBytes,
            "durationSec" to prepared.durationSec.coerceIn(0, 180),
            "ready" to false,
            "visibility" to "PUBLIC",
            "createdAt" to Timestamp(Date())
        )
        if (authorPhotoDataUrl.isNotBlank() && authorPhotoDataUrl.length <= 240_000) {
            data["authorPhotoDataUrl"] = authorPhotoDataUrl
        }
        if (!prepared.thumbnailDataUrl.isNullOrBlank() && prepared.thumbnailDataUrl.length <= 195_000) {
            data["thumbnailDataUrl"] = prepared.thumbnailDataUrl
        }

        reelRef.set(data).await()
        onProgress(0.05f)

        var uploadedCount = 0
        val total = prepared.chunks.size
        try {
            val indexed = prepared.chunks.mapIndexed { idx, chunk -> idx to chunk }
            indexed.chunked(4).forEach { batch ->
                coroutineScope {
                    batch.map { (idx, b64) ->
                        async {
                            reelRef.collection("chunks").document(idx.toString()).set(
                                hashMapOf(
                                    "authorUid" to authorUid,
                                    "index" to idx,
                                    "data" to b64
                                )
                            ).await()
                        }
                    }.awaitAll()
                }
                uploadedCount += batch.size
                onProgress(0.05f + 0.9f * (uploadedCount.toFloat() / total.toFloat()))
            }
            reelRef.update("ready", true).await()
            onProgress(1f)
            reelRef.id
        } catch (e: Exception) {
            // Best-effort cleanup so incomplete reels never stay orphaned
            runCatching {
                val snaps = reelRef.collection("chunks").get().await()
                snaps.documents.forEach { runCatching { it.reference.delete().await() } }
                reelRef.delete().await()
            }
            throw e
        }
    }

    suspend fun fetchReelChunks(reelId: String): Result<List<String>> = runCatching {
        val snap = db.collection("reels")
            .document(reelId)
            .collection("chunks")
            .orderBy("index", Query.Direction.ASCENDING)
            .get()
            .await()
        snap.documents.mapNotNull { it.getString("data") }
    }

    suspend fun deleteReel(reelId: String): Result<Unit> = runCatching {
        val reelRef = db.collection("reels").document(reelId)
        runCatching {
            val chunks = reelRef.collection("chunks").get().await()
            chunks.documents.forEach { doc ->
                runCatching { doc.reference.delete().await() }
            }
        }
        reelRef.delete().await()
    }

    suspend fun toggleReelLike(reelId: String, uid: String, currentlyLiked: Boolean): Result<Unit> = runCatching {
        val ref = db.collection("reel_likes").document("${reelId}_$uid")
        if (currentlyLiked) {
            ref.delete().await()
        } else {
            ref.set(
                hashMapOf(
                    "reelId" to reelId,
                    "authorUid" to uid,
                    "visibility" to "PUBLIC",
                    "createdAt" to Timestamp(Date())
                )
            ).await()
        }
    }
}
