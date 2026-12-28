package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.cloud.CloudChatMessage
import com.example.data.cloud.CloudChatThread
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.PureWhite
import com.example.util.AudioNoteHelper
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatInboxSheet(
    threads: List<CloudChatThread>,
    activeThread: CloudChatThread?,
    messages: List<CloudChatMessage>,
    currentUserId: String?,
    isSendingMedia: Boolean = false,
    blockedUserIds: Set<String> = emptySet(),
    mutedThreadIds: Set<String> = emptySet(),
    userLat: Double = 10.45397,
    userLng: Double = -64.18256,
    onSelectThread: (CloudChatThread?) -> Unit,
    onSendMessage: (String, String?, Uri?, String?, Int?, Double?, Double?, String?) -> Unit,
    onTypingChanged: (String) -> Unit = {},
    onSubmitMarketRating: (CloudChatThread, Int, String) -> Unit = { _, _, _ -> },
    onToggleArchive: (String, Boolean) -> Unit = { _, _ -> },
    onToggleMute: (String) -> Unit = {},
    onOpenPinOnMap: (Double, Double) -> Unit = { _, _ -> },
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var messageDraft by remember { mutableStateOf("") }
    var offerDraft by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var showRateDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showArchived by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }

    val isRecording by AudioNoteHelper.isRecording.collectAsStateWithLifecycle()
    val playingMsgId by AudioNoteHelper.playingMessageId.collectAsStateWithLifecycle()

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) selectedPhotoUri = uri }

    val audioPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            AudioNoteHelper.startRecording(context)
                .onFailure { Toast.makeText(context, it.localizedMessage ?: "No se pudo grabar", Toast.LENGTH_SHORT).show() }
        } else {
            Toast.makeText(context, "Activa el permiso de micrófono para enviar audios", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSeconds = 0
            while (recordingSeconds < AudioNoteHelper.MAX_DURATION_SEC) {
                delay(1000L)
                recordingSeconds += 1
            }
            if (AudioNoteHelper.isRecording.value) {
                AudioNoteHelper.stopRecordingAndEncode()
                    .onSuccess { note ->
                        onSendMessage("", null, null, note.dataUrl, note.durationSec, null, null, null)
                    }
                    .onFailure {
                        Toast.makeText(context, it.localizedMessage ?: "Audio cancelado", Toast.LENGTH_SHORT).show()
                    }
            }
        } else {
            recordingSeconds = 0
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            AudioNoteHelper.stopRecordingAndDiscard()
            AudioNoteHelper.stopPlayback()
        }
    }

    val nowMs = System.currentTimeMillis()
    val peerUid = activeThread?.participants?.firstOrNull { it != currentUserId }
    val peerTyping = peerUid != null && (activeThread.typingBy?.get(peerUid)?.toDate()?.time ?: 0L).let { ts ->
        ts > 0L && (nowMs - ts) < 12_000L
    }
    val peerReadMs = peerUid?.let { activeThread?.lastReadBy?.get(it)?.toDate()?.time } ?: 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (activeThread != null) {
                        IconButton(onClick = { onSelectThread(null) }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver a mensajes", tint = cs.onSurface)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            activeThread?.contextTitle ?: "Mensajes y ofertas",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        if (activeThread != null) {
                            val peerLabel = if (activeThread.participants.firstOrNull() == currentUserId) activeThread.ownerName else activeThread.peerName
                            Text(
                                text = if (peerTyping) "Escribiendo..." else peerLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (peerTyping) OpenGreen else cs.onSurfaceVariant,
                                fontWeight = if (peerTyping) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
                if (activeThread != null) {
                    val isMuted = activeThread.id in mutedThreadIds
                    val isArchived = currentUserId != null && activeThread.archivedBy.orEmpty().contains(currentUserId)
                    IconButton(onClick = { onToggleMute(activeThread.id) }, modifier = Modifier.testTag("chat_mute_button")) {
                        Icon(
                            imageVector = if (isMuted) Icons.Rounded.NotificationsOff else Icons.Rounded.NotificationsActive,
                            contentDescription = if (isMuted) "Activar notificaciones" else "Silenciar chat",
                            tint = if (isMuted) CoralDeep else cs.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            onToggleArchive(activeThread.id, !isArchived)
                            if (!isArchived) onSelectThread(null)
                        },
                        modifier = Modifier.testTag("chat_archive_button")
                    ) {
                        Icon(
                            imageVector = if (isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                            contentDescription = if (isArchived) "Desarchivar" else "Archivar",
                            tint = cs.onSurfaceVariant
                        )
                    }
                    if (activeThread.contextType == "MARKET") {
                        OutlinedButton(
                            onClick = { showRateDialog = true },
                            modifier = Modifier.height(48.dp).testTag("chat_rate_market_button")
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = ChickYellow, modifier = Modifier.size(16.dp))
                            Text("Calificar", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = cs.onSurface)
                }
            }

            if (activeThread == null) {
                val visibleThreads = remember(threads, blockedUserIds, showArchived, currentUserId) {
                    threads.filter { t ->
                        val peer = t.participants.firstOrNull { it != currentUserId }
                        val notBlocked = peer == null || peer !in blockedUserIds
                        val archivedForMe = currentUserId != null && t.archivedBy.orEmpty().contains(currentUserId)
                        notBlocked && (archivedForMe == showArchived)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryHeaderChip("Activos", !showArchived, { showArchived = false }, accentSelected = NavyDeep)
                    CategoryHeaderChip("Archivados", showArchived, { showArchived = true }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                }
                if (visibleThreads.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(cs.surface)
                            .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = null, tint = cs.onSurface, modifier = Modifier.size(34.dp))
                        Text(if (showArchived) "Sin chats archivados" else "Sin mensajes", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(visibleThreads, key = { it.id }) { thread ->
                            val updatedMs = thread.updatedAt?.toDate()?.time ?: 0L
                            val myReadMs = currentUserId?.let { thread.lastReadBy?.get(it)?.toDate()?.time } ?: 0L
                            val isUnread = currentUserId != null && thread.lastSenderId != currentUserId && updatedMs > myReadMs

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(cs.surface)
                                    .border(
                                        width = if (isUnread) 1.5.dp else 1.dp,
                                        color = if (isUnread) CoralSunset else cs.outline,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onSelectThread(thread) }
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(
                                        when (thread.contextType) {
                                            "CLASSIFIED" -> "Clasificado"
                                            "MARKET" -> "Mercado"
                                            "JOB_OFFER" -> "Empleo"
                                            "DIRECT" -> "Directo"
                                            else -> "Negocio"
                                        },
                                        NavySoft,
                                        NavyDeep
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (!thread.offerAmount.isNullOrBlank()) {
                                            StatusPill("Oferta ${thread.offerAmount}", ChickYellowSoft, NavyDeep)
                                        }
                                        if (isUnread) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(CoralDeep)
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Text("Nuevo", style = MaterialTheme.typography.labelSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                Text(thread.contextTitle, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                Text(
                                    thread.lastMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isUnread) cs.onSurface else cs.onSurfaceVariant,
                                    fontWeight = if (isUnread) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        val isMine = msg.senderId == currentUserId
                        val msgMs = msg.createdAt?.toDate()?.time ?: 0L
                        val seenByPeer = isMine && peerReadMs > 0L && peerReadMs >= msgMs

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth(0.82f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isMine) NavyDeep else cs.surface)
                                    .border(
                                        width = if (isMine) 0.dp else 1.dp,
                                        color = cs.outline,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (!msg.offerAmount.isNullOrBlank()) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(ChickYellow)
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(12.dp))
                                        Text(
                                            "Oferta: ${msg.offerAmount}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NavyDeep,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                if (!msg.photoDataUrl.isNullOrBlank()) {
                                    DecodedPhotoImage(
                                        photoSource = msg.photoDataUrl,
                                        contentDescription = "Foto en chat privado",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(4f / 3f)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                if (!msg.audioDataUrl.isNullOrBlank()) {
                                    val isPlaying = playingMsgId == msg.id
                                    val sec = msg.audioDurationSec ?: 1
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (isMine) PureWhite.copy(alpha = 0.16f) else cs.surfaceVariant)
                                            .clickable {
                                                AudioNoteHelper.togglePlayback(
                                                    context = context,
                                                    messageId = msg.id,
                                                    dataUrl = msg.audioDataUrl,
                                                    onError = { errMsg ->
                                                        Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
                                                    }
                                                )
                                                    .onFailure {
                                                        Toast.makeText(context, it.localizedMessage ?: "No se pudo reproducir el audio", Toast.LENGTH_SHORT).show()
                                                    }
                                            }
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                            .testTag("chat_audio_play_${msg.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                            contentDescription = if (isPlaying) "Detener audio" else "Reproducir audio",
                                            tint = if (isMine) ChickYellow else NavyDeep,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.GraphicEq,
                                            contentDescription = null,
                                            tint = if (isMine) PureWhite.copy(alpha = 0.85f) else cs.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Audio · 0:${sec.toString().padStart(2, '0')}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isMine) PureWhite else cs.onSurface
                                        )
                                    }
                                }
                                if (msg.pinLat != null && msg.pinLng != null) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isMine) ChickYellow else NavySoft)
                                            .clickable { onOpenPinOnMap(msg.pinLat, msg.pinLng) }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(18.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(msg.pinLabel?.ifBlank { null } ?: "Punto de entrega en el mapa", style = MaterialTheme.typography.labelMedium, color = NavyDeep, fontWeight = FontWeight.Bold)
                                            Text("Tocar para abrir en el mapa", style = MaterialTheme.typography.labelSmall, color = NavyDeep.copy(alpha = 0.78f))
                                        }
                                    }
                                }
                                if (msg.text.isNotBlank()) {
                                    Text(
                                        msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isMine) PureWhite else cs.onSurface
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        msg.senderName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMine) PureWhite.copy(alpha = 0.72f) else cs.onSurfaceVariant
                                    )
                                    if (isMine) {
                                        Icon(
                                            imageVector = if (seenByPeer) Icons.Rounded.DoneAll else Icons.Rounded.Done,
                                            contentDescription = if (seenByPeer) "Visto" else "Enviado",
                                            tint = if (seenByPeer) ChickYellow else PureWhite.copy(alpha = 0.7f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                modifier = Modifier.size(46.dp).clip(RoundedCornerShape(8.dp))
                            )
                            Text(
                                "Foto lista para enviar",
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { selectedPhotoUri = null }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Quitar foto", tint = cs.onSurfaceVariant)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = offerDraft,
                        onValueChange = { offerDraft = it },
                        label = { Text("Oferta opcional ($)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isRecording) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CoralDeep.copy(alpha = 0.14f))
                                .border(1.dp, CoralDeep, RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = null, tint = CoralDeep, modifier = Modifier.size(20.dp))
                            Text(
                                "Grabando 0:${recordingSeconds.toString().padStart(2, '0')} / 0:${AudioNoteHelper.MAX_DURATION_SEC}",
                                style = MaterialTheme.typography.labelLarge,
                                color = CoralDeep,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { AudioNoteHelper.stopRecordingAndDiscard() }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Cancelar audio", tint = cs.onSurfaceVariant)
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CoralDeep)
                                    .clickable {
                                        AudioNoteHelper.stopRecordingAndEncode()
                                            .onSuccess { note ->
                                                onSendMessage(messageDraft, offerDraft.ifBlank { null }, null, note.dataUrl, note.durationSec, null, null, null)
                                                messageDraft = ""
                                                offerDraft = ""
                                            }
                                            .onFailure {
                                                Toast.makeText(context, it.localizedMessage ?: "Audio muy corto", Toast.LENGTH_SHORT).show()
                                            }
                                    }
                                    .testTag("chat_audio_send_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar audio", tint = PureWhite)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.testTag("chat_photo_button")
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Adjuntar foto", tint = cs.onSurface)
                            }
                            IconButton(
                                onClick = { showPinDialog = true },
                                modifier = Modifier.testTag("chat_pin_button")
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = "Enviar ubicación de encuentro", tint = OpenGreen)
                            }
                            IconButton(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        AudioNoteHelper.startRecording(context)
                                            .onFailure { Toast.makeText(context, "No se pudo iniciar la grabación", Toast.LENGTH_SHORT).show() }
                                    } else {
                                        audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                modifier = Modifier.testTag("chat_mic_button")
                            ) {
                                Icon(Icons.Rounded.Mic, contentDescription = "Grabar nota de voz", tint = CoralSunset)
                            }
                            OutlinedTextField(
                                value = messageDraft,
                                onValueChange = {
                                    messageDraft = it
                                    onTypingChanged(it)
                                },
                                placeholder = { Text("Mensaje...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("chat_message_input")
                            )
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ChickYellow)
                                    .clickable(enabled = !isSendingMedia) {
                                        if (messageDraft.isNotBlank() || offerDraft.isNotBlank() || selectedPhotoUri != null) {
                                            onSendMessage(
                                                messageDraft.ifBlank {
                                                    if (offerDraft.isNotBlank()) "Envío una oferta de $offerDraft" else ""
                                                },
                                                offerDraft.ifBlank { null },
                                                selectedPhotoUri,
                                                null,
                                                null,
                                                null,
                                                null,
                                                null
                                            )
                                            messageDraft = ""
                                            offerDraft = ""
                                            selectedPhotoUri = null
                                        }
                                    }
                                    .testTag("chat_send_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSendingMedia) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = NavyDeep)
                                } else {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar mensaje", tint = NavyDeep)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }

    if (showPinDialog && activeThread != null) {
        var pinLabel by remember { mutableStateOf("Punto de entrega en Cumaná") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Enviar pin de ubicación") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Se compartirá tu ubicación aproximada (${String.format("%.4f", userLat)}, ${String.format("%.4f", userLng)}) para coordinar una entrega segura.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = pinLabel,
                        onValueChange = { pinLabel = it },
                        label = { Text("Referencia del encuentro") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSendMessage("📍 Ubicación compartida: ${pinLabel.ifBlank { "Punto de entrega" }}", null, null, null, null, userLat, userLng, pinLabel.ifBlank { "Punto de entrega" })
                        showPinDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OpenGreen, contentColor = PureWhite)
                ) {
                    Text("Enviar pin")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showRateDialog && activeThread != null) {
        var stars by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showRateDialog = false },
            title = { Text("Calificar trato en Mercado") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { value ->
                            IconButton(onClick = { stars = value }) {
                                Icon(
                                    imageVector = if (value <= stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "$value estrellas",
                                    tint = ChickYellow
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Comentario breve") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitMarketRating(activeThread, stars, comment.ifBlank { "Buen trato en Mercado." })
                        showRateDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite)
                ) {
                    Text("Enviar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRateDialog = false }) { Text("Cancelar") }
            }
        )
    }
}
