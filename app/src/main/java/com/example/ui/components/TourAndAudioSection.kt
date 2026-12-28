package com.example.ui.components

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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.NavigateBefore
import androidx.compose.material.icons.rounded.NavigateNext
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CumanaTourData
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
import com.example.util.AudioGuideLanguage

@Composable
fun TourAndAudioSection(
    activeStopIndex: Int,
    isSpeaking: Boolean,
    audioError: String?,
    visitedSpots: Set<String>,
    audioLanguage: AudioGuideLanguage = AudioGuideLanguage.ES,
    onSelectLanguage: (AudioGuideLanguage) -> Unit = {},
    onOpenLanguagePicker: () -> Unit = {},
    onSelectStop: (Int) -> Unit,
    onPlayStop: (Int) -> Unit,
    onStopAudio: () -> Unit,
    onToggleVisited: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val stops = CumanaTourData.HISTORIC_STOPS
    val safeIndex = activeStopIndex.coerceIn(0, stops.lastIndex)
    val stop = stops[safeIndex]
    val localizedTitle = stop.titleFor(audioLanguage)
    val localizedScript = stop.scriptFor(audioLanguage)
    val mochimaSpots = CumanaTourData.MOCHIMA_CHECKLIST
    val visitedCount = mochimaSpots.count { it.id in visitedSpots }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Audioguía (20 idiomas)",
                style = MaterialTheme.typography.titleMedium,
                color = cs.onBackground
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(ChickYellowSoft)
                    .clickable(onClick = onOpenLanguagePicker)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    Icons.Rounded.Translate,
                    contentDescription = "Elegir idioma",
                    tint = NavyDeep,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    "${audioLanguage.flagEmoji} ${audioLanguage.nativeLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = NavyDeep,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Language selector bar (all 20 international languages)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AudioGuideLanguage.entries.forEach { lang ->
                CategoryHeaderChip(
                    label = "${lang.flagEmoji} ${lang.nativeLabel}",
                    selected = audioLanguage == lang,
                    onClick = { onSelectLanguage(lang) },
                    accentSelected = ChickYellow,
                    contentSelected = NavyDeep,
                    testTag = "tour_lang_${lang.code}"
                )
            }
        }

        // Audio Guide Hero Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(cs.surface)
                .border(1.dp, cs.outline, RoundedCornerShape(18.dp))
                .padding(bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            ) {
                LocalDrawableImage(
                    drawableRes = drawableForKey(stop.photoKey) ?: R.drawable.img_cumana_hero,
                    contentDescription = localizedTitle,
                    modifier = Modifier.fillMaxWidth().height(170.dp),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(ChickYellow)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "Parada ${stop.order} de ${stops.size} · ${stop.durationLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(NavyDeep.copy(alpha = 0.85f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "${audioLanguage.flagEmoji} ${audioLanguage.displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(localizedTitle, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                Text(stop.sector, style = MaterialTheme.typography.labelSmall, color = CoralSunset)
                Text(localizedScript, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)

                if (!audioError.isNullOrBlank()) {
                    StatusPill(
                        text = audioError,
                        backgroundColor = if (isDark) NightCoralSoft else CoralSoft,
                        contentColor = if (isDark) Color(0xFFFFB2A6) else CoralDeep
                    )
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onSelectStop((safeIndex - 1).coerceAtLeast(0)) },
                        enabled = safeIndex > 0
                    ) {
                        Icon(
                            Icons.Rounded.NavigateBefore,
                            contentDescription = "Parada anterior",
                            tint = if (safeIndex > 0) cs.onSurface else cs.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }

                    Button(
                        onClick = { if (isSpeaking) onStopAudio() else onPlayStop(safeIndex) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSpeaking) CoralDeep else ChickYellow,
                            contentColor = if (isSpeaking) PureWhite else NavyDeep
                        ),
                        modifier = Modifier.height(48.dp).testTag("tour_audio_play_button")
                    ) {
                        Icon(
                            if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isSpeaking) "Detener audio" else "Escuchar guía")
                    }

                    IconButton(
                        onClick = { onSelectStop((safeIndex + 1).coerceAtMost(stops.lastIndex)) },
                        enabled = safeIndex < stops.lastIndex
                    ) {
                        Icon(
                            Icons.Rounded.NavigateNext,
                            contentDescription = "Siguiente parada",
                            tint = if (safeIndex < stops.lastIndex) cs.onSurface else cs.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }

        // Stop Selector List
        stops.forEachIndexed { idx, s ->
            val selected = idx == safeIndex
            val visited = s.id in visitedSpots
            val selectedBg = if (isDark) NightYellowSoft else ChickYellowSoft
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) selectedBg else cs.surface)
                    .border(
                        1.dp,
                        if (selected) ChickYellow else cs.outlineVariant,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { onSelectStop(idx) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (selected) ChickYellow else if (isDark) cs.surfaceVariant else NavySoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${s.order}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) NavyDeep else cs.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        s.titleFor(audioLanguage),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (selected && isDark) ChickYellow else cs.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "${s.sector} · ${s.durationLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
                IconButton(onClick = { onToggleVisited(s.id) }) {
                    Icon(
                        if (visited) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (visited) "Visitado" else "Marcar visitado",
                        tint = if (visited) OpenGreen else cs.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Mochima Checklist
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Playas de Mochima", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
            if (visitedCount >= 3) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isDark) NightYellowSoft else ChickYellowSoft)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = if (isDark) ChickYellow else NavyDeep,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        "Explorador",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) ChickYellow else NavyDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { visitedCount.toFloat() / mochimaSpots.size.coerceAtLeast(1).toFloat() },
            color = OpenGreen,
            trackColor = cs.surfaceVariant,
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(99.dp))
        )
        Text(
            "$visitedCount de ${mochimaSpots.size} playas visitadas",
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant
        )

        mochimaSpots.forEach { beach ->
            val checked = beach.id in visitedSpots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (checked) (if (isDark) NightGreenSoft else OpenGreenSoft) else cs.surface)
                    .border(1.dp, if (checked) OpenGreen else cs.outlineVariant, RoundedCornerShape(12.dp))
                    .clickable { onToggleVisited(beach.id) }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LocalDrawableImage(
                    drawableRes = drawableForKey(beach.photoKey) ?: R.drawable.img_playa_colorada,
                    contentDescription = beach.name,
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(beach.name, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                    Text(
                        if (beach.highlight.isNotBlank()) "${beach.zone} · ${beach.highlight}" else beach.zone,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
                Icon(
                    if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (checked) "Playa visitada" else "Marcar playa visitada",
                    tint = if (checked) OpenGreen else cs.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun FloatingTourMiniBar(
    stopIndex: Int,
    isSpeaking: Boolean,
    audioLanguage: AudioGuideLanguage = AudioGuideLanguage.ES,
    onPrev: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onOpenFullGuide: () -> Unit
) {
    val stops = CumanaTourData.HISTORIC_STOPS
    val safe = stopIndex.coerceIn(0, stops.lastIndex)
    val stop = stops[safe]

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NavyDeep)
            .clickable { onOpenFullGuide() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Rounded.Headphones, contentDescription = null, tint = ChickYellow)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "${audioLanguage.flagEmoji} Parada ${stop.order}/${stops.size} · ${audioLanguage.nativeLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = ChickYellow
            )
            Text(
                stop.titleFor(audioLanguage),
                style = MaterialTheme.typography.labelLarge,
                color = PureWhite,
                maxLines = 1
            )
        }
        IconButton(onClick = onPrev, enabled = safe > 0) {
            Icon(Icons.Rounded.NavigateBefore, contentDescription = "Anterior", tint = PureWhite)
        }
        IconButton(onClick = onTogglePlay) {
            Icon(
                if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                contentDescription = if (isSpeaking) "Detener audioguía" else "Reproducir audioguía",
                tint = ChickYellow
            )
        }
        IconButton(onClick = onNext, enabled = safe < stops.lastIndex) {
            Icon(Icons.Rounded.NavigateNext, contentDescription = "Siguiente", tint = PureWhite)
        }
    }
}
