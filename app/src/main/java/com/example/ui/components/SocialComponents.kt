package com.example.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.cloud.CloudPublicProfile
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Star
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.LocalDataSaver
import com.example.ui.theme.LocalUltraLightMode
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SeaMist
import com.example.ui.theme.SlateMuted
import java.util.Locale

@Composable
fun DecodedPhotoImage(
    photoSource: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    bypassDataSaver: Boolean = false
) {
    if (photoSource.isBlank()) return
    val dataSaver = LocalDataSaver.current
    val ultraLight = LocalUltraLightMode.current
    val isLocalPicker = photoSource.startsWith("content://") || photoSource.startsWith("file://")
    var forceLoad by remember(photoSource) { mutableStateOf(false) }

    if ((ultraLight || dataSaver) && !bypassDataSaver && !isLocalPicker && !forceLoad) {
        Box(
            modifier = modifier
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                .clickable { forceLoad = true },
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Rounded.Photo, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Text(
                    if (ultraLight) "Solo texto · Ver imagen" else "Cargar foto (Ahorro activo)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        return
    }

    if (photoSource.startsWith("data:image")) {
        val bitmap = remember(photoSource) {
            runCatching {
                val base64 = photoSource.substringAfter("base64,", "")
                if (base64.isBlank()) null
                else {
                    val bytes = Base64.decode(base64, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                }
            }.getOrNull()
        }
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
    } else {
        AsyncImage(
            model = Uri.parse(photoSource),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
fun UserAvatar(
    name: String,
    photoDataUrl: String?,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val ultraLight = LocalUltraLightMode.current
    val containerMod = if (onClick != null) {
        modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Box(
        modifier = containerMod,
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(NavyDeep),
            contentAlignment = Alignment.Center
        ) {
            if (!ultraLight && !photoDataUrl.isNullOrBlank()) {
                DecodedPhotoImage(
                    photoSource = photoDataUrl,
                    contentDescription = name,
                    bypassDataSaver = true,
                    modifier = Modifier
                        .size(size)
                        .clip(CircleShape)
                )
            } else {
                Text(
                    text = name.trim().take(1).uppercase().ifBlank { "V" },
                    style = if (size >= 56.dp) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.labelLarge,
                    color = ChickYellow,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicProfileSheet(
    targetUid: String,
    profile: CloudPublicProfile?,
    fallbackName: String,
    fallbackPhoto: String?,
    contributorScore: Int,
    levelTitle: String = "",
    currentUserId: String?,
    isModerator: Boolean,
    marketRatingAvg: Float = 0f,
    marketRatingCount: Int = 0,
    isBlocked: Boolean = false,
    onToggleBlock: () -> Unit = {},
    onSendPrivateMessage: (peerUid: String, peerName: String) -> Unit,
    onSetBadge: (targetUid: String, badge: String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val displayName = profile?.displayName?.ifBlank { null } ?: fallbackName.ifBlank { "Vecino" }
    val avatarUrl = profile?.photoDataUrl?.ifBlank { null } ?: fallbackPhoto
    val occupation = profile?.occupation.orEmpty()
    val bio = profile?.bio.orEmpty()
    val resolvedLevel = levelTitle.ifBlank {
        when {
            contributorScore >= 30 -> "Héroe de Cumaná"
            contributorScore >= 15 -> "Guía local"
            contributorScore >= 5 -> "Colaborador"
            else -> "Nuevo vecino"
        }
    }
    val badge = profile?.badge.orEmpty()
    val isSelf = currentUserId != null && currentUserId == targetUid

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Perfil", style = MaterialTheme.typography.titleMedium, color = cs.onSurface, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = cs.onSurfaceVariant)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                UserAvatar(name = displayName, photoDataUrl = avatarUrl, size = 72.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(displayName, style = MaterialTheme.typography.headlineSmall, color = cs.onSurface, fontWeight = FontWeight.Bold)
                    if (occupation.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.WorkOutline, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(15.dp))
                            Text(occupation, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (badge.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(cs.tertiaryContainer)
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = cs.onTertiaryContainer, modifier = Modifier.size(14.dp))
                                Text(badge, style = MaterialTheme.typography.labelSmall, color = cs.onTertiaryContainer, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (contributorScore > 0 || resolvedLevel.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(cs.surfaceVariant)
                                    .padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "$resolvedLevel · $contributorScore pts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (marketRatingCount > 0) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(ChickYellowSoft)
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(13.dp))
                                Text(
                                    "${String.format(Locale.US, "%.1f", marketRatingAvg)} ($marketRatingCount)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NavyDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (bio.isNotBlank()) {
                Text(
                    text = bio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(cs.surfaceVariant)
                        .border(1.dp, cs.outline, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                )
            } else {
                Text(
                    text = "Sin biografía.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }

            if (!isSelf && targetUid.isNotBlank() && !targetUid.startsWith("seed")) {
                Button(
                    onClick = {
                        onDismiss()
                        onSendPrivateMessage(targetUid, displayName)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("public_profile_message_button")
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Escribir por privado")
                }
                androidx.compose.material3.OutlinedButton(
                    onClick = {
                        onToggleBlock()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("public_profile_block_button")
                ) {
                    Text(
                        text = if (isBlocked) "Desbloquear usuario" else "Bloquear usuario en chats",
                        color = if (isBlocked) com.example.ui.theme.OpenGreen else com.example.ui.theme.CoralDeep
                    )
                }
            }

            if (isModerator && targetUid.isNotBlank()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("Insignia (Moderador)", style = MaterialTheme.typography.labelLarge, color = cs.onSurface)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("", "Verificado", "Colaborador", "Moderador").forEach { option ->
                        val label = option.ifBlank { "Ninguna" }
                        FilterChip(
                            selected = (profile?.badge.orEmpty()) == option,
                            onClick = { onSetBadge(targetUid, option) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChickYellow,
                                selectedLabelColor = NavyDeep
                            )
                        )
                    }
                }
            }
        }
    }
}
