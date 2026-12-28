package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudBeachReport
import com.example.data.cloud.CloudBoatReport
import com.example.data.cloud.CloudServiceHistory
import com.example.data.local.BeachGuideEntity
import com.example.data.local.CumanaOfflineDirectory
import com.example.data.local.SectorScheduleEntity
import com.example.data.local.WeatherCacheEntity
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
import com.example.util.DeviceActions
import java.util.Locale

@Composable
fun WeatherMarineSectionContent(
    weather: WeatherCacheEntity,
    isRefreshing: Boolean,
    onRefresh: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Clima y Golfo de Cariaco", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            Text(weather.updatedLabel, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
        }
        IconButton(onClick = onRefresh) {
            if (isRefreshing) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = cs.primary)
            } else {
                Icon(Icons.Rounded.Refresh, "Actualizar clima", tint = cs.primary)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NavyDeep)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("${weather.tempC.toInt()}°C", style = MaterialTheme.typography.displayMedium, color = ChickYellow)
                Text(weather.conditionLabel, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                Text(
                    "Sensación ${weather.feelsLikeC.toInt()}°C · Máx ${weather.maxTempC.toInt()}° / Mín ${weather.minTempC.toInt()}°",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD5E1EF)
                )
            }
            Icon(Icons.Rounded.WbSunny, null, tint = ChickYellow, modifier = Modifier.size(54.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WeatherStatBadge("Humedad", "${weather.humidityPct}%", Modifier.weight(1f))
            WeatherStatBadge("Viento", "${weather.windKmh.toInt()} km/h", Modifier.weight(1f))
            WeatherStatBadge("Lluvia", "${weather.rainChancePct}%", Modifier.weight(1f))
            WeatherStatBadge("UV", String.format(Locale.US, "%.1f", weather.uvIndex), Modifier.weight(1f))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(cs.surface)
            .border(1.5.dp, ChickYellow, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Waves, null, tint = CoralSunset, modifier = Modifier.size(24.dp))
            Text("Estado del mar · Golfo de Cariaco", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
        }
        StatusPill(
            weather.seaConditionLabel,
            if (isDark) NightGreenSoft else OpenGreenSoft,
            if (isDark) Color(0xFF8BE2C3) else OpenGreen
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) cs.surfaceVariant else NavySoft)
                    .padding(12.dp)
            ) {
                Text("Altura de olas", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                Text(String.format(Locale.US, "%.1f m", weather.waveHeightM), style = MaterialTheme.typography.headlineSmall, color = cs.onSurface)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) NightYellowSoft else ChickYellowSoft)
                    .padding(12.dp)
            ) {
                Text("Temp. del agua", style = MaterialTheme.typography.labelSmall, color = if (isDark) ChickYellow else NavyDeep)
                Text(String.format(Locale.US, "%.1f°C", weather.seaTempC), style = MaterialTheme.typography.headlineSmall, color = if (isDark) ChickYellow else NavyDeep)
            }
        }
    }
}

@Composable
private fun WeatherStatBadge(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x22FFFFFF))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.labelLarge, color = PureWhite, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFD5E1EF))
    }
}

