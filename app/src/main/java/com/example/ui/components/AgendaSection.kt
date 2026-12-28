package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudCulturalEvent
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NightCoralSoft
import com.example.ui.theme.NightGreenSoft
import com.example.ui.theme.NightYellowSoft
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.OpenGreenSoft
import com.example.ui.theme.PureWhite
import com.example.util.CUMANA_SECTORS
import com.example.util.DeviceActions

private val AGENDA_CATEGORIES = listOf(
    "JORNADA_GAS" to "Gas",
    "VACUNACION" to "Vacunas",
    "OPERATIVO" to "Operativo",
    "CORTE_LUZ" to "Corte luz",
    "CORTE_AGUA" to "Corte agua",
    "CULTURA" to "Cultura",
    "DEPORTE" to "Deporte",
    "FERIA" to "Feria",
    "MUSICA" to "Música",
    "RELIGIOSO" to "Religioso"
)

private fun agendaCategoryLabel(code: String): String =
    AGENDA_CATEGORIES.firstOrNull { it.first == code }?.second ?: code

@Composable
fun AgendaSection(
    events: List<CloudCulturalEvent>,
    savedEventIds: Set<String>,
    currentUserId: String?,
    onPublishEvent: (String, String, String, String, String, Long, String) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onToggleReminder: (String) -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    var categoryFilter by remember { mutableStateOf("TODOS") }
    var showForm by remember { mutableStateOf(false) }

    var newCategory by remember { mutableStateOf("JORNADA_GAS") }
    var title by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf("Centro") }
    var dateText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val filtered = remember(events, categoryFilter) {
        when (categoryFilter) {
            "TODOS" -> events
            "CORTES" -> events.filter { it.category == "CORTE_LUZ" || it.category == "CORTE_AGUA" }
            "JORNADAS" -> events.filter { it.category in listOf("JORNADA_GAS", "VACUNACION", "OPERATIVO") }
            else -> events.filter { it.category == categoryFilter }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Agenda y jornadas", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                Text("Gas, vacunación, operativos, cortes y eventos", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
            Button(
                onClick = { showForm = !showForm },
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(if (showForm) "Cerrar" else "Crear")
            }
        }

        if (showForm) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cs.surface)
                    .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AGENDA_CATEGORIES.forEach { (cat, label) ->
                        FilterChip(
                            selected = newCategory == cat,
                            onClick = { newCategory = cat },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (cat.startsWith("CORTE")) CoralSunset else ChickYellow,
                                selectedLabelColor = if (cat.startsWith("CORTE")) PureWhite else NavyDeep
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título (ej. Jornada de gas bombona 10kg)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    label = { Text("Lugar o calle") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CUMANA_SECTORS.forEach { s ->
                        FilterChip(
                            selected = sector == s,
                            onClick = { sector = s },
                            label = { Text(s) }
                        )
                    }
                }
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Fecha y horario (ej. Sáb 8:00 a. m. - 1:00 p. m.)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Detalles / requisitos") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (title.isNotBlank() && venue.isNotBlank() && dateText.isNotBlank()) {
                            onPublishEvent(
                                newCategory,
                                title,
                                venue,
                                sector,
                                dateText,
                                System.currentTimeMillis() + 86_400_000L,
                                description.ifBlank { "Actividad en $venue, Cumaná." }
                            )
                            title = ""
                            venue = ""
                            dateText = ""
                            description = ""
                            showForm = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChickYellow, contentColor = NavyDeep),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Publicar en agenda")
                }
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "TODOS" to "Todos",
                "JORNADAS" to "Jornadas y operativos",
                "CORTES" to "Cortes programados",
                "CULTURA" to "Cultura",
                "DEPORTE" to "Deporte",
                "FERIA" to "Feria",
                "MUSICA" to "Música"
            ).forEach { (cat, label) ->
                FilterChip(
                    selected = categoryFilter == cat,
                    onClick = { categoryFilter = cat },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (cat == "CORTES") CoralSunset else NavyDeep,
                        selectedLabelColor = PureWhite
                    )
                )
            }
        }

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cs.surface)
                    .padding(16.dp)
            ) {
                Text(
                    "Sin eventos ni jornadas programadas en esta categoría.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        } else {
            filtered.forEach { ev ->
                val isSaved = ev.id in savedEventIds
                val isOutage = ev.category == "CORTE_LUZ" || ev.category == "CORTE_AGUA"
                val isCivic = ev.category in listOf("JORNADA_GAS", "VACUNACION", "OPERATIVO")
                val (pillBg, pillFg) = when {
                    isOutage -> (if (isDark) NightCoralSoft else CoralSoft) to (if (isDark) Color(0xFFFFB2A6) else CoralDeep)
                    isCivic -> (if (isDark) NightGreenSoft else OpenGreenSoft) to (if (isDark) Color(0xFF8BE2C3) else OpenGreen)
                    else -> (if (isDark) NightYellowSoft else ChickYellowSoft) to (if (isDark) ChickYellow else NavyDeep)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(cs.surface)
                        .border(1.dp, if (isOutage) CoralSunset else cs.outline, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(agendaCategoryLabel(ev.category), pillBg, pillFg)
                        if (ev.authorId == currentUserId) {
                            IconButton(onClick = { onDeleteEvent(ev.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Eliminar evento", tint = CoralDeep, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Text(ev.title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Event, contentDescription = null, tint = CoralSunset, modifier = Modifier.size(15.dp))
                        Text(ev.eventDateText, style = MaterialTheme.typography.labelMedium, color = CoralSunset)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(15.dp))
                        Text("${ev.venue} · ${ev.sector}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    Text(ev.description, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onToggleReminder(ev.id)
                                DeviceActions.openCalendarReminder(
                                    context,
                                    ev.title,
                                    ev.venue,
                                    ev.description,
                                    ev.eventMillis
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSaved) (if (isDark) NightGreenSoft else OpenGreenSoft) else NavyDeep,
                                contentColor = if (isSaved) (if (isDark) Color(0xFF8BE2C3) else OpenGreen) else PureWhite
                            ),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(if (isSaved) "Recordado" else "Recordar fecha")
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}
