package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudFriendRequest
import com.example.data.cloud.CloudProfilePost
import com.example.data.cloud.CloudProfilePostComment
import com.example.data.cloud.CloudProfilePostLike
import com.example.data.cloud.CloudPublicProfile
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.PureWhite
import com.example.util.ImageCompressionHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsAndWallSheet(
    currentUid: String?,
    currentName: String,
    currentAvatarDataUrl: String,
    publicProfiles: Map<String, CloudPublicProfile>,
    friendUids: Set<String>,
    incomingRequests: List<CloudFriendRequest>,
    outgoingRequests: List<CloudFriendRequest>,
    profilePosts: List<CloudProfilePost>,
    profilePostLikes: List<CloudProfilePostLike>,
    profilePostComments: List<CloudProfilePostComment>,
    initialTab: Int = 0,
    onSendFriendRequest: (String, String) -> Unit,
    onRespondRequest: (CloudFriendRequest, Boolean) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onPublishPost: (String, String?, String, String) -> Unit,
    onDeletePost: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onAddComment: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tab by remember { mutableIntStateOf(initialTab) }

    var draftText by remember { mutableStateOf("") }
    var draftAudience by remember { mutableStateOf("FRIENDS") }
    var draftSector by remember { mutableStateOf("Centro") }
    var draftPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var isPublishing by remember { mutableStateOf(false) }
    var friendQuery by remember { mutableStateOf("") }
    var expandedCommentsPostId by remember { mutableStateOf<String?>(null) }
    var commentDraft by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) draftPhotoUri = uri
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Social · Muro y Amigos",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, "Cerrar", tint = cs.onSurfaceVariant)
                }
            }

            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Mi Muro") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Feed Amigos") })
                Tab(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    text = {
                        val pending = incomingRequests.count { it.status == "PENDING" }
                        Text(if (pending > 0) "Amigos ($pending)" else "Amigos")
                    }
                )
            }
            Spacer(Modifier.height(10.dp))

            when (tab) {
                0, 1 -> {
                    val feedItems = remember(tab, profilePosts, currentUid, friendUids) {
                        if (tab == 0) {
                            profilePosts.filter { it.authorUid == currentUid }
                        } else {
                            profilePosts.filter {
                                it.authorUid == currentUid ||
                                    it.authorUid in friendUids ||
                                    it.audience == "PUBLIC"
                            }
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (tab == 0 && currentUid != null) {
                            item {
                                Surface(
                                    color = cs.surfaceVariant.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            "¿Qué estás pensando, $currentName?",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = cs.onSurface
                                        )
                                        OutlinedTextField(
                                            value = draftText,
                                            onValueChange = { draftText = it.take(1500) },
                                            placeholder = { Text("Escribe una publicación para tu muro o amigos...") },
                                            minLines = 2,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            FilterChip(
                                                selected = draftAudience == "FRIENDS",
                                                onClick = { draftAudience = "FRIENDS" },
                                                label = { Text("Amigos") },
                                                leadingIcon = { Icon(Icons.Rounded.Group, null, Modifier.size(16.dp)) }
                                            )
                                            FilterChip(
                                                selected = draftAudience == "PUBLIC",
                                                onClick = { draftAudience = "PUBLIC" },
                                                label = { Text("Público") },
                                                leadingIcon = { Icon(Icons.Rounded.Public, null, Modifier.size(16.dp)) }
                                            )
                                            IconButton(
                                                onClick = {
                                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Rounded.AddPhotoAlternate,
                                                    "Agregar foto",
                                                    tint = if (draftPhotoUri != null) OpenGreen else cs.primary
                                                )
                                            }
                                        }
                                        Button(
                                            onClick = {
                                                if (draftText.isBlank() && draftPhotoUri == null) return@Button
                                                isPublishing = true
                                                scope.launch {
                                                    val compressed = draftPhotoUri?.let {
                                                        ImageCompressionHelper.compressUriToDataUrl(context, it).getOrNull()
                                                    }
                                                    onPublishPost(draftText, compressed, draftSector, draftAudience)
                                                    draftText = ""
                                                    draftPhotoUri = null
                                                    isPublishing = false
                                                }
                                            },
                                            enabled = !isPublishing && (draftText.isNotBlank() || draftPhotoUri != null),
                                            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                                            modifier = Modifier.fillMaxWidth().height(48.dp)
                                        ) {
                                            Text(if (isPublishing) "Publicando..." else "Publicar en mi muro")
                                        }
                                    }
                                }
                            }
                        }

                        if (feedItems.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Group,
                                    title = if (tab == 0) "Tu muro está vacío" else "Sin publicaciones aún",
                                    subtitle = if (tab == 0) "Comparte tu primera publicación con foto o estado." else "Agrega amigos para ver lo que publican en su muro."
                                )
                            }
                        } else {
                            items(feedItems, key = { it.id }) { post ->
                                val likes = profilePostLikes.filter { it.postId == post.id }
                                val likedByMe = currentUid != null && likes.any { it.authorUid == currentUid }
                                val comments = profilePostComments.filter { it.postId == post.id }
                                val showComments = expandedCommentsPostId == post.id

                                Surface(
                                    color = cs.surfaceVariant.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            UserAvatar(name = post.authorName, photoDataUrl = post.authorPhotoDataUrl, size = 38.dp)
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(post.authorName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                                Text(
                                                    if (post.audience == "PUBLIC") "Público · ${post.sector}" else "Solo amigos · ${post.sector}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = cs.onSurfaceVariant
                                                )
                                            }
                                            if (post.authorUid == currentUid) {
                                                IconButton(onClick = { onDeletePost(post.id) }) {
                                                    Icon(Icons.Rounded.Delete, "Eliminar", tint = CoralSunset)
                                                }
                                            }
                                        }
                                        if (post.text.isNotBlank()) {
                                            Text(post.text, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
                                        }
                                        if (post.photoDataUrl.isNotBlank()) {
                                            DecodedPhotoImage(
                                                photoSource = post.photoDataUrl,
                                                contentDescription = post.text.ifBlank { "Foto de publicación" },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(210.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { onToggleLike(post.id) },
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Icon(
                                                    if (likedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                    null,
                                                    tint = if (likedByMe) CoralSunset else cs.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text("${likes.size}")
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    expandedCommentsPostId = if (showComments) null else post.id
                                                    commentDraft = ""
                                                },
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text("Comentar (${comments.size})")
                                            }
                                        }
                                        if (showComments) {
                                            comments.forEach { c ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(cs.surface)
                                                        .padding(8.dp)
                                                ) {
                                                    Column {
                                                        Text(c.authorName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                                        Text(c.text, style = MaterialTheme.typography.bodySmall)
                                                    }
                                                }
                                            }
                                            if (currentUid != null) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    OutlinedTextField(
                                                        value = commentDraft,
                                                        onValueChange = { commentDraft = it.take(500) },
                                                        placeholder = { Text("Escribe un comentario...") },
                                                        singleLine = true,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    IconButton(
                                                        onClick = {
                                                            if (commentDraft.isNotBlank()) {
                                                                onAddComment(post.id, commentDraft)
                                                                commentDraft = ""
                                                            }
                                                        }
                                                    ) {
                                                        Icon(Icons.AutoMirrored.Rounded.Send, "Enviar comentario", tint = NavyDeep)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(18.dp)) }
                    }
                }

                2 -> {
                    val pendingIncoming = incomingRequests.filter { it.status == "PENDING" }
                    val pendingOutgoingUids = outgoingRequests.filter { it.status == "PENDING" }.map { it.toUid }.toSet()
                    val filteredPeople = remember(publicProfiles, friendQuery, currentUid) {
                        publicProfiles.values
                            .filter { it.uid != currentUid && it.uid.isNotBlank() }
                            .filter {
                                friendQuery.isBlank() ||
                                    it.displayName.contains(friendQuery, ignoreCase = true) ||
                                    it.occupation.contains(friendQuery, ignoreCase = true)
                            }
                            .sortedBy { it.displayName.lowercase() }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (pendingIncoming.isNotEmpty()) {
                            item {
                                Text("Solicitudes recibidas", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            items(pendingIncoming, key = { it.id }) { req ->
                                Surface(
                                    color = cs.primaryContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        UserAvatar(name = req.fromName, photoDataUrl = req.fromPhotoDataUrl, size = 38.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Text(req.fromName, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                        IconButton(onClick = { onRespondRequest(req, true) }) {
                                            Icon(Icons.Rounded.Check, "Aceptar", tint = OpenGreen)
                                        }
                                        IconButton(onClick = { onRespondRequest(req, false) }) {
                                            Icon(Icons.Rounded.Close, "Rechazar", tint = CoralSunset)
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            OutlinedTextField(
                                value = friendQuery,
                                onValueChange = { friendQuery = it },
                                placeholder = { Text("Buscar vecinos de Cumaná...") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (filteredPeople.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.PersonAdd,
                                    title = "No hay perfiles para mostrar",
                                    subtitle = "Inicia sesión para ver y agregar a otros vecinos."
                                )
                            }
                        } else {
                            items(filteredPeople, key = { it.uid }) { person ->
                                val isFriend = person.uid in friendUids
                                val isPendingOut = person.uid in pendingOutgoingUids
                                Surface(
                                    color = cs.surfaceVariant.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        UserAvatar(name = person.displayName, photoDataUrl = person.photoDataUrl, size = 40.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(person.displayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                person.occupation.ifBlank { "Vecino de Cumaná" },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = cs.onSurfaceVariant
                                            )
                                        }
                                        when {
                                            isFriend -> {
                                                IconButton(onClick = { onRemoveFriend(person.uid) }) {
                                                    Icon(Icons.Rounded.PersonRemove, "Eliminar amigo", tint = CoralSunset)
                                                }
                                            }
                                            isPendingOut -> {
                                                Text("Pendiente", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                            }
                                            else -> {
                                                IconButton(onClick = { onSendFriendRequest(person.uid, person.displayName) }) {
                                                    Icon(Icons.Rounded.PersonAdd, "Agregar amigo", tint = NavyDeep)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(18.dp)) }
                    }
                }
            }
        }
    }
}
