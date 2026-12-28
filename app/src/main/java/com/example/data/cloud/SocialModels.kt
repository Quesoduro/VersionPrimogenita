package com.example.data.cloud

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class CloudFriendRequest(
    @DocumentId val id: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val fromPhotoDataUrl: String = "",
    val toUid: String = "",
    val toName: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, REJECTED
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class CloudFriendship(
    @DocumentId val id: String = "",
    val users: List<String> = emptyList(),
    val createdAt: Timestamp? = null
)

data class CloudProfilePost(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoDataUrl: String = "",
    val text: String = "",
    val photoDataUrl: String = "",
    val sector: String = "Centro",
    val audience: String = "FRIENDS", // FRIENDS, PUBLIC
    val visibility: String = "PUBLIC",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class CloudProfilePostLike(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorUid: String = "",
    val visibility: String = "PUBLIC",
    val createdAt: Timestamp? = null
)

data class CloudProfilePostComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val text: String = "",
    val visibility: String = "PUBLIC",
    val createdAt: Timestamp? = null
)

data class CloudReel(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoDataUrl: String = "",
    val caption: String = "",
    val sector: String = "Centro",
    val videoUrl: String = "",
    val uploadType: String = "HTTPS", // CHUNKS or HTTPS
    val chunkCount: Int = 0,
    val mimeType: String = "video/mp4",
    val fileSizeBytes: Long = 0L,
    val durationSec: Int = 0,
    val thumbnailDataUrl: String = "",
    val ready: Boolean = true,
    val visibility: String = "PUBLIC",
    val createdAt: Timestamp? = null
)

data class CloudReelLike(
    @DocumentId val id: String = "",
    val reelId: String = "",
    val authorUid: String = "",
    val visibility: String = "PUBLIC",
    val createdAt: Timestamp? = null
)

const val MAX_REEL_FILE_SIZE_BYTES = 10L * 1024L * 1024L // 10 MB
