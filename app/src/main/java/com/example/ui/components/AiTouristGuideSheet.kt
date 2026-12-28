package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.cloud.AiGuideChatTurn
import com.example.data.cloud.AiGuideUiState
import com.example.data.local.HistoricTourStop
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.PureWhite
import com.example.util.AudioGuideLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTouristGuideSheet(
    turns: List<AiGuideChatTurn>,
    uiState: AiGuideUiState,
    language: AudioGuideLanguage,
    activeStop: HistoricTourStop?,
    onAskQuestion: (String) -> Unit,
    onReadAloud: (String) -> Unit,
    onClearHistory: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var prompt by remember { mutableStateOf("") }
    val isBusy = uiState is AiGuideUiState.Loading || uiState is AiGuideUiState.Streaming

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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ChickYellow)
                    Column {
                        Text("Guía Turístico IA", style = MaterialTheme.typography.titleMedium, color = cs.onSurface, fontWeight = FontWeight.Bold)
                        Text("${language.flagEmoji} ${language.nativeLabel} · Cumaná y Sucre", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    }
                }
                OutlinedButton(onClick = onOpenLanguagePicker, modifier = Modifier.height(48.dp)) {
                    Text(language.flagEmoji)
                }
                IconButton(onClick = onClearHistory) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Limpiar historial", tint = cs.onSurfaceVariant)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = cs.onSurface)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val quickPrompts = buildList {
                    if (activeStop != null) add("Cuéntame secretos de ${activeStop.titleFor(language)}")
                    add("Ruta de 1 día en Cumaná")
                    add("Qué comer hoy en San Luis")
                    add("Cómo ir a Mochima en peñero")
                }
                quickPrompts.forEach { suggestion ->
                    CategoryHeaderChip(
                        label = suggestion,
                        selected = false,
                        onClick = { if (!isBusy) onAskQuestion(suggestion) },
                        accentSelected = ChickYellow,
                        contentSelected = NavyDeep
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (turns.isEmpty() && uiState is AiGuideUiState.Idle) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(cs.surface)
                                .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("¡Bienvenido a La Primogénita!", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                            Text(
                                "Pregúntame sobre Cumaná, Mochima, historia, rutas o comida.",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                }
                items(turns, key = { it.id }) { turn ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (turn.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.86f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (turn.isUser) NavyDeep else cs.surface)
                                .border(if (turn.isUser) 0.dp else 1.dp, cs.outline, RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = turn.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (turn.isUser) PureWhite else cs.onSurface
                            )
                            if (!turn.isUser) {
                                OutlinedButton(
                                    onClick = { onReadAloud(turn.text) },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Escuchar")
                                }
                            }
                        }
                    }
                }
                if (uiState is AiGuideUiState.Loading || uiState is AiGuideUiState.Streaming) {
                    item {
                        val partial = (uiState as? AiGuideUiState.Streaming)?.partialText
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.86f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(NavySoft)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = NavyDeep)
                                Text("Pensando respuesta...", style = MaterialTheme.typography.labelSmall, color = NavyDeep)
                            }
                            if (!partial.isNullOrBlank()) {
                                Text(partial, style = MaterialTheme.typography.bodyMedium, color = NavyDeep)
                            }
                        }
                    }
                }
                if (uiState is AiGuideUiState.Error) {
                    item {
                        StatusPill(uiState.message, CoralSoft, CoralDeep)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = { Text("Pregunta al guía en ${language.nativeLabel}...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("ai_guide_input")
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ChickYellow),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = {
                            if (prompt.isNotBlank() && !isBusy) {
                                onAskQuestion(prompt)
                                prompt = ""
                            }
                        },
                        enabled = !isBusy,
                        modifier = Modifier.testTag("ai_guide_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Preguntar al guía IA", tint = NavyDeep)
                    }
                }
            }
        }
    }
}
