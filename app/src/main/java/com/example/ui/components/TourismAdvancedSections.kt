package com.example.ui.components

import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Anchor
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Sailing
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudTourBooking
import com.example.data.local.CumanaTourData
import com.example.data.local.WeatherCacheEntity
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.OpenGreenSoft
import com.example.ui.theme.PureWhite

private data class GuidedCircuit(
    val id: String,
    val title: String,
    val duration: String,
    val stops: List<String>,
    val focusLat: Double,
    val focusLng: Double
)

private val CUMANA_CIRCUITS = listOf(
    GuidedCircuit("circ_colonial", "Ruta colonial del Centro", "2 h a pie", listOf("Basílica Santa Inés", "Catedral Metropolitana", "Casa Andrés Eloy Blanco", "Plaza Bolívar"), 10.4638, -64.1731),
    GuidedCircuit("circ_castillos", "Ruta de castillos y fortalezas", "Medio día", listOf("Castillo San Antonio", "Fuerte Santa María", "Castillo de Araya"), 10.4621, -64.1714),
    GuidedCircuit("circ_gastro", "Ruta gastronómica Casacoima / San Luis", "3 h tarde", listOf("Empanadas del Mercado", "Paseo Playa San Luis", "Cocadas del Bulevar"), 10.4498, -64.2055)
)

private data class SucreEfemeride(val dateLabel: String, val title: String, val place: String, val hourText: String)

private val SUCRE_EFEMERIDES = listOf(
    SucreEfemeride("21 Ene", "Fiestas Patronales de Santa Inés", "Casco Histórico de Cumaná", "Misa y procesión tradicional"),
    SucreEfemeride("Febrero", "Carnavales Internacionales de Carúpano", "Av. Perimetral de Carúpano", "Comparsas y carrozas de Sucre"),
    SucreEfemeride("8 Sep", "Día de la Virgen del Valle", "Cumaná, Mochima y Carúpano", "Procesión marinera en el Golfo"),
    SucreEfemeride("27 Nov", "Fundación de Cumaná (1515)", "Plaza Pichincha y Río Manzanares", "Actos culturales de La Primogénita")
)

private data class OrientalPhrase(val phrase: String, val meaning: String, val example: String)

private val ORIENTAL_PHRASES = listOf(
    OrientalPhrase("¡Na' guará / Ay vale!", "Expresión de asombro o énfasis oriental", "\"¡Ay vale, qué sabrosa quedó esa empanada de cazón!\""),
    OrientalPhrase("Toche / Chamo", "Forma amistosa de llamar a un conocido", "\"Chamo, el peñero sale ahorita a las 8.\""),
    OrientalPhrase("Ñapa", "Regalo o extra que da el vendedor al comprar", "\"Dame cinco empanadas con su ñapa de picante.\""),
    OrientalPhrase("Guataco / Coroto", "Objeto, utensilio o equipaje de playa", "\"Agarra los corotos que nos vamos a Playa Colorada.\""),
    OrientalPhrase("Cumanagoto", "Orgullo indígena y gentilicio histórico de Sucre", "\"Música y tambor con raíz cumanagota.\"")
)

// #36 Guided Thematic Circuits + #41 Passport Stamps + #43 Slang Dictionary
@Composable
fun CircuitsPassportAndSlangSection(
    visitedSpots: Set<String>,
    onFocusOnMap: (Double, Double, String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val allCollectibles = CumanaTourData.HISTORIC_STOPS.size + CumanaTourData.MOCHIMA_CHECKLIST.size
    val unlocked = visitedSpots.size

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // #41 Pasaporte Primogénita
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(NavyDeep)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ChickYellow)
                    Text("Pasaporte Primogénita", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                }
                StatusPill("$unlocked / $allCollectibles sellos", ChickYellow, NavyDeep)
            }
            LinearProgressIndicator(
                progress = { (unlocked.toFloat() / allCollectibles.coerceAtLeast(1)).coerceIn(0f, 1f) },
                color = ChickYellow,
                trackColor = PureWhite.copy(alpha = 0.2f),
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(99.dp))
            )
            Text(
                when {
                    unlocked >= allCollectibles -> "🏅 ¡Maestro Cumanagoto! Completaste todos los sellos."
                    unlocked >= 6 -> "🌟 Explorador de Sucre · Sigue sellando paradas."
                    else -> "Visita castillos, iglesias y playas para desbloquear sellos coleccionables."
                },
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.85f)
            )
        }

        // #36 Guided Thematic Circuits
        Text("Rutas guiadas temáticas", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
        CUMANA_CIRCUITS.forEach { circuit ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cs.surface)
                    .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.DirectionsWalk, contentDescription = null, tint = CoralSunset, modifier = Modifier.size(18.dp))
                        Text(circuit.title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                    }
                    StatusPill(circuit.duration, ChickYellowSoft, NavyDeep)
                }
                Text(circuit.stops.joinToString(" → "), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                OutlinedButton(
                    onClick = { onFocusOnMap(circuit.focusLat, circuit.focusLng, "") },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Iniciar circuito en el mapa")
                }
            }
        }

        // #43 Oriental Slang Dictionary
        Text("Frases y modismos orientales", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
        ORIENTAL_PHRASES.forEach { item ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cs.surface)
                    .border(1.dp, cs.outline, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(16.dp))
                    Text(item.phrase, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                }
                Text(item.meaning, style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                Text(item.example, style = MaterialTheme.typography.labelSmall, color = CoralSunset)
            }
        }
    }
}

