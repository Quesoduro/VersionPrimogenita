package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudCommentReaction
import com.example.data.cloud.CloudCommunityComment
import com.example.data.cloud.CloudGlobalChatMessage
import com.example.data.cloud.CloudPublicProfile
import com.example.data.local.CommunityPostEntity
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.util.CUMANA_SECTORS

private val QUICK_REACTIONS = listOf("👍", "❤️", "⚠️", "👏", "😂")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityCommentsSheet(
    post: CommunityPostEntity,
    comments: List<CloudCommunityComment>,
    commentReactions: List<CloudCommentReaction> = emptyList(),
    publicProfiles: Map<String, CloudPublicProfile>,
    currentUserId: String?,
    onOpenPublicProfile: (String) -> Unit,
    onSubmitComment: (String, CloudCommunityComment?) -> Unit,
    onToggleCommentLike: (CloudCommunityComment) -> Unit = {},
    onDeleteComment: (String) -> Unit,
    onReportComment: (CloudCommunityComment) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<CloudCommunityComment?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f)
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Comentarios (${comments.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        post.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = cs.onSurface)
                }
            }

            if (comments.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(32.dp))
                        Text("Sin comentarios aún", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(comments, key = { it.id }) { comment ->
                        val prof = publicProfiles[comment.authorUid]
                        val displayName = prof?.displayName?.ifBlank { null } ?: comment.authorName
                        val avatar = prof?.photoDataUrl?.ifBlank { null } ?: comment.authorPhotoDataUrl
                        val isMine = currentUserId != null && comment.authorUid == currentUserId
                        val reactionsForComment = commentReactions.filter { it.commentId == comment.id }
                        val likeCount = reactionsForComment.size
                        val isLiked = currentUserId != null && reactionsForComment.any { it.authorId == currentUserId }
                        val isReply = !comment.replyToCommentId.isNullOrBlank() || !comment.replyToAuthor.isNullOrBlank()

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = if (isReply) 20.dp else 0.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(cs.surface)
                                .border(1.dp, if (isReply) cs.outline.copy(alpha = 0.7f) else cs.outline, RoundedCornerShape(14.dp))
                                .padding(start = 10.dp, end = 4.dp, top = 10.dp, bottom = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                UserAvatar(
                                    name = displayName,
                                    photoDataUrl = avatar,
                                    size = if (isReply) 28.dp else 34.dp,
                                    onClick = { onOpenPublicProfile(comment.authorUid) }
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = cs.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { onOpenPublicProfile(comment.authorUid) }
                                    )
                                    if (!comment.replyToAuthor.isNullOrBlank() && !comment.replyToText.isNullOrBlank()) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(cs.surfaceVariant)
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                "En respuesta a ${comment.replyToAuthor}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CoralSunset,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                comment.replyToText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = cs.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Text(
                                        comment.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = cs.onSurface
                                    )
                                }
                                if (isMine) {
                                    IconButton(onClick = { onDeleteComment(comment.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = CoralDeep, modifier = Modifier.size(16.dp))
                                    }
                                } else {
                                    IconButton(onClick = { onReportComment(comment) }) {
                                        Icon(Icons.Rounded.Flag, contentDescription = "Reportar", tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = if (isReply) 32.dp else 38.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { onToggleCommentLike(comment) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("comment_like_${comment.id}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = if (isLiked) "Quitar me gusta" else "Me gusta",
                                        tint = if (isLiked) CoralDeep else cs.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (likeCount > 0) "$likeCount" else "Me gusta",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isLiked) CoralDeep else cs.onSurfaceVariant,
                                        fontWeight = if (isLiked) FontWeight.Bold else FontWeight.Medium
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { replyTarget = comment }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("comment_reply_${comment.id}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Reply,
                                        contentDescription = "Responder comentario",
                                        tint = cs.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Responder",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val activeReply = replyTarget
            if (activeReply != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(cs.surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Respondiendo a ${publicProfiles[activeReply.authorUid]?.displayName?.ifBlank { null } ?: activeReply.authorName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CoralSunset,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            activeReply.text,
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { replyTarget = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cancelar respuesta", tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = {
                        Text(
                            if (activeReply != null) "Escribe tu respuesta..."
                            else "Escribe un comentario..."
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("community_comment_input")
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ChickYellow)
                        .clickable {
                            if (draft.isNotBlank()) {
                                onSubmitComment(draft, activeReply)
                                draft = ""
                                replyTarget = null
                            }
                        }
                        .testTag("community_comment_send"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar", tint = NavyDeep)
                }
            }
        }
    }
}

@Composable
fun GlobalChatTab(
    messages: List<CloudGlobalChatMessage>,
    publicProfiles: Map<String, CloudPublicProfile>,
    currentUserId: String?,
    isModerator: Boolean = false,
    isSending: Boolean = false,
    onOpenPublicProfile: (String) -> Unit,
    onSendMessage: (String, CloudGlobalChatMessage?, Uri?, String?) -> Unit,
    onToggleReaction: (CloudGlobalChatMessage, String) -> Unit = { _, _ -> },
    onTogglePin: (CloudGlobalChatMessage) -> Unit = {},
    onDeleteMessage: (String) -> Unit,
    onReportMessage: (CloudGlobalChatMessage) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var draft by remember { mutableStateOf("") }
    var selectedSector by remember { mutableStateOf("Toda Cumaná") }
    var replyTarget by remember { mutableStateOf<CloudGlobalChatMessage?>(null) }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var reactionPickerForId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) selectedPhotoUri = uri }

    val visibleMessages = remember(messages, selectedSector) {
        if (selectedSector == "Toda Cumaná") messages
        else messages.filter { it.sector.equals(selectedSector, ignoreCase = true) }
    }

    val pinnedMessage = remember(visibleMessages) { visibleMessages.lastOrNull { it.pinned } }

    // @mention suggestions when typing '@'
    val mentionQuery = remember(draft) {
        val lastAt = draft.lastIndexOf('@')
        if (lastAt >= 0) {
            val after = draft.substring(lastAt + 1)
            if (!after.contains(' ')) after.lowercase() else null
        } else null
    }
    val mentionCandidates = remember(mentionQuery, publicProfiles, messages) {
        if (mentionQuery == null) emptyList()
        else {
            val names = (publicProfiles.values.map { it.displayName } + messages.map { it.authorName })
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()
            names.filter { mentionQuery.isEmpty() || it.lowercase().contains(mentionQuery) }.take(6)
        }
    }

    LaunchedEffect(visibleMessages.size) {
        if (visibleMessages.isNotEmpty()) {
            listState.animateScrollToItem(visibleMessages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
            .padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Sector channel filter strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (listOf("Toda Cumaná") + CUMANA_SECTORS.drop(1)).forEach { sec ->
                CategoryHeaderChip(
                    label = sec,
                    selected = selectedSector == sec,
                    onClick = { selectedSector = sec },
                    accentSelected = ChickYellow,
                    contentSelected = NavyDeep
                )
            }
        }

        // Moderator Pinned Announcement Banner
        if (pinnedMessage != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cs.tertiaryContainer)
                    .border(1.dp, ChickYellow, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.PushPin, contentDescription = null, tint = cs.onTertiaryContainer, modifier = Modifier.size(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Aviso fijado · ${pinnedMessage.authorName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onTertiaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        pinnedMessage.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onTertiaryContainer,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isModerator) {
                    IconButton(onClick = { onTogglePin(pinnedMessage) }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Desfijar", tint = cs.onTertiaryContainer, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        if (visibleMessages.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.Forum,
                    title = if (selectedSector == "Toda Cumaná") "Chat global vacío" else "Sin mensajes en $selectedSector",
                    subtitle = ""
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(visibleMessages, key = { it.id }) { msg ->
                    val isMine = currentUserId != null && msg.authorUid == currentUserId
                    val prof = publicProfiles[msg.authorUid]
                    val displayName = prof?.displayName?.ifBlank { null } ?: msg.authorName
                    val avatar = prof?.photoDataUrl?.ifBlank { null } ?: msg.authorPhotoDataUrl
                    val badge = prof?.badge?.ifBlank { null } ?: msg.authorBadge
                    val reactions = msg.reactions.orEmpty()

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                    ) {
                        Row(
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            if (!isMine) {
                                UserAvatar(
                                    name = displayName,
                                    photoDataUrl = avatar,
                                    size = 32.dp,
                                    onClick = { onOpenPublicProfile(msg.authorUid) }
                                )
                                Spacer(Modifier.width(6.dp))
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth(0.80f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isMine) NavyDeep else cs.surface)
                                    .border(
                                        width = if (msg.pinned) 1.5.dp else if (isMine) 0.dp else 1.dp,
                                        color = if (msg.pinned) ChickYellow else cs.outline,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMine) ChickYellow else cs.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { onOpenPublicProfile(msg.authorUid) }
                                    )
                                    if (!badge.isNullOrBlank()) {
                                        Text(
                                            text = badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NavyDeep,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(ChickYellowSoft)
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                    if (!msg.sector.isNullOrBlank()) {
                                        Text(
                                            text = msg.sector,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isMine) ChickYellow else cs.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(if (isMine) PureWhite.copy(alpha = 0.14f) else cs.surfaceVariant)
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Reply,
                                        contentDescription = "Responder",
                                        tint = if (isMine) PureWhite.copy(alpha = 0.72f) else cs.onSurfaceVariant,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { replyTarget = msg }
                                    )
                                    if (isModerator) {
                                        Icon(
                                            imageVector = Icons.Rounded.PushPin,
                                            contentDescription = if (msg.pinned) "Desfijar" else "Fijar",
                                            tint = if (msg.pinned) ChickYellow else (if (isMine) PureWhite.copy(alpha = 0.65f) else cs.onSurfaceVariant),
                                            modifier = Modifier
                                                .size(15.dp)
                                                .clickable { onTogglePin(msg) }
                                        )
                                    }
                                    if (isMine) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Eliminar",
                                            tint = PureWhite.copy(alpha = 0.7f),
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { onDeleteMessage(msg.id) }
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Flag,
                                            contentDescription = "Reportar",
                                            tint = cs.onSurfaceVariant,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { onReportMessage(msg) }
                                        )
                                    }
                                }

                                // Quoted Reply block
                                if (!msg.replyToAuthor.isNullOrBlank()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isMine) PureWhite.copy(alpha = 0.14f) else cs.surfaceVariant)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = msg.replyToAuthor,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isMine) ChickYellow else CoralSunset,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = msg.replyToText.orEmpty(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isMine) PureWhite.copy(alpha = 0.85f) else cs.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (!msg.photoDataUrl.isNullOrBlank()) {
                                    DecodedPhotoImage(
                                        photoSource = msg.photoDataUrl,
                                        contentDescription = "Foto en chat global",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 10f)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                }

                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isMine) PureWhite else cs.onSurface
                                )

                                // Reaction pills + add button
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    reactions.filterValues { it.isNotEmpty() }.forEach { (emoji, users) ->
                                        val mine = currentUserId != null && currentUserId in users
                                        Text(
                                            text = "$emoji ${users.size}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (mine) NavyDeep else (if (isMine) PureWhite else cs.onSurface),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(if (mine) ChickYellow else (if (isMine) PureWhite.copy(alpha = 0.16f) else cs.surfaceVariant))
                                                .clickable { onToggleReaction(msg, emoji) }
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = if (reactionPickerForId == msg.id) "×" else "😊+",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMine) PureWhite.copy(alpha = 0.78f) else cs.onSurfaceVariant,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (isMine) PureWhite.copy(alpha = 0.12f) else cs.surfaceVariant)
                                            .clickable {
                                                reactionPickerForId = if (reactionPickerForId == msg.id) null else msg.id
                                            }
                                            .padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        if (reactionPickerForId == msg.id) {
                            Row(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(cs.surface)
                                    .border(1.dp, cs.outline, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                QUICK_REACTIONS.forEach { emoji ->
                                    Text(
                                        text = emoji,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable {
                                                onToggleReaction(msg, emoji)
                                                reactionPickerForId = null
                                            }
                                            .padding(4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // @mention autocomplete strip
        if (mentionCandidates.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                mentionCandidates.forEach { candidate ->
                    val token = candidate.split(" ").firstOrNull().orEmpty().ifBlank { candidate }
                    CategoryHeaderChip(
                        label = "@$token",
                        selected = false,
                        onClick = {
                            val idx = draft.lastIndexOf('@')
                            if (idx >= 0) {
                                draft = draft.substring(0, idx) + "@$token "
                            }
                        }
                    )
                }
            }
        }

        // Reply-to preview bar
        val activeReply = replyTarget
        if (activeReply != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(cs.surfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Respondiendo a ${activeReply.authorName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoralSunset,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        activeReply.text,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = { replyTarget = null }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cancelar respuesta", tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Selected quick photo preview
        val activePhoto = selectedPhotoUri
        if (activePhoto != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(cs.surfaceVariant)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DecodedPhotoImage(
                    photoSource = activePhoto.toString(),
                    contentDescription = "Foto lista",
                    bypassDataSaver = true,
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp))
                )
                Text("Foto lista para enviar", style = MaterialTheme.typography.labelMedium, color = cs.onSurface, modifier = Modifier.weight(1f))
                IconButton(onClick = { selectedPhotoUri = null }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Quitar foto", tint = cs.onSurfaceVariant)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.testTag("global_chat_photo_button")
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Adjuntar foto rápida", tint = cs.onSurface)
            }
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Escribe o usa @nombre...") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("global_chat_input")
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ChickYellow)
                    .clickable(enabled = !isSending) {
                        if (draft.isNotBlank() || selectedPhotoUri != null) {
                            val sec = if (selectedSector == "Toda Cumaná") null else selectedSector
                            onSendMessage(draft, replyTarget, selectedPhotoUri, sec)
                            draft = ""
                            replyTarget = null
                            selectedPhotoUri = null
                        }
                    }
                    .testTag("global_chat_send"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar mensaje global", tint = NavyDeep)
            }
        }
    }
}
