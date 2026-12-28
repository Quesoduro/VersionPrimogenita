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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudMedicineReport
import com.example.data.cloud.CloudStationReport
import com.example.data.cloud.CloudTransitReport
import com.example.data.local.AnchorStation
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
import com.example.ui.theme.SlateMuted
import com.example.util.CUMANA_SECTORS
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatRelativeTime(millis: Long?): String {
    if (millis == null || millis <= 0L) return "Sin reporte"
    val diffMin = ((System.currentTimeMillis() - millis) / 60_000L).coerceAtLeast(0L)
    return when {
        diffMin < 1 -> "Hace segundos"
        diffMin < 60 -> "Hace $diffMin min"
        diffMin < 1440 -> "Hace ${diffMin / 60} h"
        else -> SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(millis))
    }
}

@Composable
fun StationsLiveSection(
    stationReports: List<CloudStationReport>,
    onUpdateStation: (AnchorStation, String, String) -> Unit,
    onReportStation: (CloudStationReport) -> Unit,
    medicineReports: List<CloudMedicineReport> = emptyList(),
    bcvUsdRate: Double = 54.80,
    currentUserId: String? = null,
    isModerator: Boolean = false,
    onPublishMedicine: (medicine: String, pharmacy: String, sector: String, priceUsd: Double, stockStatus: String, note: String) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteMedicine: (String) -> Unit = {},
    onReportMedicine: (CloudMedicineReport) -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    var mode by remember { mutableStateOf("ESTACIONES") } // ESTACIONES, MEDICAMENTOS
    var filterType by remember { mutableStateOf("TODOS") }
    var editingStation by remember { mutableStateOf<AnchorStation?>(null) }
    var selectedStatus by remember { mutableStateOf("SIN_COLA") }
    var statusNote by remember { mutableStateOf("") }

    val reportsById = remember(stationReports) { stationReports.associateBy { it.id } }
    val stations = remember(filterType) {
        if (filterType == "TODOS") CumanaTourData.ANCHOR_STATIONS
        else CumanaTourData.ANCHOR_STATIONS.filter { it.stationType == filterType }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Gasolina, farmacias y medicamentos",
            style = MaterialTheme.typography.titleMedium,
            color = cs.onSurface
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CategoryHeaderChip(
                label = "Estaciones",
                selected = mode == "ESTACIONES",
                onClick = { mode = "ESTACIONES" },
                accentSelected = NavyDeep
            )
            CategoryHeaderChip(
                label = "Medicamentos (${medicineReports.size})",
                selected = mode == "MEDICAMENTOS",
                onClick = { mode = "MEDICAMENTOS" },
                accentSelected = OpenGreen,
                contentSelected = PureWhite
            )
        }

        if (mode == "MEDICAMENTOS") {
            MedicineStockPanel(
                reports = medicineReports,
                bcvUsdRate = bcvUsdRate,
                currentUserId = currentUserId,
                isModerator = isModerator,
                onPublish = onPublishMedicine,
                onDelete = onDeleteMedicine,
                onReport = onReportMedicine
            )
            Spacer(Modifier.height(10.dp))
            return@Column
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("TODOS" to "Todas", "GASOLINA" to "Gasolina", "FARMACIA" to "Farmacias").forEach { (key, label) ->
                FilterChip(
                    selected = filterType == key,
                    onClick = { filterType = key },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NavyDeep,
                        selectedLabelColor = PureWhite
                    )
                )
            }
        }

        stations.forEach { anchor ->
            val live = reportsById[anchor.id]
            val statusLabel = when (live?.status) {
                "SIN_COLA" -> "Sin cola"
                "COLA_CORTA" -> "Cola corta"
                "COLA_LARGA" -> "Cola larga"
                "SIN_COMBUSTIBLE" -> "Sin gasolina"
                "ABIERTA" -> "Abierta"
                "CERRADA" -> "Cerrada"
                else -> "Sin reporte"
            }
            val (bg, fg) = when (live?.status) {
                "SIN_COLA", "ABIERTA" -> OpenGreenSoft to OpenGreen
                "COLA_CORTA" -> ChickYellowSoft to NavyDeep
                "COLA_LARGA", "SIN_COMBUSTIBLE", "CERRADA" -> CoralSoft to CoralDeep
                else -> NavySoft to SlateMuted
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PureWhite)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            if (anchor.stationType == "GASOLINA") Icons.Rounded.LocalGasStation else Icons.Rounded.LocalPharmacy,
                            contentDescription = null,
                            tint = if (anchor.stationType == "GASOLINA") CoralDeep else OpenGreen
                        )
                        Column {
                            Text(anchor.name, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                            Text(anchor.sector, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                        }
                    }
                    StatusPill(statusLabel, bg, fg)
                }

                if (live != null) {
                    Text(
                        "${formatRelativeTime(live.updatedAt?.toDate()?.time)} · Por ${live.reporterName}${if (live.note.isNotBlank()) " · ${live.note}" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMuted
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            editingStation = if (editingStation?.id == anchor.id) null else anchor
                            selectedStatus = if (anchor.stationType == "GASOLINA") "SIN_COLA" else "ABIERTA"
                            statusNote = live?.note.orEmpty()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChickYellow, contentColor = NavyDeep),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(if (editingStation?.id == anchor.id) "Cancelar" else "Reportar estado")
                    }
                    if (live != null) {
                        IconButton(onClick = { onReportStation(live) }) {
                            Icon(Icons.Rounded.Flag, contentDescription = "Reportar dato incorrecto", tint = SlateMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                if (editingStation?.id == anchor.id) {
                    val options = if (anchor.stationType == "GASOLINA") {
                        listOf("SIN_COLA" to "Sin cola", "COLA_CORTA" to "Cola corta", "COLA_LARGA" to "Cola larga", "SIN_COMBUSTIBLE" to "Sin gasolina")
                    } else {
                        listOf("ABIERTA" to "Abierta", "CERRADA" to "Cerrada")
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        options.forEach { (k, label) ->
                            FilterChip(
                                selected = selectedStatus == k,
                                onClick = { selectedStatus = k },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NavyDeep,
                                    selectedLabelColor = PureWhite
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = statusNote,
                        onValueChange = { statusNote = it },
                        label = { Text("Nota (tipo combustible, pago, horario)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onUpdateStation(anchor, selectedStatus, statusNote)
                            editingStation = null
                            statusNote = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Confirmar")
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun MedicineStockPanel(
    reports: List<CloudMedicineReport>,
    bcvUsdRate: Double,
    currentUserId: String?,
    isModerator: Boolean,
    onPublish: (String, String, String, Double, String, String) -> Unit,
    onDelete: (String) -> Unit,
    onReport: (CloudMedicineReport) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    var search by remember { mutableStateOf("") }
    var stockFilter by remember { mutableStateOf("TODOS") }
    var showForm by remember { mutableStateOf(false) }

    var medName by remember { mutableStateOf("") }
    var pharmacyName by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf("Centro") }
    var priceUsdText by remember { mutableStateOf("") }
    var stockStatus by remember { mutableStateOf("DISPONIBLE") }
    var note by remember { mutableStateOf("") }

    val filtered = remember(reports, search, stockFilter) {
        val q = search.trim().lowercase(Locale.getDefault())
        reports.filter { r ->
            val matchStock = stockFilter == "TODOS" || r.stockStatus == stockFilter
            val matchQ = q.isEmpty() ||
                r.medicineName.lowercase(Locale.getDefault()).contains(q) ||
                r.pharmacyName.lowercase(Locale.getDefault()).contains(q) ||
                r.sector.lowercase(Locale.getDefault()).contains(q)
            matchStock && matchQ
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Stock en farmacias", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
            Button(
                onClick = { showForm = !showForm },
                colors = ButtonDefaults.buttonColors(containerColor = OpenGreen, contentColor = PureWhite),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                Text(if (showForm) "Cerrar" else "Reportar")
            }
        }

        if (showForm) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cs.surface)
                    .border(1.dp, OpenGreen, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = medName,
                    onValueChange = { medName = it },
                    label = { Text("Medicamento (ej. Losartán 50mg)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pharmacyName,
                    onValueChange = { pharmacyName = it },
                    label = { Text("Farmacia o punto de salud") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CUMANA_SECTORS.forEach { s ->
                        CategoryHeaderChip(s, sector == s, { sector = s }, accentSelected = NavyDeep)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "DISPONIBLE" to "Disponible",
                        "POCAS_UNIDADES" to "Pocas",
                        "AGOTADO" to "Agotado"
                    ).forEach { (code, label) ->
                        CategoryHeaderChip(
                            label = label,
                            selected = stockStatus == code,
                            onClick = { stockStatus = code },
                            accentSelected = when (code) {
                                "DISPONIBLE" -> OpenGreen
                                "POCAS_UNIDADES" -> ChickYellow
                                else -> CoralSunset
                            },
                            contentSelected = if (code == "POCAS_UNIDADES") NavyDeep else PureWhite
                        )
                    }
                }
                OutlinedTextField(
                    value = priceUsdText,
                    onValueChange = { priceUsdText = it },
                    label = { Text("Precio ref. USD (0 = consultar)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 200) note = it },
                    label = { Text("Nota opcional (presentación, receta)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val usd = priceUsdText.replace(',', '.').toDoubleOrNull() ?: 0.0
                        onPublish(medName, pharmacyName, sector, usd, stockStatus, note)
                        medName = ""
                        pharmacyName = ""
                        priceUsdText = ""
                        note = ""
                        showForm = false
                    },
                    enabled = medName.trim().length >= 2 && pharmacyName.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Publicar stock")
                }
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Buscar medicamento, farmacia o sector...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = cs.primary) },
            trailingIcon = {
                if (search.isNotBlank()) {
                    IconButton(onClick = { search = "" }) {
                        Icon(Icons.Rounded.Close, "Limpiar búsqueda")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "TODOS" to "Todos",
                "DISPONIBLE" to "Disponible",
                "POCAS_UNIDADES" to "Pocas unid.",
                "AGOTADO" to "Agotado"
            ).forEach { (code, label) ->
                CategoryHeaderChip(label, stockFilter == code, { stockFilter = code }, accentSelected = NavyDeep)
            }
        }

        if (filtered.isEmpty()) {
            Text(
                "Sin reportes aún. Publica dónde conseguiste un medicamento.",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            filtered.forEach { rep ->
                val (sBg, sFg, sLabel) = when (rep.stockStatus) {
                    "DISPONIBLE" -> Triple(if (isDark) NightGreenSoft else OpenGreenSoft, if (isDark) Color(0xFF8BE2C3) else OpenGreen, "Disponible")
                    "POCAS_UNIDADES" -> Triple(if (isDark) NightYellowSoft else ChickYellowSoft, if (isDark) ChickYellow else NavyDeep, "Pocas unid.")
                    else -> Triple(if (isDark) NightCoralSoft else CoralSoft, if (isDark) Color(0xFFFFB2A6) else CoralDeep, "Agotado")
                }
                val bsPrice = if (rep.priceBs > 0.0) rep.priceBs else rep.priceUsd * bcvUsdRate
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(cs.surface)
                        .border(1.dp, cs.outline, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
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
                            Icon(Icons.Rounded.LocalPharmacy, null, tint = OpenGreen, modifier = Modifier.size(18.dp))
                            Text(rep.medicineName, style = MaterialTheme.typography.titleSmall, color = cs.onSurface, fontWeight = FontWeight.Bold)
                        }
                        StatusPill(sLabel, sBg, sFg)
                    }
                    Text("${rep.pharmacyName} · ${rep.sector}", style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                    if (rep.priceUsd > 0.0) {
                        Text(
                            String.format(Locale.US, "Ref: $%.2f · Bs. %.2f", rep.priceUsd, bsPrice),
                            style = MaterialTheme.typography.labelLarge,
                            color = CoralSunset,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (!rep.note.isNullOrBlank()) {
                        Text(rep.note, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${formatRelativeTime(rep.createdAt?.toDate()?.time)} · Por ${rep.authorName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                        Row {
                            if (isModerator || (currentUserId != null && rep.authorUid == currentUserId)) {
                                IconButton(onClick = { onDelete(rep.id) }) {
                                    Icon(Icons.Rounded.Delete, "Eliminar reporte", tint = CoralDeep, modifier = Modifier.size(18.dp))
                                }
                            } else {
                                IconButton(onClick = { onReport(rep) }) {
                                    Icon(Icons.Rounded.Flag, "Reportar dato incorrecto", tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransitLiveReportsPanel(
    transitReports: List<CloudTransitReport>,
    bcvUsdRate: Double,
    onPublishTransitReport: (String, String, String, Double, String) -> Unit
) {
    var routeName by remember { mutableStateOf(CumanaTourData.TRANSIT_LINES.first().name) }
    var routeType by remember { mutableStateOf("BUSETA") }
    var reportType by remember { mutableStateOf("DISPONIBLE") }
    var fareBsText by remember { mutableStateOf("25") }
    var note by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Rutas en vivo", style = MaterialTheme.typography.titleMedium, color = NavyDeep)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(PureWhite)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CumanaTourData.TRANSIT_LINES.forEach { line ->
                    FilterChip(
                        selected = routeName == line.name,
                        onClick = {
                            routeName = line.name
                            routeType = line.routeType
                            fareBsText = line.baseFareBs.toInt().toString()
                        },
                        label = { Text(line.name.take(24)) }
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("DISPONIBLE" to "Disponible", "SIN_COLA" to "Sin cola", "COLA" to "Cola", "DESVIO" to "Desvío", "TARIFA" to "Tarifa")
                    .forEach { (k, label) ->
                        FilterChip(
                            selected = reportType == k,
                            onClick = { reportType = k },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChickYellow,
                                selectedLabelColor = NavyDeep
                            )
                        )
                    }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = fareBsText,
                    onValueChange = { fareBsText = it },
                    label = { Text("Tarifa Bs") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(0.42f)
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Estado o desvío") },
                    singleLine = true,
                    modifier = Modifier.weight(0.58f)
                )
            }
            Button(
                onClick = {
                    val fare = fareBsText.replace(",", ".").toDoubleOrNull() ?: 0.0
                    onPublishTransitReport(routeName, routeType, reportType, fare, note)
                    note = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.DirectionsBus, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("Publicar")
            }
        }

        if (transitReports.isEmpty()) {
            Text(
                "Sin reportes aún.",
                style = MaterialTheme.typography.bodySmall,
                color = SlateMuted
            )
        } else {
            transitReports.take(12).forEach { r ->
                val usd = if (bcvUsdRate > 0) r.fareBs / bcvUsdRate else 0.0
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PureWhite)
                        .border(1.dp, NavySoft, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusPill(r.reportType, ChickYellowSoft, NavyDeep)
                        Text(
                            "Bs. ${String.format("%.0f", r.fareBs)} (~$${String.format("%.2f", usd)})",
                            style = MaterialTheme.typography.labelMedium,
                            color = OpenGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(r.routeName, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                    if (r.note.isNotBlank()) {
                        Text(r.note, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                    Text(
                        "${formatRelativeTime(r.createdAt?.toDate()?.time)} · ${r.authorName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMuted
                    )
                }
            }
        }
    }
}
