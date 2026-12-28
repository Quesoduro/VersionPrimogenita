package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.remote.LiveCumanaApis
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ui.theme.LocalDataSaver
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalUltraLightMode
import com.example.ui.theme.NightCoralSoft
import com.example.ui.theme.NightGreenSoft
import com.example.ui.theme.NightYellowSoft
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.OpenGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateMuted
import com.example.util.AppUiStrings
import com.example.util.AudioGuideLanguage

@Composable
fun PrimogenitaTopBar(
    isOnline: Boolean,
    isSignedIn: Boolean,
    onOpenServices: () -> Unit,
    onOpenSos: () -> Unit,
    onOpenProfile: () -> Unit,
    unreadAlerts: Int = 0,
    unreadChats: Int = 0,
    onOpenAlerts: () -> Unit = {},
    onOpenInbox: () -> Unit = {},
    onOpenGlobalSearch: () -> Unit = {},
    uiStrings: AppUiStrings = AppUiStrings.forLanguage(AudioGuideLanguage.ES),
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val cs = MaterialTheme.colorScheme
    val topIconTint = cs.onSurface

    Surface(
        color = cs.surface,
        shadowElevation = if (isDark) 0.dp else 2.dp,
        tonalElevation = if (isDark) 2.dp else 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LocalDrawableImage(
                drawableRes = R.drawable.ic_flor_cumana,
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isOnline) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = if (isOnline) OpenGreen else CoralDeep,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (isOnline) uiStrings.online else uiStrings.offline,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOnline) OpenGreen else CoralDeep,
                        maxLines = 1
                    )
                }
            }
            // Global Search button (#44)
            IconButton(
                onClick = onOpenGlobalSearch,
                modifier = Modifier.testTag("open_global_search_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = uiStrings.searchPlaceholder,
                    tint = topIconTint,
                    modifier = Modifier.size(21.dp)
                )
            }
            // Alerts Bell button
            IconButton(
                onClick = onOpenAlerts,
                modifier = Modifier.testTag("open_alerts_button")
            ) {
                Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = "Alertas por sector",
                        tint = topIconTint,
                        modifier = Modifier.size(21.dp)
                    )
                    if (unreadAlerts > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .clip(CircleShape)
                                .background(CoralSunset)
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (unreadAlerts > 9) "9+" else "$unreadAlerts",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            // Private Chat Inbox button with unread numeric bubble
            IconButton(
                onClick = onOpenInbox,
                modifier = Modifier.testTag("open_inbox_button")
            ) {
                Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = "Mensajes y ofertas",
                        tint = topIconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    if (unreadChats > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .clip(CircleShape)
                                .background(CoralDeep)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                .testTag("top_bar_unread_chat_badge"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (unreadChats > 9) "9+" else "$unreadChats",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            // Extra Services Hub button (Chick Yellow highlight)
            IconButton(
                onClick = onOpenServices,
                modifier = Modifier.testTag("open_services_hub_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ChickYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = stringResource(R.string.cd_services_hub),
                        tint = NavyDeep,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            // SOS button (Coral highlight)
            IconButton(
                onClick = onOpenSos,
                modifier = Modifier.testTag("open_sos_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CoralSunset),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalHospital,
                        contentDescription = stringResource(R.string.cd_sos_emergency),
                        tint = PureWhite,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            // Profile / Google Sign-In button
            IconButton(
                onClick = onOpenProfile,
                modifier = Modifier.testTag("open_profile_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isSignedIn) NavyDeep else NavySoft)
                        .border(
                            width = if (isSignedIn) 2.dp else 0.dp,
                            color = if (isSignedIn) ChickYellow else Color.Transparent,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = stringResource(R.string.cd_profile_account),
                        tint = if (isSignedIn) ChickYellow else NavyDeep,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LocalDrawableImage(
    drawableRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

fun drawableForKey(imageKey: String): Int? = when (imageKey) {
    "hero" -> R.drawable.img_cumana_hero
    "beach" -> R.drawable.img_playa_san_luis
    "historic" -> R.drawable.img_centro_historico
    "manzanares" -> R.drawable.img_rio_manzanares
    "embarcadero" -> R.drawable.img_mochima_embarcadero
    "colorada" -> R.drawable.img_playa_colorada
    "arapito" -> R.drawable.img_playa_arapito
    "piscina" -> R.drawable.img_mochima_piscina
    "blanca" -> R.drawable.img_playa_blanca
    "catedral" -> R.drawable.img_catedral_cumana
    "araya" -> R.drawable.img_castillo_araya
    "moises" -> R.drawable.img_aguas_moises
    "museo" -> R.drawable.img_museo_ayacucho
    else -> null
}

@Composable
fun PlacePhotoImage(
    photoUrl: String,
    fallbackKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val dataSaver = LocalDataSaver.current
    val ultraLight = LocalUltraLightMode.current
    val cleanUrl = photoUrl.trim()
    val isRemote = cleanUrl.startsWith("https://", ignoreCase = true) || cleanUrl.startsWith("http://", ignoreCase = true)
    var forceLoad by remember(cleanUrl) { mutableStateOf(false) }

    if ((ultraLight || (dataSaver && isRemote)) && !forceLoad) {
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
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Rounded.Photo, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Text(
                    if (ultraLight) "Solo texto · Ver foto" else "Cargar foto",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        return
    }

    val fallbackRes = drawableForKey(fallbackKey)
    val fallbackPainter = fallbackRes?.let { painterResource(it) }
    val model: Any? = when {
        isRemote -> {
            ImageRequest.Builder(context)
                .data(cleanUrl)
                .setHeader("User-Agent", LiveCumanaApis.WIKIMEDIA_USER_AGENT)
                .crossfade(true)
                .build()
        }
        cleanUrl.isNotBlank() -> cleanUrl
        fallbackRes != null -> fallbackRes
        else -> null
    }
    if (model != null) {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            placeholder = fallbackPainter,
            error = fallbackPainter,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(backgroundColor)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun OpenStatusBadge(openNow: Boolean, onDuty: Boolean) {
    when {
        onDuty -> StatusPill(
            text = "De turno 24H",
            backgroundColor = ChickYellow,
            contentColor = NavyDeep,
            icon = Icons.Rounded.LocalPharmacy
        )
        openNow -> StatusPill(
            text = "Abierto ahora",
            backgroundColor = OpenGreenSoft,
            contentColor = OpenGreen
        )
        else -> StatusPill(
            text = "Cerrado",
            backgroundColor = CoralSoft,
            contentColor = CoralDeep
        )
    }
}

@Composable
fun RatingBadge(rating: Float, count: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ChickYellowSoft)
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = NavyDeep,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = String.format("%.1f", rating),
            style = MaterialTheme.typography.labelSmall,
            color = NavyDeep,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "($count)",
            style = MaterialTheme.typography.labelSmall,
            color = SlateMuted
        )
    }
}

@Composable
fun PaymentChipRow(methodsCsv: String, maxItems: Int = 4) {
    val items = methodsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(maxItems)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { method ->
            val bg = when {
                method.contains("Pago", ignoreCase = true) -> NavySoft
                method.contains("USD", ignoreCase = true) || method.contains("Zelle", ignoreCase = true) -> ChickYellowSoft
                else -> Color(0xFFEDF2F8)
            }
            Text(
                text = method,
                style = MaterialTheme.typography.labelSmall,
                color = NavyDeep,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(bg)
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cs.surface)
            .border(1.dp, cs.outline, RoundedCornerShape(20.dp))
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(cs.tertiaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = cs.onTertiaryContainer,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = cs.onSurface
        )
        if (subtitle.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CategoryHeaderChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    accentSelected: Color = NavyDeep,
    contentSelected: Color = PureWhite,
    testTag: String = ""
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val resolvedAccent = if (isDark && accentSelected == NavyDeep) ChickYellow else accentSelected
    val resolvedContent = if (isDark && accentSelected == NavyDeep) NavyDeep else contentSelected
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) resolvedAccent else cs.surface)
            .border(
                width = 1.dp,
                color = if (selected) resolvedAccent else cs.outline,
                shape = RoundedCornerShape(999.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) resolvedContent else cs.onSurface,
            maxLines = 1
        )
    }
}
