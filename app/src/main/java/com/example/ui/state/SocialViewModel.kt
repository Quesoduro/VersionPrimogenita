package com.example.ui.state

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.cloud.CloudFriendRequest
import com.example.data.cloud.CloudFriendship
import com.example.data.cloud.CloudProfilePost
import com.example.data.cloud.CloudProfilePostComment
import com.example.data.cloud.CloudProfilePostLike
import com.example.data.cloud.CloudReel
import com.example.data.cloud.CloudReelLike
import com.example.data.cloud.MAX_REEL_FILE_SIZE_BYTES
import com.example.data.cloud.SocialRepository
import com.example.util.ReelChunkManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class SocialViewModel(application: Application) : AndroidViewModel(application) {

    private val auth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        application.getString(R.string.firestore_database_id)
    )
    private val repo = SocialRepository(db)
    private val listeners = mutableListOf<ListenerRegistration>()

    private val _incomingRequests = MutableStateFlow<List<CloudFriendRequest>>(emptyList())
    val incomingRequests: StateFlow<List<CloudFriendRequest>> = _incomingRequests.asStateFlow()

    private val _outgoingRequests = MutableStateFlow<List<CloudFriendRequest>>(emptyList())
    val outgoingRequests: StateFlow<List<CloudFriendRequest>> = _outgoingRequests.asStateFlow()

    private val _friendships = MutableStateFlow<List<CloudFriendship>>(emptyList())
    val friendships: StateFlow<List<CloudFriendship>> = _friendships.asStateFlow()

    private val _profilePosts = MutableStateFlow<List<CloudProfilePost>>(emptyList())
    val profilePosts: StateFlow<List<CloudProfilePost>> = _profilePosts.asStateFlow()

    private val _profilePostLikes = MutableStateFlow<List<CloudProfilePostLike>>(emptyList())
    val profilePostLikes: StateFlow<List<CloudProfilePostLike>> = _profilePostLikes.asStateFlow()

    private val _profilePostComments = MutableStateFlow<List<CloudProfilePostComment>>(emptyList())
    val profilePostComments: StateFlow<List<CloudProfilePostComment>> = _profilePostComments.asStateFlow()

    private val _reels = MutableStateFlow<List<CloudReel>>(emptyList())
    val reels: StateFlow<List<CloudReel>> = _reels.asStateFlow()

    private val _reelLikes = MutableStateFlow<List<CloudReelLike>>(emptyList())
    val reelLikes: StateFlow<List<CloudReelLike>> = _reelLikes.asStateFlow()

    private val _reelUploadProgress = MutableStateFlow<Float?>(null)
    val reelUploadProgress: StateFlow<Float?> = _reelUploadProgress.asStateFlow()

    private val _isUploadingReel = MutableStateFlow(false)
    val isUploadingReel: StateFlow<Boolean> = _isUploadingReel.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        stopListeners()
        val uid = firebaseAuth.currentUser?.uid
        if (!uid.isNullOrBlank()) startListeners(uid)
    }

    init {
        auth.addAuthStateListener(authListener)
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }?.let { startListeners(it) }
    }

    private fun startListeners(myUid: String) {
        listeners += repo.listenIncomingRequests(myUid) { _incomingRequests.value = it }
        listeners += repo.listenOutgoingRequests(myUid) { _outgoingRequests.value = it }
        listeners += repo.listenFriendships(myUid) { _friendships.value = it }
        listeners += repo.listenProfilePosts { _profilePosts.value = it }
        listeners += repo.listenProfilePostLikes { _profilePostLikes.value = it }
        listeners += repo.listenProfilePostComments { _profilePostComments.value = it }
        listeners += repo.listenReels { _reels.value = it }
        listeners += repo.listenReelLikes { _reelLikes.value = it }
    }

    private fun stopListeners() {
        listeners.forEach { runCatching { it.remove() } }
        listeners.clear()
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
        stopListeners()
        super.onCleared()
    }

    fun friendUids(myUid: String?): Set<String> {
        if (myUid.isNullOrBlank()) return emptySet()
        return _friendships.value.flatMap { it.users }.filter { it != myUid }.toSet()
    }

    fun sendFriendRequest(
        fromName: String,
        fromPhotoDataUrl: String,
        toUid: String,
        toName: String,
        onDone: (String) -> Unit
    ) {
        val myUid = auth.currentUser?.uid ?: return onDone("Inicia sesión con Google primero.")
        viewModelScope.launch {
            repo.sendFriendRequest(myUid, fromName, fromPhotoDataUrl, toUid, toName)
                .onSuccess { onDone("Solicitud de amistad enviada a $toName") }
                .onFailure { onDone("No se pudo enviar: ${it.localizedMessage ?: "error"}") }
        }
    }

    fun respondFriendRequest(req: CloudFriendRequest, accept: Boolean, onDone: (String) -> Unit) {
        viewModelScope.launch {
            repo.respondFriendRequest(req, accept)
                .onSuccess { onDone(if (accept) "Ahora son amigos con ${req.fromName}" else "Solicitud rechazada") }
                .onFailure { onDone("Error al responder solicitud.") }
        }
    }

    fun removeFriend(friendUid: String, onDone: (String) -> Unit) {
        val myUid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repo.removeFriend(myUid, friendUid)
                .onSuccess { onDone("Amigo eliminado") }
                .onFailure { onDone("No se pudo eliminar.") }
        }
    }

    fun publishProfilePost(
        authorName: String,
        authorPhotoDataUrl: String,
        text: String,
        photoDataUrl: String?,
        sector: String,
        audience: String,
        onDone: (String) -> Unit
    ) {
        val myUid = auth.currentUser?.uid ?: return onDone("Inicia sesión con Google para publicar.")
        viewModelScope.launch {
            repo.publishProfilePost(myUid, authorName, authorPhotoDataUrl, text, photoDataUrl, sector, audience)
                .onSuccess { onDone("Publicación compartida en tu muro") }
                .onFailure { onDone("No se pudo publicar: ${it.localizedMessage ?: "error"}") }
        }
    }

    fun deleteProfilePost(postId: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            repo.deleteProfilePost(postId)
                .onSuccess { onDone("Publicación eliminada") }
                .onFailure { onDone("No se pudo eliminar.") }
        }
    }

    fun toggleProfilePostLike(postId: String) {
        val myUid = auth.currentUser?.uid ?: return
        val liked = _profilePostLikes.value.any { it.postId == postId && it.authorUid == myUid }
        viewModelScope.launch {
            repo.toggleProfilePostLike(postId, myUid, liked)
        }
    }

    fun addProfilePostComment(postId: String, authorName: String, text: String, onDone: (String) -> Unit) {
        val myUid = auth.currentUser?.uid ?: return onDone("Inicia sesión para comentar.")
        viewModelScope.launch {
            repo.addProfilePostComment(postId, myUid, authorName, text)
                .onSuccess { onDone("Comentario publicado") }
                .onFailure { onDone("No se pudo comentar.") }
        }
    }

    fun getVideoSizeBytes(context: Context, uri: Uri): Long {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getLong(0) else -1L
            } ?: -1L
        }.getOrDefault(-1L)
    }

    fun uploadDirectReel(
        context: Context,
        uri: Uri,
        authorName: String,
        authorPhotoDataUrl: String,
        caption: String,
        sector: String,
        onDone: (Boolean, String) -> Unit
    ) {
        val myUid = auth.currentUser?.uid ?: return onDone(false, "Inicia sesión para subir Reels.")
        if (_isUploadingReel.value) return
        _isUploadingReel.value = true
        _reelUploadProgress.value = 0.02f
        viewModelScope.launch {
            val preparedResult = ReelChunkManager.prepareVideo(context, uri)
            val prepared = preparedResult.getOrElse { err ->
                _isUploadingReel.value = false
                _reelUploadProgress.value = null
                onDone(false, err.localizedMessage ?: "No se pudo leer el video.")
                return@launch
            }
            if (prepared.fileSizeBytes > MAX_REEL_FILE_SIZE_BYTES) {
                _isUploadingReel.value = false
                _reelUploadProgress.value = null
                onDone(false, "Máximo 10 MB por video.")
                return@launch
            }
            repo.uploadChunkedReel(
                authorUid = myUid,
                authorName = authorName,
                authorPhotoDataUrl = authorPhotoDataUrl,
                caption = caption,
                sector = sector,
                prepared = prepared,
                onProgress = { p -> _reelUploadProgress.value = p }
            ).onSuccess {
                _isUploadingReel.value = false
                _reelUploadProgress.value = null
                onDone(true, "Reel publicado")
            }.onFailure { err ->
                _isUploadingReel.value = false
                _reelUploadProgress.value = null
                onDone(false, err.localizedMessage ?: "No se pudo subir el Reel.")
            }
        }
    }

    suspend fun resolveReelVideoFile(context: Context, reel: CloudReel): Result<File> = runCatching {
        val cached = ReelChunkManager.getCachedReelFile(context, reel.id)
        if (cached.exists() && cached.length() > 0L) {
            return@runCatching cached
        }
        val chunks = repo.fetchReelChunks(reel.id).getOrThrow()
        if (chunks.isEmpty()) throw IllegalStateException("Video no disponible.")
        ReelChunkManager.writeChunksToCache(context, reel.id, chunks)
    }

    fun deleteReel(reelId: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            repo.deleteReel(reelId)
                .onSuccess { onDone("Reel eliminado") }
                .onFailure { onDone("No se pudo eliminar.") }
        }
    }

    fun toggleReelLike(reelId: String) {
        val myUid = auth.currentUser?.uid ?: return
        val liked = _reelLikes.value.any { it.reelId == reelId && it.authorUid == myUid }
        viewModelScope.launch {
            repo.toggleReelLike(reelId, myUid, liked)
        }
    }
}