// #39 Boat & Toldo Reservations + #42 Marine / Tide / Snorkel Hourly Guide
@Composable
fun MarineGuideAndReservationsSection(
    weather: WeatherCacheEntity,
    bookings: List<CloudTourBooking>,
    onCreateTourBooking: (targetName: String, type: String, dateText: String, people: Int, wa: String, note: String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var target by remember { mutableStateOf("Playa Blanca · Embarcadero Mochima") }
    var bookingType by remember { mutableStateOf("PASEO_LANCHA") }
    var dateText by remember { mutableStateOf("Sábado 8:00 AM") }
    var people by remember { mutableIntStateOf(4) }
    var wa by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // #42 Extended Hourly Marine Guide
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(cs.surface)
                .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Anchor, contentDescription = null, tint = NavyDeep)
                Text("Mareas, oleaje y careteo por hora", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            }
            listOf(
                Triple("07:00 - 10:00", "Marea baja · Mar calma (${weather.waveHeightM} m)", "Visibilidad óptima snorkel 8-12 m · UV moderado"),
                Triple("10:00 - 14:00", "Viento ${weather.windKmh.toInt()} km/h · Brisa firme", "UV Alto (protector solar) · Buen traslado en lancha"),
                Triple("14:00 - 17:30", "Pleamar vespertina · Retorno peñeros", "Oleaje moderado en mar abierto · Ideal pesca costera")
            ).forEach { (hour, sea, extra) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NavySoft)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(hour, style = MaterialTheme.typography.labelLarge, color = NavyDeep, fontWeight = FontWeight.Bold, modifier = Modifier.width(96.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sea, style = MaterialTheme.typography.labelMedium, color = NavyDeep)
                        Text(extra, style = MaterialTheme.typography.labelSmall, color = NavyDeep.copy(alpha = 0.78f))
                    }
                }
            }
        }

        // #39 Boat & Toldo Community Booking
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(cs.surface)
                .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Sailing, contentDescription = null, tint = CoralSunset)
                Text("Apartar lancha o toldo comunitario", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CategoryHeaderChip("Paseo lancha", bookingType == "PASEO_LANCHA", { bookingType = "PASEO_LANCHA" }, accentSelected = NavyDeep)
                CategoryHeaderChip("Toldo en playa", bookingType == "TOLDO_PLAYA", { bookingType = "TOLDO_PLAYA" }, accentSelected = ChickYellow, contentSelected = NavyDeep)
            }
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Playa Blanca · Mochima", "Las Maritas · Mochima", "Playa San Luis · Toldo", "Isla Larga").forEach { place ->
                    CategoryHeaderChip(place, target == place, { target = place }, accentSelected = CoralSunset)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text("Fecha / hora") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = { people = (people % 12) + 1 }, modifier = Modifier.height(54.dp)) {
                    Text("$people pers.")
                }
            }
            OutlinedTextField(value = wa, onValueChange = { wa = it }, label = { Text("Tu WhatsApp de contacto") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Nota (sillas, hielera, salida)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onCreateTourBooking(target, bookingType, dateText, people, wa, note)
                    note = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Solicitar reserva")
            }
            bookings.take(3).forEach { bk ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpenGreenSoft)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${bk.targetName} · ${bk.dateText} (${bk.peopleCount} p.)", style = MaterialTheme.typography.labelSmall, color = NavyDeep)
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = OpenGreen, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// #40 Sucre Patronal Festivities & Efemerides Calendar
@Composable
fun SucreEfemeridesSection() {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Efemérides y fiestas patronales de Sucre", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
        SUCRE_EFEMERIDES.forEach { ef ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cs.surface)
                    .border(1.dp, cs.outline, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(ef.dateLabel, ChickYellowSoft, NavyDeep)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(ef.title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                    Text("${ef.place} · ${ef.hourText}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_INSERT)
                            .setData(CalendarContract.Events.CONTENT_URI)
                            .putExtra(CalendarContract.Events.TITLE, ef.title)
                            .putExtra(CalendarContract.Events.EVENT_LOCATION, ef.place)
                            .putExtra(CalendarContract.Events.DESCRIPTION, ef.hourText)
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Event, contentDescription = "Recordar en calendario", modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
