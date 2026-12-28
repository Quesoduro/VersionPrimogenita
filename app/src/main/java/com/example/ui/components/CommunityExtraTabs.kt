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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.cloud.ActivityFeedItem
import com.example.data.cloud.CloudCommunityPoll
import com.example.data.cloud.CloudLostAndFound
import com.example.data.cloud.CloudPollVote
import com.example.data.cloud.CloudPublicProfile
import com.example.data.cloud.ContributorRankEntry
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.NightCoralSoft
import com.example.ui.theme.NightGreenSoft
import com.example.ui.theme.NightYellowSoft
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.OpenGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WhatsAppGreen
import com.example.util.CUMANA_SECTORS
import com.example.util.DeviceActions
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val LOST_FOUND_FILTERS = listOf(
    "TODOS" to "Todo",
    "MASCOTA" to "Mascotas",
    "OBJETO" to "Objetos",
    "MEDICINA" to "Medicinas",
    "DONACION" to "Donaciones"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LostAndFoundTab(
    items: List<CloudLostAndFound>,
    publicProfiles: Map<String, CloudPublicProfile>,
    currentUserId: String?,
    isModerator: Boolean,
    isPublishing: Boolean,
    onOpenPublicProfile: (String) -> Unit,
    onChatAuthor: (CloudLostAndFound) -> Unit,
    onToggleStatus: (CloudLostAndFound) -> Unit,
    onDeleteItem: (String) -> Unit,
    onReportItem: (CloudLostAndFound) -> Unit,
    onPublishItem: (String, String, String, String, String?, Uri?) -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    var categoryFilter by remember { mutableStateOf("TODOS") }
    var showComposer by remember { mutableStateOf(false) }

    val filtered = remember(items, categoryFilter) {
        items.filter { categoryFilter == "TODOS" || it.category == categoryFilter }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LOST_FOUND_FILTERS.forEach { (code, label) ->
                        CategoryHeaderChip(label, categoryFilter == code, { categoryFilter = code })
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Pets,
                        title = "Sin avisos en Ayuda",
                        subtitle = "Publica mascotas, objetos perdidos, medicinas o donaciones"
                    )
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    val prof = publicProfiles[item.authorUid]
                    val authorName = prof?.displayName?.ifBlank { null } ?: item.authorName
                    val authorAvatar = prof?.photoDataUrl?.ifBlank { null } ?: item.authorPhotoDataUrl
                    val isMine = currentUserId != null && item.authorUid == currentUserId
                    val isResolved = item.status == "RESUELTO"
                    val (catLabel, catBg, catFg) = when (item.category) {
                        "MASCOTA" -> Triple(
                            "Mascota",
                            if (isDark) NightYellowSoft else ChickYellowSoft,
                            if (isDark) ChickYellow else NavyDeep
                        )
                        "MEDICINA" -> Triple(
                            "Medicina urgente",
                            if (isDark) NightCoralSoft else CoralSoft,
                            if (isDark) Color(0xFFFFB2A6) else CoralDeep
                        )
                        "DONACION" -> Triple(
                            "Donación",
                            if (isDark) NightGreenSoft else OpenGreenSoft,
                            if (isDark) Color(0xFF8BE2C3) else OpenGreen
                        )
                        else -> Triple(
                            "Objeto perdido",
                            if (isDark) cs.surfaceVariant else NavySoft,
                            cs.onSurface
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(cs.surface)
                            .border(
                                width = 1.dp,
                                color = if (isResolved) OpenGreen else cs.outline,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onOpenPublicProfile(item.authorUid) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UserAvatar(name = authorName, photoDataUrl = authorAvatar, size = 34.dp)
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(authorName, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                    Text(item.zone, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                }
                            }
                            StatusPill(
                                text = if (isResolved) "Resuelto" else catLabel,
                                backgroundColor = if (isResolved) (if (isDark) NightGreenSoft else OpenGreenSoft) else catBg,
                                contentColor = if (isResolved) (if (isDark) Color(0xFF8BE2C3) else OpenGreen) else catFg
                            )
                        }

                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        Text(item.description, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)

                        if (!item.photoDataUrl.isNullOrBlank()) {
                            DecodedPhotoImage(
                                photoSource = item.photoDataUrl,
                                contentDescription = item.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 10f)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isMine && !isResolved) {
                                Button(
                                    onClick = { onChatAuthor(item) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Chat, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Escribir", maxLines = 1)
                                }
                                if (!item.contactWa.isNullOrBlank()) {
                                    Button(
                                        onClick = {
                                            DeviceActions.openWhatsApp(
                                                context,
                                                item.contactWa,
                                                "Hola $authorName, te escribo por '${item.title}' en Primogénita."
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("WhatsApp", maxLines = 1)
                                    }
                                }
                            } else if (isMine) {
                                OutlinedButton(
                                    onClick = { onToggleStatus(item) },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isResolved) "Reactivar" else "Marcar resuelto")
                                }
                            }
                            if (isMine || isModerator) {
                                IconButton(onClick = { onDeleteItem(item.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = CoralDeep)
                                }
                            } else {
                                IconButton(onClick = { onReportItem(item) }) {
                                    Icon(Icons.Rounded.Flag, contentDescription = "Reportar", tint = cs.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showComposer = true },
            containerColor = CoralSunset,
            contentColor = PureWhite,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("lost_found_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Publicar aviso de ayuda")
        }
    }

    if (showComposer) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var category by remember { mutableStateOf("MASCOTA") }
        var zone by remember { mutableStateOf("Centro") }
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var whatsapp by remember { mutableStateOf("") }
        var photoUri by remember { mutableStateOf<Uri?>(null) }

        val photoPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri -> if (uri != null) photoUri = uri }

        ModalBottomSheet(
            onDismissRequest = { showComposer = false },
            sheetState = sheetState,
            containerColor = cs.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Nuevo aviso de ayuda", style = MaterialTheme.typography.headlineSmall, color = cs.onSurface)
                    IconButton(onClick = { showComposer = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = cs.onSurfaceVariant)
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LOST_FOUND_FILTERS.drop(1).forEach { (code, label) ->
                        CategoryHeaderChip(label, category == code, { category = code }, accentSelected = NavyDeep)
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CUMANA_SECTORS.drop(1).forEach { s ->
                        CategoryHeaderChip(s, zone == s, { zone = s }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título (ej. Perro perdido, Losartan)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Detalles y referencia") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("WhatsApp opcional (ej. 58414...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (photoUri != null) {
                    DecodedPhotoImage(
                        photoSource = photoUri.toString(),
                        contentDescription = "Foto seleccionada",
                        bypassDataSaver = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (photoUri != null) "Cambiar foto" else "Adjuntar foto")
                }
                Button(
                    enabled = !isPublishing,
                    onClick = {
                        onPublishItem(category, title, description, zone, whatsapp.ifBlank { null }, photoUri)
                        showComposer = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.VolunteerActivism, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Publicar")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PollsTab(
    polls: List<CloudCommunityPoll>,
    votes: List<CloudPollVote>,
    publicProfiles: Map<String, CloudPublicProfile>,
    currentUserId: String?,
    isModerator: Boolean,
    onVote: (String, Int) -> Unit,
    onDeletePoll: (String) -> Unit,
    onCreatePoll: (String, String, List<String>) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    var showComposer by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (polls.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.HowToVote,
                        title = "Sin encuestas activas",
                        subtitle = "Crea una encuesta para organizar tu sector en Cumaná"
                    )
                }
            } else {
                items(polls, key = { it.id }) { poll ->
                    val pollVotes = votes.filter { it.pollId == poll.id }
                    val totalVotes = pollVotes.size
                    val myVoteIndex = currentUserId?.let { uid ->
                        pollVotes.firstOrNull { it.authorId == uid }?.optionIndex
                    }
                    val isMine = currentUserId != null && poll.authorUid == currentUserId
                    val authorName = publicProfiles[poll.authorUid]?.displayName?.ifBlank { null } ?: poll.authorName

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(cs.surface)
                            .border(1.dp, cs.outline, RoundedCornerShape(20.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    poll.question,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cs.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "$authorName · ${poll.sector} · $totalVotes voto${if (totalVotes == 1) "" else "s"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                            if (isMine || isModerator) {
                                IconButton(onClick = { onDeletePoll(poll.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Eliminar encuesta", tint = CoralDeep)
                                }
                            }
                        }

                        poll.options.forEachIndexed { idx, optLabel ->
                            val optCount = pollVotes.count { it.optionIndex == idx }
                            val fraction = if (totalVotes > 0) optCount.toFloat() / totalVotes else 0f
                            val pct = (fraction * 100).toInt()
                            val selected = myVoteIndex == idx

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(cs.surfaceVariant)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) CoralSunset else cs.outline,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onVote(poll.id, idx) }
                                    .testTag("poll_${poll.id}_opt_$idx")
                            ) {
                                if (fraction > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fraction.coerceIn(0f, 1f))
                                            .height(48.dp)
                                            .background(
                                                if (selected) {
                                                    if (isDark) CoralSunset.copy(alpha = 0.40f) else CoralSoft
                                                } else {
                                                    if (isDark) NavyDeep.copy(alpha = 0.55f) else ChickYellowSoft
                                                }
                                            )
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (selected) "✓ $optLabel" else optLabel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = cs.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "$pct% ($optCount)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showComposer = true },
            containerColor = NavyDeep,
            contentColor = ChickYellow,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("poll_create_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Crear encuesta")
        }
    }

    if (showComposer) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var question by remember { mutableStateOf("") }
        var sector by remember { mutableStateOf("Centro") }
        var opt1 by remember { mutableStateOf("") }
        var opt2 by remember { mutableStateOf("") }
        var opt3 by remember { mutableStateOf("") }
        var opt4 by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { showComposer = false },
            sheetState = sheetState,
            containerColor = cs.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Nueva encuesta vecinal", style = MaterialTheme.typography.headlineSmall, color = cs.onSurface)
                    IconButton(onClick = { showComposer = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = cs.onSurfaceVariant)
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CUMANA_SECTORS.drop(1).forEach { s ->
                        CategoryHeaderChip(s, sector == s, { sector = s }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                    }
                }
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text("Pregunta (ej. ¿Día para jornada de gas?)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text("Opción 1 *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text("Opción 2 *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = opt3, onValueChange = { opt3 = it }, label = { Text("Opción 3 (opcional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = opt4, onValueChange = { opt4 = it }, label = { Text("Opción 4 (opcional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        onCreatePoll(question, sector, listOf(opt1, opt2, opt3, opt4))
                        showComposer = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Publicar encuesta")
                }
            }
        }
    }
}

@Composable
fun ActivityFeedTab(
    items: List<ActivityFeedItem>,
    onOpenPost: (String) -> Unit,
    onOpenGlobalChat: () -> Unit,
    onOpenPublicProfile: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val fmt = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }

    if (items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(
                icon = Icons.Rounded.NotificationsActive,
                title = "Sin actividad reciente",
                subtitle = "Aquí verás tus likes, comentarios, respuestas y menciones"
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items, key = { it.id }) { act ->
            val icon = when (act.type) {
                "POST_LIKE", "COMMENT_LIKE" -> Icons.Rounded.Favorite
                "COMMENT_REPLY" -> Icons.AutoMirrored.Rounded.Reply
                "GLOBAL_MENTION" -> Icons.Rounded.AlternateEmail
                else -> Icons.Rounded.ChatBubbleOutline
            }
            val iconTint = when (act.type) {
                "POST_LIKE", "COMMENT_LIKE" -> CoralDeep
                "GLOBAL_MENTION" -> NavyDeep
                "COMMENT_REPLY" -> OpenGreen
                else -> CoralSunset
            }
            val timeStr = if (act.timestampMillis > 0L) fmt.format(Date(act.timestampMillis)) else "Ahora"

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cs.surface)
                    .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                    .clickable {
                        when {
                            act.isMention -> onOpenGlobalChat()
                            !act.postId.isNullOrBlank() -> onOpenPost(act.postId)
                        }
                    }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UserAvatar(
                    name = act.actorName,
                    photoDataUrl = act.actorPhotoDataUrl,
                    size = 38.dp,
                    onClick = { onOpenPublicProfile(act.actorUid) }
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(act.title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                    Text(
                        act.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(timeStr, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun ContributorRankingTab(
    entries: List<ContributorRankEntry>,
    currentUserId: String?,
    onOpenPublicProfile: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isDark) NightYellowSoft else ChickYellowSoft)
                    .border(1.dp, ChickYellow, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = if (isDark) ChickYellow else NavyDeep,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        "Vecino destacado",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isDark) ChickYellow else NavyDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    "Gana puntos aportando reportes y datos.",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDark) cs.onSurface else NavyDeep
                )
            }
        }

        if (entries.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.EmojiEvents,
                    title = "Ranking vacío",
                    subtitle = "Publica reportes o ayuda a vecinos para aparecer en la tabla"
                )
            }
        } else {
            items(entries, key = { it.uid }) { entry ->
                val rank = entries.indexOfFirst { it.uid == entry.uid } + 1
                val isMe = currentUserId != null && entry.uid == currentUserId
                val (medalBg, medalFg) = when (rank) {
                    1 -> ChickYellow to NavyDeep
                    2 -> Color(0xFFD5DCE4) to NavyDeep
                    3 -> Color(0xFFE7B889) to NavyDeep
                    else -> cs.surfaceVariant to cs.onSurfaceVariant
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(cs.surface)
                        .border(
                            width = if (isMe) 1.5.dp else 1.dp,
                            color = if (isMe) CoralSunset else cs.outline,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onOpenPublicProfile(entry.uid) }
                        .padding(12.dp)
                        .testTag("ranking_entry_${entry.uid}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(medalBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#$rank",
                            style = MaterialTheme.typography.labelMedium,
                            color = medalFg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    UserAvatar(
                        name = entry.displayName,
                        photoDataUrl = entry.photoDataUrl,
                        size = 40.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isMe) "${entry.displayName} (Tú)" else entry.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.onSurface,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Text(
                                text = entry.levelTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDark) ChickYellow else NavyDeep,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (isDark) NightYellowSoft else ChickYellowSoft)
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                        if (entry.breakdown.isNotBlank()) {
                            Text(
                                text = entry.breakdown,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${entry.score}",
                            style = MaterialTheme.typography.titleMedium,
                            color = CoralSunset,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "pts",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

