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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.example.R
import com.example.data.cloud.CloudBeachReport
import com.example.data.cloud.CloudBoatReport
import com.example.data.cloud.CloudCulturalEvent
import com.example.data.cloud.CloudMedicineReport
import com.example.data.cloud.CloudPriceReport
import com.example.data.cloud.CloudServiceHistory
import com.example.data.cloud.CloudStationReport
import com.example.data.cloud.CloudTechnicianAvailability
import com.example.data.cloud.CloudTransitReport
import com.example.data.local.AnchorStation
import com.example.data.local.BeachGuideEntity
import com.example.data.local.ClassifiedEntity
import com.example.data.local.CumanaOfflineDirectory
import com.example.data.local.EmergencyEntity
import com.example.data.local.SectorScheduleEntity
import com.example.data.local.TransitRouteEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WeatherCacheEntity
import com.example.ui.state.ServiceHubSection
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
import com.example.util.AudioGuideLanguage
import com.example.util.CUMANA_SECTORS
import com.example.util.DeviceActions
import java.util.Locale

data class ServicesExpansionState(
    val currentUserId: String? = null,
    val isModerator: Boolean = false,
    val bcvUsdRate: Double = 54.80,
    val bcvEurRate: Double = 59.20,
    val bcvLabel: String = "Caché local",
    val isRefreshingBcv: Boolean = false,
    val prices: List<CloudPriceReport> = emptyList(),
    val transitReports: List<CloudTransitReport> = emptyList(),
    val stationReports: List<CloudStationReport> = emptyList(),
    val events: List<CloudCulturalEvent> = emptyList(),
    val savedEventIds: Set<String> = emptySet(),
    val serviceHistory: List<CloudServiceHistory> = emptyList(),
    val boatReports: List<CloudBoatReport> = emptyList(),
    val beachReports: List<CloudBeachReport> = emptyList(),
    val medicineReports: List<CloudMedicineReport> = emptyList(),
    val technicianAvailability: List<CloudTechnicianAvailability> = emptyList(),
    val myTechAvailability: CloudTechnicianAvailability? = null,
    val activeTourStopIndex: Int = 0,
    val audioLanguage: AudioGuideLanguage = AudioGuideLanguage.ES,
    val isAudioSpeaking: Boolean = false,
    val audioError: String? = null,
    val visitedSpots: Set<String> = emptySet(),
    val onSelectAudioLanguage: (AudioGuideLanguage) -> Unit = {},
    val onRefreshBcv: () -> Unit = {},
    val onManualBcv: (Double, Double) -> Unit = { _, _ -> },
    val onPublishPrice: (String, String, String, String, Double, String) -> Unit = { _, _, _, _, _, _ -> },
    val onDeletePrice: (String) -> Unit = {},
    val onReportPrice: (CloudPriceReport) -> Unit = {},
    val onPublishTransitReport: (String, String, String, Double, String) -> Unit = { _, _, _, _, _ -> },
    val onUpdateStation: (AnchorStation, String, String) -> Unit = { _, _, _ -> },
    val onReportStation: (CloudStationReport) -> Unit = {},
    val onPublishMedicine: (String, String, String, Double, String, String) -> Unit = { _, _, _, _, _, _ -> },
    val onDeleteMedicine: (String) -> Unit = {},
    val onReportMedicine: (CloudMedicineReport) -> Unit = {},
    val onPublishBeachReport: (String, String, Int, String, Double, Double, String) -> Unit = { _, _, _, _, _, _, _ -> },
    val onDeleteBeachReport: (String) -> Unit = {},
    val onPublishEvent: (String, String, String, String, String, Long, String) -> Unit = { _, _, _, _, _, _, _ -> },
    val onDeleteEvent: (String) -> Unit = {},
    val onToggleReminder: (String) -> Unit = {},
    val onPublishBoatReport: (String, String, String, String, String, String) -> Unit = { _, _, _, _, _, _ -> },
    val onDeleteBoatReport: (String) -> Unit = {},
    val onSetTechAvailability: (Boolean, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    val onSelectTourStop: (Int) -> Unit = {},
    val onPlayTourStop: (Int) -> Unit = {},
    val onStopTourAudio: () -> Unit = {},
    val onToggleSpotVisited: (String) -> Unit = {},
    val onOfferClassified: (ClassifiedEntity) -> Unit = {},
    val onReportClassified: (ClassifiedEntity) -> Unit = {}
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesHubSheet(
    section: ServiceHubSection,
    emergencies: List<EmergencyEntity>,
    weather: WeatherCacheEntity,
    isRefreshingWeather: Boolean,
    beaches: List<BeachGuideEntity>,
    sectorSchedules: List<SectorScheduleEntity>,
    transitRoutes: List<TransitRouteEntity>,
    classifieds: List<ClassifiedEntity>,
    profile: UserProfileEntity,
    onSelectSection: (ServiceHubSection) -> Unit,
    onRefreshWeather: () -> Unit,
    onUpdateSectorSchedule: (String, String, String, String, String, String, String) -> Unit,
    onPublishClassified: (String, String, String, String, String, String) -> Unit,
    onUpdateRates: (Double, Double) -> Unit,
    onCopyResult: (String) -> Unit,
    expansion: ServicesExpansionState = ServicesExpansionState(),
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Servicios",
                        style = MaterialTheme.typography.headlineSmall,
                        color = cs.onBackground
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = cs.onBackground)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryHeaderChip("SOS y Turno", section == ServiceHubSection.EMERGENCY, { onSelectSection(ServiceHubSection.EMERGENCY) }, accentSelected = CoralSunset, contentSelected = PureWhite)
                CategoryHeaderChip("Clima y Mar", section == ServiceHubSection.WEATHER, { onSelectSection(ServiceHubSection.WEATHER) }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                CategoryHeaderChip("Mochima", section == ServiceHubSection.MOCHIMA, { onSelectSection(ServiceHubSection.MOCHIMA) }, accentSelected = NavyDeep)
                CategoryHeaderChip("Agua/Luz/Gas", section == ServiceHubSection.UTILITIES, { onSelectSection(ServiceHubSection.UTILITIES) }, accentSelected = CoralSunset, contentSelected = PureWhite)
                CategoryHeaderChip("Rutas", section == ServiceHubSection.TRANSIT, { onSelectSection(ServiceHubSection.TRANSIT) }, accentSelected = NavyDeep)
                CategoryHeaderChip("Clasificados", section == ServiceHubSection.CLASSIFIEDS, { onSelectSection(ServiceHubSection.CLASSIFIEDS) }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                CategoryHeaderChip("Gas/Farmacia", section == ServiceHubSection.STATIONS, { onSelectSection(ServiceHubSection.STATIONS) }, accentSelected = CoralSunset, contentSelected = PureWhite)
                CategoryHeaderChip("BCV/Precios", section == ServiceHubSection.PRICES, { onSelectSection(ServiceHubSection.PRICES) }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                CategoryHeaderChip("Agenda", section == ServiceHubSection.AGENDA, { onSelectSection(ServiceHubSection.AGENDA) }, accentSelected = NavyDeep)
                CategoryHeaderChip("Audioguía", section == ServiceHubSection.TOUR, { onSelectSection(ServiceHubSection.TOUR) }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                CategoryHeaderChip("Calculadora", section == ServiceHubSection.CALCULATOR, { onSelectSection(ServiceHubSection.CALCULATOR) }, accentSelected = NavyDeep)
            }
            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (section) {
                    ServiceHubSection.EMERGENCY -> EmergencySectionContent(emergencies, profile, expansion)
                    ServiceHubSection.WEATHER -> WeatherMarineSectionContent(weather, isRefreshingWeather, onRefreshWeather)
                    ServiceHubSection.MOCHIMA -> MochimaGuideSectionContent(
                        beaches = beaches,
                        weather = weather,
                        boatReports = expansion.boatReports,
                        beachReports = expansion.beachReports,
                        currentUserId = expansion.currentUserId,
                        isModerator = expansion.isModerator,
                        onPublishBoatReport = expansion.onPublishBoatReport,
                        onDeleteBoatReport = expansion.onDeleteBoatReport,
                        onPublishBeachReport = expansion.onPublishBeachReport,
                        onDeleteBeachReport = expansion.onDeleteBeachReport
                    )
                    ServiceHubSection.UTILITIES -> UtilitiesScheduleSectionContent(
                        schedules = sectorSchedules,
                        serviceHistory = expansion.serviceHistory,
                        onUpdateSchedule = onUpdateSectorSchedule
                    )
                    ServiceHubSection.TRANSIT -> TransitSectionContent(transitRoutes, expansion)
                    ServiceHubSection.CLASSIFIEDS -> ClassifiedsSectionContent(classifieds, onPublishClassified, expansion)
                    ServiceHubSection.CALCULATOR -> CalculatorSectionContent(
                        profile = profile.copy(
                            exchangeRate = expansion.bcvUsdRate,
                            euroRate = expansion.bcvEurRate
                        ),
                        onUpdateRates = { u, e ->
                            onUpdateRates(u, e)
                            expansion.onManualBcv(u, e)
                        },
                        onCopyResult = onCopyResult
                    )
                    ServiceHubSection.PRICES -> PricesAndBcvSection(
                        usdRate = expansion.bcvUsdRate,
                        eurRate = expansion.bcvEurRate,
                        bcvLabel = expansion.bcvLabel,
                        isRefreshingBcv = expansion.isRefreshingBcv,
                        prices = expansion.prices,
                        currentUserId = expansion.currentUserId,
                        onRefreshBcv = expansion.onRefreshBcv,
                        onManualBcv = expansion.onManualBcv,
                        onPublishPrice = expansion.onPublishPrice,
                        onDeletePrice = expansion.onDeletePrice,
                        onReportPrice = expansion.onReportPrice
                    )
                    ServiceHubSection.STATIONS -> StationsLiveSection(
                        stationReports = expansion.stationReports,
                        onUpdateStation = expansion.onUpdateStation,
                        onReportStation = expansion.onReportStation,
                        medicineReports = expansion.medicineReports,
                        bcvUsdRate = expansion.bcvUsdRate,
                        currentUserId = expansion.currentUserId,
                        isModerator = expansion.isModerator,
                        onPublishMedicine = expansion.onPublishMedicine,
                        onDeleteMedicine = expansion.onDeleteMedicine,
                        onReportMedicine = expansion.onReportMedicine
                    )
                    ServiceHubSection.AGENDA -> AgendaSection(
                        events = expansion.events,
                        savedEventIds = expansion.savedEventIds,
                        currentUserId = expansion.currentUserId,
                        onPublishEvent = expansion.onPublishEvent,
                        onDeleteEvent = expansion.onDeleteEvent,
                        onToggleReminder = expansion.onToggleReminder
                    )
                    ServiceHubSection.TOUR -> TourAndAudioSection(
                        activeStopIndex = expansion.activeTourStopIndex,
                        isSpeaking = expansion.isAudioSpeaking,
                        audioError = expansion.audioError,
                        visitedSpots = expansion.visitedSpots,
                        audioLanguage = expansion.audioLanguage,
                        onSelectLanguage = expansion.onSelectAudioLanguage,
                        onSelectStop = expansion.onSelectTourStop,
                        onPlayStop = expansion.onPlayTourStop,
                        onStopAudio = expansion.onStopTourAudio,
                        onToggleVisited = expansion.onToggleSpotVisited
                    )
                }
            }
        }
    }
}

@Composable
private fun EmergencySectionContent(
    emergencies: List<EmergencyEntity>,
    profile: UserProfileEntity,
    expansion: ServicesExpansionState
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    var subTab by remember { mutableStateOf("SOS") } // SOS, CLINICA, VETERINARIA, INTERNET, TECNICOS

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf(
            "SOS" to "Emergencias",
            "CLINICA" to "Clínicas",
            "VETERINARIA" to "Veterinarias",
            "INTERNET" to "Internet",
            "TECNICOS" to "Técnicos"
        ).forEach { (code, label) ->
            CategoryHeaderChip(
                label = label,
                selected = subTab == code,
                onClick = { subTab = code },
                accentSelected = if (code == "SOS") CoralSunset else NavyDeep,
                contentSelected = PureWhite
            )
        }
    }

    when (subTab) {
        "SOS" -> {
            val urgentList = emergencies.filter { it.type == "EMERGENCIA" }
            val pharmacies = emergencies.filter { it.type == "FARMACIA_TURNO" }

            Text("Emergencias 24H", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
            urgentList.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surface)
                        .border(1.dp, CoralSoft, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (isDark) NightCoralSoft else CoralSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.LocalHospital, null, tint = if (isDark) Color(0xFFFFB2A6) else CoralDeep, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                        Text("${item.sector} · ${item.schedule}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        Text(item.phone, style = MaterialTheme.typography.labelLarge, color = CoralSunset)
                    }
                    Button(
                        onClick = { DeviceActions.dialPhone(context, item.phone) },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Call, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Llamar")
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text("Farmacias de turno", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
            pharmacies.forEach { ph ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surface)
                        .border(1.dp, ChickYellow, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (isDark) NightYellowSoft else ChickYellowSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.LocalPharmacy, null, tint = if (isDark) ChickYellow else NavyDeep, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ph.name, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                        Text(ph.address, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        Text(ph.schedule, style = MaterialTheme.typography.labelSmall, color = cs.onSurface, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { DeviceActions.dialPhone(context, ph.phone) }) {
                        Icon(Icons.Rounded.Call, stringResource(R.string.cd_call), tint = cs.primary)
                    }
                }
            }
        }

        "CLINICA", "VETERINARIA", "INTERNET" -> {
            val items = CumanaOfflineDirectory.ESSENTIALS.filter { it.category == subTab }
            val (title, icon) = when (subTab) {
                "CLINICA" -> "Clínicas y centros de salud (Offline)" to Icons.Rounded.LocalHospital
                "VETERINARIA" -> "Veterinarias (Offline)" to Icons.Rounded.Pets
                else -> "Puntos de Internet / WiFi (Offline)" to Icons.Rounded.Wifi
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
            items.forEach { place ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surface)
                        .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isDark) cs.surfaceVariant else NavySoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, null, tint = cs.primary, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(place.name, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                            Text(place.address, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            Text("${place.sector} · ${place.schedule}", style = MaterialTheme.typography.labelSmall, color = cs.onSurface)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { DeviceActions.dialPhone(context, place.phone) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Call, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Llamar")
                        }
                        Button(
                            onClick = { DeviceActions.openExternalMap(context, place.lat, place.lng, place.name) },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Directions, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("GPS")
                        }
                    }
                }
            }
        }

        "TECNICOS" -> {
            val myAvail = expansion.myTechAvailability
            var availNow by remember(myAvail) { mutableStateOf(myAvail?.availableNow ?: false) }
            var tradeCat by remember(myAvail) { mutableStateOf(myAvail?.tradeCategory ?: "ELECTRICISTA") }
            var zone by remember(myAvail) { mutableStateOf(myAvail?.zone ?: "Centro") }
            var wa by remember(myAvail, profile.phone) { mutableStateOf(myAvail?.whatsapp?.ifBlank { profile.phone } ?: profile.phone) }
            var note by remember(myAvail) { mutableStateOf(myAvail?.note.orEmpty()) }
            var filterTrade by remember { mutableStateOf("TODOS") }

            val tradeOptions = listOf(
                "ELECTRICISTA" to "Electricista",
                "MECANICO" to "Mecánico",
                "PLOMERO" to "Plomero",
                "GRUA" to "Grúa",
                "REFRIGERACION" to "A/C",
                "TECNICO" to "Otro"
            )

            // Self availability toggle card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cs.surface)
                    .border(1.5.dp, if (availNow) OpenGreen else cs.outline, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Estoy disponible ahora", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                        Text(
                            if (availNow) "Visible en vivo para vecinos" else "Activa si ofreces oficio",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = availNow,
                        onCheckedChange = { checked ->
                            availNow = checked
                            if (!checked) {
                                expansion.onSetTechAvailability(false, tradeCat, zone, wa, note)
                            }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = OpenGreen)
                    )
                }
                if (availNow) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tradeOptions.forEach { (code, label) ->
                            CategoryHeaderChip(label, tradeCat == code, { tradeCat = code }, accentSelected = NavyDeep)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = wa, onValueChange = { wa = it }, label = { Text("WhatsApp") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = zone, onValueChange = { zone = it }, label = { Text("Sector") }, singleLine = true, modifier = Modifier.weight(0.9f))
                    }
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Especialidad / tarifa ref.") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = { expansion.onSetTechAvailability(true, tradeCat, zone, wa, note) },
                        colors = ButtonDefaults.buttonColors(containerColor = OpenGreen, contentColor = PureWhite),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Publicar disponibilidad")
                    }
                }
            }

            // Filter live technicians
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CategoryHeaderChip("Todos", filterTrade == "TODOS", { filterTrade = "TODOS" })
                tradeOptions.forEach { (code, label) ->
                    CategoryHeaderChip(label, filterTrade == code, { filterTrade = code })
                }
            }

            val onlineTechs = expansion.technicianAvailability.filter {
                it.availableNow && (filterTrade == "TODOS" || it.tradeCategory == filterTrade)
            }
            Text("Disponibles ahora (${onlineTechs.size})", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
            if (onlineTechs.isEmpty()) {
                Text("Ningún técnico activo en esta categoría ahora mismo.", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            } else {
                onlineTechs.forEach { tech ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(cs.surface)
                            .border(1.dp, OpenGreen.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UserAvatar(name = tech.displayName, photoDataUrl = tech.photoDataUrl, size = 40.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(tech.displayName, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                StatusPill(
                                    "En vivo",
                                    if (isDark) NightGreenSoft else OpenGreenSoft,
                                    if (isDark) Color(0xFF8BE2C3) else OpenGreen
                                )
                            }
                            Text("${tech.tradeCategory} · ${tech.zone}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                            if (!tech.note.isNullOrBlank()) {
                                Text(tech.note, style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                            }
                        }
                        if (tech.whatsapp.isNotBlank()) {
                            Button(
                                onClick = {
                                    DeviceActions.openWhatsApp(context, tech.whatsapp, "Hola ${tech.displayName}, te encontré disponible en Primogénita.")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Chat, "WhatsApp", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransitSectionContent(
    routes: List<TransitRouteEntity>,
    expansion: ServicesExpansionState
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    TransitLiveReportsPanel(
        transitReports = expansion.transitReports,
        bcvUsdRate = expansion.bcvUsdRate,
        onPublishTransitReport = expansion.onPublishTransitReport
    )
    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = cs.outlineVariant)
    Text("Rutas urbanas", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
    routes.forEach { route ->
        val badgeColor = runCatching { Color(route.colorHex.toColorInt()) }.getOrDefault(NavyDeep)
        val badgeTextColor = if (route.colorHex.equals("#E8BE14", ignoreCase = true)) NavyDeep else PureWhite
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(cs.surface)
                .border(1.dp, cs.outline, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(badgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(route.code, style = MaterialTheme.typography.labelLarge, color = badgeTextColor)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(route.name, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                    Text("${route.schedule} · ${route.frequency}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
                StatusPill(
                    route.fareRef,
                    if (isDark) NightYellowSoft else ChickYellowSoft,
                    if (isDark) ChickYellow else NavyDeep
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                Icon(Icons.Rounded.DirectionsBus, null, tint = badgeColor, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                val stops = route.stops.split("|")
                stops.forEachIndexed { idx, stop ->
                    Text(stop, style = MaterialTheme.typography.labelSmall, color = cs.onSurface)
                    if (idx < stops.lastIndex) {
                        Text("  →  ", style = MaterialTheme.typography.labelSmall, color = CoralSunset, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ClassifiedsSectionContent(
    classifieds: List<ClassifiedEntity>,
    onPublishClassified: (String, String, String, String, String, String) -> Unit,
    expansion: ServicesExpansionState
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    var showForm by remember { mutableStateOf(false) }
    var filterCat by remember { mutableStateOf("TODOS") }
    var category by remember { mutableStateOf("VENTA") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf("Centro") }
    var whatsapp by remember { mutableStateOf("") }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Clasificados y Técnicos", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
        Button(
            onClick = { showForm = !showForm },
            colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
            modifier = Modifier.height(48.dp)
        ) {
            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(if (showForm) "Cancelar" else "Publicar")
        }
    }

    if (showForm) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(cs.surface)
                .border(1.dp, ChickYellow, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CategoryHeaderChip("Venta", category == "VENTA", { category = "VENTA" })
                CategoryHeaderChip("Técnico", category == "TECNICO", { category = "TECNICO" })
            }
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título del anuncio") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descripción breve") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Precio ref.") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("WhatsApp") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            }
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CUMANA_SECTORS.drop(1).forEach { s ->
                    CategoryHeaderChip(s, sector == s, { sector = s }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                }
            }
            Button(
                onClick = {
                    onPublishClassified(category, title, description, price, sector, whatsapp)
                    title = ""
                    description = ""
                    price = ""
                    whatsapp = ""
                    showForm = false
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Guardar anuncio")
            }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CategoryHeaderChip("Todos", filterCat == "TODOS", { filterCat = "TODOS" })
        CategoryHeaderChip("Ventas", filterCat == "VENTA", { filterCat = "VENTA" })
        CategoryHeaderChip("Técnicos", filterCat == "TECNICO", { filterCat = "TECNICO" })
    }

    val filtered = classifieds.filter { filterCat == "TODOS" || it.category == filterCat }
    filtered.forEach { ad ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(cs.surface)
                .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(
                    text = if (ad.category == "TECNICO") "Servicio técnico" else "En venta",
                    backgroundColor = if (ad.category == "TECNICO") {
                        if (isDark) cs.surfaceVariant else NavySoft
                    } else {
                        if (isDark) NightYellowSoft else ChickYellowSoft
                    },
                    contentColor = if (ad.category != "TECNICO" && isDark) ChickYellow else cs.onSurface,
                    icon = if (ad.category == "TECNICO") Icons.Rounded.Build else Icons.Rounded.Sell
                )
                Spacer(Modifier.weight(1f))
                Text(ad.priceRef, style = MaterialTheme.typography.titleSmall, color = CoralSunset)
            }
            Spacer(Modifier.height(6.dp))
            Text(ad.title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            Spacer(Modifier.height(4.dp))
            Text(ad.description, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "${ad.ownerName} · ${ad.sector}",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { expansion.onOfferClassified(ad) },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Ofertar", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        DeviceActions.openWhatsApp(context, ad.whatsapp, "Hola ${ad.ownerName}, vi tu anuncio '${ad.title}' en Primogénita Cumaná.")
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Chat, "WhatsApp", tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun CalculatorSectionContent(
    profile: UserProfileEntity,
    onUpdateRates: (Double, Double) -> Unit,
    onCopyResult: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var amountText by remember { mutableStateOf("10") }
    var usdToBs by remember { mutableStateOf(true) }
    var useEuro by remember { mutableStateOf(false) }
    var usdRateText by remember(profile.exchangeRate) { mutableStateOf(String.format(Locale.US, "%.2f", profile.exchangeRate)) }
    var eurRateText by remember(profile.euroRate) { mutableStateOf(String.format(Locale.US, "%.2f", profile.euroRate)) }

    val activeRate = if (useEuro) profile.euroRate else profile.exchangeRate
    val amount = amountText.replace(",", ".").toDoubleOrNull() ?: 0.0
    val converted = if (usdToBs) amount * activeRate else if (activeRate > 0) amount / activeRate else 0.0
    val resultFormatted = if (usdToBs) {
        String.format(Locale.US, "Bs. %.2f", converted)
    } else {
        String.format(Locale.US, "%s %.2f", if (useEuro) "EUR" else "USD", converted)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NavyDeep)
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = resultFormatted,
            style = MaterialTheme.typography.displaySmall,
            color = PureWhite,
            modifier = Modifier.testTag("calculator_result_text")
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Tasa: ${String.format(Locale.US, "%.2f", activeRate)} Bs / ${if (useEuro) "EUR" else "USD"}",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFD5E1EF)
        )
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { onCopyResult(resultFormatted) },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ChickYellow),
            modifier = Modifier.height(48.dp)
        ) {
            Icon(Icons.Rounded.ContentCopy, null, tint = ChickYellow, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Copiar monto", color = ChickYellow)
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CategoryHeaderChip("USD", !useEuro, { useEuro = false }, accentSelected = ChickYellow, contentSelected = NavyDeep)
        CategoryHeaderChip("EUR", useEuro, { useEuro = true }, accentSelected = ChickYellow, contentSelected = NavyDeep)
        CategoryHeaderChip(
            label = if (usdToBs) "Divisa → Bs." else "Bs. → Divisa",
            selected = true,
            onClick = { usdToBs = !usdToBs },
            accentSelected = CoralSunset,
            contentSelected = PureWhite
        )
    }

    OutlinedTextField(
        value = amountText,
        onValueChange = { amountText = it },
        label = { Text(if (usdToBs) "Monto en ${if (useEuro) "EUR" else "USD"}" else "Monto en Bolívares (Bs.)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        leadingIcon = { Icon(Icons.Rounded.Calculate, null, tint = cs.primary) },
        trailingIcon = {
            IconButton(onClick = { usdToBs = !usdToBs }) {
                Icon(Icons.Rounded.SwapVert, "Invertir conversión", tint = CoralSunset)
            }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("calculator_amount_input")
    )

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        listOf("1", "5", "10", "20", "50", "100").forEach { preset ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(cs.surface)
                    .border(1.dp, cs.outline, RoundedCornerShape(10.dp))
                    .clickable { amountText = preset }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(preset, style = MaterialTheme.typography.labelLarge, color = cs.onSurface)
            }
        }
    }

    HorizontalDivider(color = cs.outlineVariant)
    Text("Editar tasas", style = MaterialTheme.typography.titleSmall, color = cs.onBackground)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = usdRateText,
            onValueChange = { usdRateText = it },
            label = { Text("Bs / USD") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = eurRateText,
            onValueChange = { eurRateText = it },
            label = { Text("Bs / EUR") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
    }
    Button(
        onClick = {
            val u = usdRateText.replace(",", ".").toDoubleOrNull() ?: profile.exchangeRate
            val e = eurRateText.replace(",", ".").toDoubleOrNull() ?: profile.euroRate
            onUpdateRates(u, e)
        },
        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) {
        Text("Guardar tasas")
    }

    var showMixed by remember { mutableStateOf(false) }
    OutlinedButton(
        onClick = { showMixed = true },
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("services_mixed_calc_button")
    ) {
        Icon(Icons.Rounded.Calculate, contentDescription = null, tint = CoralSunset, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Calculadora de vuelto mixto (Bs + USD)", color = cs.onBackground)
    }
    if (showMixed) {
        MixedChangeCalculatorSheet(
            bcvUsdRate = profile.exchangeRate,
            onDismiss = { showMixed = false }
        )
    }
}