@Composable
fun MochimaGuideSectionContent(
    beaches: List<BeachGuideEntity>,
    weather: WeatherCacheEntity? = null,
    boatReports: List<CloudBoatReport> = emptyList(),
    beachReports: List<CloudBeachReport> = emptyList(),
    currentUserId: String? = null,
    isModerator: Boolean = false,
    onPublishBoatReport: (routeName: String, boat: String, departure: String, status: String, fare: String, note: String) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteBoatReport: (String) -> Unit = {},
    onPublishBeachReport: (beachId: String, beachName: String, cleanliness: Int, parking: String, toldoUsd: Double, lunchUsd: Double, note: String) -> Unit = { _, _, _, _, _, _, _ -> },
    onDeleteBeachReport: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    var showBoatForm by remember { mutableStateOf(false) }
    var routeName by remember { mutableStateOf("Mochima ↔ Playa Blanca") }
    var boatName by remember { mutableStateOf("") }
    var departureText by remember { mutableStateOf("") }
    var boatStatus by remember { mutableStateOf("SALIENDO") }
    var fareRef by remember { mutableStateOf("$5") }
    var note by remember { mutableStateOf("") }

    // Live marine flag based on wave height and wind
    val wave = weather?.waveHeightM ?: 0.6
    val wind = weather?.windKmh ?: 14.0
    val (flagLabel, flagBg, flagFg) = when {
        wave >= 1.6 || wind >= 34.0 -> Triple(
            "Alerta oleaje",
            if (isDark) NightCoralSoft else CoralSoft,
            if (isDark) Color(0xFFFFB2A6) else CoralDeep
        )
        wave >= 1.0 || wind >= 24.0 -> Triple(
            "Precaución",
            if (isDark) NightYellowSoft else ChickYellowSoft,
            if (isDark) ChickYellow else NavyDeep
        )
        else -> Triple(
            "Mar calmo",
            if (isDark) NightGreenSoft else OpenGreenSoft,
            if (isDark) Color(0xFF8BE2C3) else OpenGreen
        )
    }

    // Live departures header & form
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Salidas en peñero hoy", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
        Button(
            onClick = { showBoatForm = !showBoatForm },
            colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
            modifier = Modifier.height(48.dp)
        ) {
            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(if (showBoatForm) "Cerrar" else "Reportar")
        }
    }

    if (showBoatForm) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(cs.surface)
                .border(1.dp, ChickYellow, RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Mochima ↔ Playa Blanca", "Mochima ↔ La Piscina", "Mochima ↔ Las Maritas", "Full Day").forEach { r ->
                    CategoryHeaderChip(r.removePrefix("Mochima ↔ "), routeName == r, { routeName = r }, accentSelected = NavyDeep)
                }
            }
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("SALIENDO" to "Saliendo", "EN_ESPERA" to "En espera", "SUSPENDIDO" to "Suspendido", "COMPLETO" to "Completo").forEach { (code, label) ->
                    CategoryHeaderChip(label, boatStatus == code, { boatStatus = code }, accentSelected = CoralSunset)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = departureText, onValueChange = { departureText = it }, label = { Text("Hora (ej. 9:30 am)") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = fareRef, onValueChange = { fareRef = it }, label = { Text("Tarifa ref.") }, singleLine = true, modifier = Modifier.weight(0.7f))
            }
            OutlinedTextField(value = boatName, onValueChange = { boatName = it }, label = { Text("Lancha o lanchero") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Nota (ej. quedan 4 cupos)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (departureText.isNotBlank()) {
                        onPublishBoatReport(routeName, boatName.ifBlank { "Cooperativa" }, departureText, boatStatus, fareRef, note)
                        boatName = ""
                        departureText = ""
                        note = ""
                        showBoatForm = false
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Publicar salida")
            }
        }
    }

    if (boatReports.isNotEmpty()) {
        boatReports.take(8).forEach { rep ->
            val (sBg, sFg, sLabel) = when (rep.status) {
                "SALIENDO" -> Triple(if (isDark) NightGreenSoft else OpenGreenSoft, if (isDark) Color(0xFF8BE2C3) else OpenGreen, "Saliendo")
                "EN_ESPERA" -> Triple(if (isDark) NightYellowSoft else ChickYellowSoft, if (isDark) ChickYellow else NavyDeep, "En espera")
                "SUSPENDIDO" -> Triple(if (isDark) NightCoralSoft else CoralSoft, if (isDark) Color(0xFFFFB2A6) else CoralDeep, "Suspendido")
                else -> Triple(cs.surfaceVariant, cs.onSurfaceVariant, "Completo")
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cs.surface)
                    .border(1.dp, cs.outline, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(sLabel, sBg, sFg)
                        Text(rep.departureText, style = MaterialTheme.typography.labelLarge, color = cs.onSurface, fontWeight = FontWeight.Bold)
                        if (!rep.fareRef.isNullOrBlank()) {
                            Text(rep.fareRef, style = MaterialTheme.typography.labelSmall, color = CoralSunset)
                        }
                    }
                    Text("${rep.routeName} · ${rep.boatOrOperator}", style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                    if (!rep.note.isNullOrBlank()) {
                        Text(rep.note, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    }
                }
                if (isModerator || (currentUserId != null && rep.authorUid == currentUserId)) {
                    IconButton(onClick = { onDeleteBoatReport(rep.id) }) {
                        Icon(Icons.Rounded.Delete, "Eliminar reporte", tint = CoralSunset, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    // Base schedules
    Text("Horarios base diarios", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
    CumanaOfflineDirectory.MOCHIMA_BASE_SCHEDULES.forEach { sch ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(cs.surface)
                .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(sch.routeName, style = MaterialTheme.typography.titleSmall, color = cs.onSurface, modifier = Modifier.weight(1f))
                StatusPill(sch.fareRefUsd, if (isDark) NightYellowSoft else ChickYellowSoft, if (isDark) ChickYellow else NavyDeep)
            }
            Text("Muelle: ${sch.pier} · ${sch.durationMin}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.Schedule, null, tint = CoralSunset, modifier = Modifier.size(14.dp))
                Text("Ida: ${sch.departures}", style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
            }
            Text("Regreso: ${sch.returnWindow}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
        }
    }

    // Verified boat operators & posadas
    HorizontalDivider(color = cs.outlineVariant)
    Text("Lancheros y posadas verificadas", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
    CumanaOfflineDirectory.MOCHIMA_OPERATORS.forEach { op ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(cs.surface)
                .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = if (op.type == "POSADA") Icons.Rounded.Hotel else Icons.Rounded.DirectionsBoat,
                    contentDescription = null,
                    tint = if (op.type == "POSADA") ChickYellow else CoralSunset,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(op.name, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                    Text("${op.routeOrZone} · ${op.schedule}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { DeviceActions.dialPhone(context, op.phone) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Call, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Llamar")
                }
                Button(
                    onClick = {
                        DeviceActions.openWhatsApp(context, op.whatsapp, "Hola ${op.name}, vi su contacto en Primogénita Cumaná.")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Chat, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("WhatsApp")
                }
            }
        }
    }

    // Beaches with per-beach sea & wind state
    HorizontalDivider(color = cs.outlineVariant)
    Text("Playas y estado del mar", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
    beaches.forEach { beach ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(cs.surface)
                .border(1.dp, cs.outline, RoundedCornerShape(18.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PlacePhotoImage(
                photoUrl = beach.photoUrl,
                fallbackKey = beach.imageKey,
                contentDescription = beach.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 8f)
                    .clip(RoundedCornerShape(14.dp))
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                StatusPill(
                    text = beach.zone,
                    backgroundColor = if (beach.zone == "Cumaná") {
                        if (isDark) NightYellowSoft else ChickYellowSoft
                    } else {
                        if (isDark) cs.surfaceVariant else NavySoft
                    },
                    contentColor = if (beach.zone == "Cumaná" && isDark) ChickYellow else cs.onSurface
                )
                StatusPill(flagLabel, flagBg, flagFg)
            }
            Text(beach.name, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            if (weather != null) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.Waves, null, tint = CoralSunset, modifier = Modifier.size(14.dp))
                        Text(String.format(Locale.US, "Olas %.1f m", weather.waveHeightM), style = MaterialTheme.typography.labelSmall, color = cs.onSurface)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.Air, null, tint = cs.primary, modifier = Modifier.size(14.dp))
                        Text("${weather.windKmh.toInt()} km/h", style = MaterialTheme.typography.labelSmall, color = cs.onSurface)
                    }
                    Text(String.format(Locale.US, "Agua %.1f°C", weather.seaTempC), style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
            }
            Text(beach.description, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.DirectionsBoat, null, tint = CoralSunset, modifier = Modifier.size(16.dp))
                Text(beach.boatSchedule, style = MaterialTheme.typography.labelSmall, color = cs.onSurface)
            }
            Text("Acceso: ${beach.accessInfo}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)

            val reviewsForBeach = beachReports.filter { it.beachId == beach.id }
            var showReviewForm by remember(beach.id) { mutableStateOf(false) }
            var showReviewsList by remember(beach.id) { mutableStateOf(false) }
            if (reviewsForBeach.isNotEmpty()) {
                val avgClean = reviewsForBeach.map { it.cleanlinessRating }.average()
                val toldos = reviewsForBeach.map { it.toldoPriceUsd }.filter { it > 0.0 }
                val lunches = reviewsForBeach.map { it.lunchPriceUsd }.filter { it > 0.0 }
                val summaryParts = buildList {
                    add(String.format(Locale.US, "Limpieza %.1f/5", avgClean))
                    if (toldos.isNotEmpty()) add(String.format(Locale.US, "Toldo ~$%.0f", toldos.average()))
                    if (lunches.isNotEmpty()) add(String.format(Locale.US, "Almuerzo ~$%.0f", lunches.average()))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) NightYellowSoft else ChickYellowSoft)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Star, null, tint = if (isDark) ChickYellow else NavyDeep, modifier = Modifier.size(16.dp))
                    Text(
                        summaryParts.joinToString(" · ") + " (${reviewsForBeach.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) ChickYellow else NavyDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { DeviceActions.openExternalMap(context, beach.lat, beach.lng, beach.name) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Directions, null, tint = cs.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ruta", color = cs.primary)
                }
                Button(
                    onClick = { showReviewForm = !showReviewForm },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(if (showReviewForm) "Cerrar" else "Reseñar hoy")
                }
            }

            if (reviewsForBeach.isNotEmpty()) {
                TextButton(onClick = { showReviewsList = !showReviewsList }) {
                    Text(if (showReviewsList) "Ocultar reseñas" else "Ver reseñas (${reviewsForBeach.size})")
                }
            }

            if (showReviewsList) {
                reviewsForBeach.take(5).forEach { rv ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.surfaceVariant)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${rv.authorName} · Limpieza ${rv.cleanlinessRating}/5",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface
                            )
                            if (isModerator || (currentUserId != null && rv.authorUid == currentUserId)) {
                                IconButton(onClick = { onDeleteBeachReport(rv.id) }) {
                                    Icon(Icons.Rounded.Delete, "Eliminar reseña", tint = CoralDeep, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        val priceLine = buildList {
                            if (rv.toldoPriceUsd > 0.0) add(String.format(Locale.US, "Toldo $%.0f", rv.toldoPriceUsd))
                            if (rv.lunchPriceUsd > 0.0) add(String.format(Locale.US, "Almuerzo $%.0f", rv.lunchPriceUsd))
                            if (rv.parkingInfo.isNotBlank()) add("Estac.: ${rv.parkingInfo}")
                        }.joinToString(" · ")
                        if (priceLine.isNotBlank()) {
                            Text(priceLine, style = MaterialTheme.typography.labelSmall, color = CoralSunset)
                        }
                        if (!rv.note.isNullOrBlank()) {
                            Text(rv.note, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        }
                    }
                }
            }

            if (showReviewForm) {
                var rating by remember(beach.id) { mutableIntStateOf(4) }
                var parking by remember(beach.id) { mutableStateOf("") }
                var toldoText by remember(beach.id) { mutableStateOf("") }
                var lunchText by remember(beach.id) { mutableStateOf("") }
                var reviewNote by remember(beach.id) { mutableStateOf("") }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(cs.surfaceVariant)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Limpieza hoy:", style = MaterialTheme.typography.labelMedium, color = cs.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        (1..5).forEach { s ->
                            IconButton(onClick = { rating = s }) {
                                Icon(
                                    Icons.Rounded.Star,
                                    contentDescription = "$s estrellas",
                                    tint = if (s <= rating) ChickYellow else cs.outline
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = toldoText,
                            onValueChange = { toldoText = it },
                            label = { Text("Toldo USD") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lunchText,
                            onValueChange = { lunchText = it },
                            label = { Text("Almuerzo USD") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = parking,
                        onValueChange = { if (it.length <= 120) parking = it },
                        label = { Text("Estacionamiento (ej. Disponible $2)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reviewNote,
                        onValueChange = { if (it.length <= 240) reviewNote = it },
                        label = { Text("Comentario / comida recomendada") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onPublishBeachReport(
                                beach.id,
                                beach.name,
                                rating,
                                parking,
                                toldoText.replace(',', '.').toDoubleOrNull() ?: 0.0,
                                lunchText.replace(',', '.').toDoubleOrNull() ?: 0.0,
                                reviewNote
                            )
                            showReviewForm = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Publicar reseña")
                    }
                }
            }
        }
    }
}

@Composable
fun UtilitiesScheduleSectionContent(
    schedules: List<SectorScheduleEntity>,
    serviceHistory: List<CloudServiceHistory> = emptyList(),
    onUpdateSchedule: (
        sectorId: String,
        sectorName: String,
        waterStatus: String,
        waterNote: String,
        powerStatus: String,
        powerNote: String,
        gasNote: String
    ) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var editing by remember { mutableStateOf<SectorScheduleEntity?>(null) }

    Text("Agua, Luz y Gas", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)

    schedules.forEach { sec ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(cs.surface)
                .border(1.dp, cs.outline, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(sec.sectorName, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                    Text("Reporte: ${sec.reporterName} · ${sec.updatedLabel}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
                IconButton(onClick = { editing = sec }) {
                    Icon(Icons.Rounded.Edit, "Actualizar reporte de ${sec.sectorName}", tint = cs.primary)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.WaterDrop, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(16.dp))
                UtilityStatusBadge(sec.waterStatus)
                Text(sec.waterNote, style = MaterialTheme.typography.bodySmall, color = cs.onSurface, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Bolt, null, tint = CoralSunset, modifier = Modifier.size(16.dp))
                UtilityStatusBadge(sec.powerStatus)
                Text(sec.powerNote, style = MaterialTheme.typography.bodySmall, color = cs.onSurface, modifier = Modifier.weight(1f))
            }
            if (sec.gasNote.isNotBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocalFireDepartment, null, tint = CoralSunset, modifier = Modifier.size(16.dp))
                    Text("Gas: ${sec.gasNote}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
            }

            ServiceHistoryChart(
                sectorId = sec.sectorId,
                sectorName = sec.sectorName,
                history = serviceHistory
            )
        }
    }

    val target = editing
    if (target != null) {
        var waterStatus by remember(target) { mutableStateOf(target.waterStatus) }
        var waterNote by remember(target) { mutableStateOf(target.waterNote) }
        var powerStatus by remember(target) { mutableStateOf(target.powerStatus) }
        var powerNote by remember(target) { mutableStateOf(target.powerNote) }
        var gasNote by remember(target) { mutableStateOf(target.gasNote) }
        val options = listOf("ACTIVO" to "Activo", "PARCIAL" to "Parcial", "CORTE" to "Corte", "SIN_REPORTE" to "N/D")

        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Actualizar ${target.sectorName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Agua", style = MaterialTheme.typography.labelLarge, color = cs.onSurface)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        options.forEach { (code, label) ->
                            CategoryHeaderChip(label, waterStatus == code, { waterStatus = code }, accentSelected = NavyDeep)
                        }
                    }
                    OutlinedTextField(value = waterNote, onValueChange = { waterNote = it }, label = { Text("Nota de agua") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Text("Luz", style = MaterialTheme.typography.labelLarge, color = cs.onSurface)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        options.forEach { (code, label) ->
                            CategoryHeaderChip(label, powerStatus == code, { powerStatus = code }, accentSelected = CoralSunset)
                        }
                    }
                    OutlinedTextField(value = powerNote, onValueChange = { powerNote = it }, label = { Text("Nota de electricidad") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = gasNote, onValueChange = { gasNote = it }, label = { Text("Nota de gas / bombonas") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateSchedule(target.sectorId, target.sectorName, waterStatus, waterNote, powerStatus, powerNote, gasNote)
                        editing = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite)
                ) {
                    Text("Publicar")
                }
            },
            dismissButton = {
                TextButton(onClick = { editing = null }) {
                    Text("Cancelar", color = cs.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun UtilityStatusBadge(status: String) {
    val isDark = LocalIsDarkTheme.current
    val (bg, fg, label) = when (status) {
        "ACTIVO" -> Triple(if (isDark) NightGreenSoft else OpenGreenSoft, if (isDark) Color(0xFF8BE2C3) else OpenGreen, "Activo")
        "PARCIAL" -> Triple(if (isDark) NightYellowSoft else ChickYellowSoft, if (isDark) ChickYellow else NavyDeep, "Parcial")
        "CORTE" -> Triple(if (isDark) NightCoralSoft else CoralSoft, if (isDark) Color(0xFFFFB2A6) else CoralDeep, "Corte")
        else -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, "Sin rep.")
    }
    StatusPill(label, bg, fg)
}
