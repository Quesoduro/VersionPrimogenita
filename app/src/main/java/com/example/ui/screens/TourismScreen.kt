package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Museum
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.cloud.CloudBeachReport
import com.example.data.cloud.CloudBoatReport
import com.example.data.cloud.CloudTourBooking
import com.example.data.local.BeachGuideEntity
import com.example.data.local.BusinessEntity
import com.example.data.local.CumanaTourData
import com.example.data.local.WeatherCacheEntity
import com.example.ui.components.CategoryHeaderChip
import com.example.ui.components.CircuitsPassportAndSlangSection
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HorizonArDialog
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.MarineGuideAndReservationsSection
import com.example.ui.components.MochimaGuideSectionContent
import com.example.ui.components.PlacePhotoImage
import com.example.ui.components.RatingBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.SucreEfemeridesSection
import com.example.ui.components.TourAndAudioSection
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.NightGreenSoft
import com.example.ui.theme.NightYellowSoft
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.OpenGreenSoft
import com.example.ui.theme.PureWhite
import com.example.util.AudioGuideLanguage
import com.example.util.DeviceActions
import java.util.Locale

private enum class TourismSubTab(val label: String, val tag: String) {
    PLACES("Lugares", "tourism_tab_places"),
    CIRCUITS("Circuitos", "tourism_tab_circuits"),
    AUDIO("Audioguías", "tourism_tab_audio"),
    BEACHES("Playas", "tourism_tab_beaches"),
    TIPS("Tips y Datos", "tourism_tab_tips")
}

@Composable
fun TourismScreen(
    businesses: List<BusinessEntity>,
    beaches: List<BeachGuideEntity>,
    boatReports: List<CloudBoatReport>,
    beachReports: List<CloudBeachReport>,
    weather: WeatherCacheEntity,
    activeStopIndex: Int,
    audioLanguage: AudioGuideLanguage,
    isAudioSpeaking: Boolean,
    audioError: String?,
    visitedSpots: Set<String>,
    currentUserId: String?,
    isModerator: Boolean,
    tourBookings: List<CloudTourBooking> = emptyList(),
    userLat: Double = 10.45397,
    userLng: Double = -64.18256,
    distanceFn: (Double, Double) -> Double,
    onOpenBusiness: (BusinessEntity) -> Unit,
    onFocusOnMap: (Double, Double, String) -> Unit,
    onSelectTourStop: (Int) -> Unit,
    onSelectAudioLanguage: (AudioGuideLanguage) -> Unit,
    onOpenLanguagePicker: () -> Unit = {},
    onOpenAiGuide: () -> Unit = {},
    onCreateTourBooking: (String, String, String, Int, String, String) -> Unit = { _, _, _, _, _, _ -> },
    onPlayTourStop: (Int) -> Unit,
    onStopTourAudio: () -> Unit,
    onToggleSpotVisited: (String) -> Unit,
    onPublishBoatReport: (String, String, String, String, String, String) -> Unit,
    onDeleteBoatReport: (String) -> Unit,
    onPublishBeachReport: (String, String, Int, String, Double, Double, String) -> Unit,
    onDeleteBeachReport: (String) -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current

    var subTab by remember { mutableStateOf(TourismSubTab.PLACES) }
    var searchQuery by remember { mutableStateOf("") }
    var placeFilter by remember { mutableStateOf("TODOS") } // TODOS, HISTORIA, PLAYAS, NATURALEZA
    var factScope by remember { mutableStateOf("TODOS") } // TODOS, CUMANA, VENEZUELA
    var tipCategory by remember { mutableStateOf("TODAS") }
    var showHorizonAr by remember { mutableStateOf(false) }

    val totalPlaces = remember(businesses) {
        businesses.filter { it.category == "TURISMO" || it.category == "PLAYA" }
    }

    val filteredPlaces = remember(totalPlaces, searchQuery, placeFilter) {
        val q = searchQuery.trim().lowercase()
        totalPlaces.filter { b ->
            val matchType = when (placeFilter) {
                "HISTORIA" -> b.category == "TURISMO" && (
                    b.name.contains("Castillo", true) ||
                        b.name.contains("Basílica", true) ||
                        b.name.contains("Catedral", true) ||
                        b.name.contains("Iglesia", true) ||
                        b.name.contains("Museo", true) ||
                        b.name.contains("Casa", true) ||
                        b.name.contains("Plaza", true) ||
                        b.name.contains("Teatro", true) ||
                        b.name.contains("Ateneo", true) ||
                        b.name.contains("Monumento", true) ||
                        b.name.contains("Puente", true)
                    )
                "PLAYAS" -> b.category == "PLAYA" || b.name.contains("Mochima", true) || b.name.contains("Bulevar", true)
                "NATURALEZA" -> b.name.contains("Parque", true) ||
                    b.name.contains("Laguna", true) ||
                    b.name.contains("Aguas", true) ||
                    b.name.contains("Mirador", true) ||
                    b.name.contains("Dique", true)
                else -> true
            }
            val matchQuery = q.isBlank() ||
                b.name.lowercase().contains(q) ||
                b.sector.lowercase().contains(q) ||
                b.description.lowercase().contains(q) ||
                b.address.lowercase().contains(q)
            matchType && matchQuery
        }.sortedWith(
            compareByDescending<BusinessEntity> { it.featured }
                .thenBy { distanceFn(it.lat, it.lng) }
        )
    }

    val filteredFacts = remember(factScope) {
        CumanaTourData.VENEZUELA_CUMANA_FUN_FACTS.filter {
            factScope == "TODOS" || it.scope == factScope
        }
    }

    val filteredTips = remember(tipCategory) {
        CumanaTourData.VENEZUELA_TRAVEL_TIPS.filter {
            tipCategory == "TODAS" || it.category == tipCategory
        }
    }

    val totalCheckCount = CumanaTourData.HISTORIC_STOPS.size + CumanaTourData.MOCHIMA_CHECKLIST.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Definitive Tourism Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                LocalDrawableImage(
                    drawableRes = R.drawable.img_cumana_hero,
                    contentDescription = "Castillo San Antonio de la Eminencia en Cumaná",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    NavyDeep.copy(alpha = 0.28f),
                                    NavyDeep.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = "La Primogénita · 1515",
                            backgroundColor = ChickYellow,
                            contentColor = NavyDeep,
                            icon = Icons.Rounded.Explore
                        )
                        StatusPill(
                            text = "${weather.tempC.toInt()}°C · ${weather.seaConditionLabel}",
                            backgroundColor = NavyDeep.copy(alpha = 0.82f),
                            contentColor = PureWhite,
                            icon = Icons.Rounded.WbSunny
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Guía Definitiva de Cumaná y Sucre",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${totalPlaces.size} lugares emblemáticos · ${CumanaTourData.HISTORIC_STOPS.size} audioguías en 20 idiomas · ${visitedSpots.size}/$totalCheckCount sellos",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChickYellow
                        )
                    }
                }
            }
        }

        // Quick smart tourism tools: AI Guide, Horizon AR Compass, Language Selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenAiGuide,
                    colors = ButtonDefaults.buttonColors(containerColor = ChickYellow, contentColor = NavyDeep),
                    modifier = Modifier.height(48.dp).testTag("tourism_ai_guide_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Guía IA")
                }
                OutlinedButton(
                    onClick = { showHorizonAr = true },
                    modifier = Modifier.height(48.dp).testTag("tourism_ar_compass_button")
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = CoralSunset, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Brújula AR", color = cs.onBackground)
                }
                OutlinedButton(
                    onClick = onOpenLanguagePicker,
                    modifier = Modifier.height(48.dp).testTag("tourism_language_picker_button")
                ) {
                    Icon(Icons.Rounded.Translate, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${audioLanguage.flagEmoji} 20 idiomas", color = cs.onBackground)
                }
            }
        }

        // Sub-navigation chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TourismSubTab.entries.forEach { tab ->
                    CategoryHeaderChip(
                        label = tab.label,
                        selected = subTab == tab,
                        onClick = { subTab = tab },
                        accentSelected = NavyDeep,
                        contentSelected = PureWhite,
                        testTag = tab.tag
                    )
                }
            }
        }

        when (subTab) {
            TourismSubTab.PLACES -> {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar castillo, museo, playa, parque...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, null, tint = cs.primary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Clear, "Limpiar búsqueda", tint = cs.onSurfaceVariant)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = cs.surface,
                            unfocusedContainerColor = cs.surface,
                            focusedBorderColor = cs.primary,
                            unfocusedBorderColor = cs.outline
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("tourism_places_search")
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryHeaderChip("Todos (${totalPlaces.size})", placeFilter == "TODOS", { placeFilter = "TODOS" })
                        CategoryHeaderChip("Historia y Museos", placeFilter == "HISTORIA", { placeFilter = "HISTORIA" }, accentSelected = CoralSunset)
                        CategoryHeaderChip("Playas y Costa", placeFilter == "PLAYAS", { placeFilter = "PLAYAS" }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                        CategoryHeaderChip("Parques y Aventura", placeFilter == "NATURALEZA", { placeFilter = "NATURALEZA" }, accentSelected = OpenGreen)
                    }
                }

                if (filteredPlaces.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Museum,
                            title = "Sin lugares para esa búsqueda",
                            subtitle = "Prueba otro filtro o limpia el buscador para ver los sitios turísticos de Cumaná."
                        )
                    }
                } else {
                    items(filteredPlaces, key = { it.id }) { place ->
                        val distKm = distanceFn(place.lat, place.lng)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(cs.surface)
                                .border(1.dp, cs.outline, RoundedCornerShape(20.dp))
                                .clickable { onOpenBusiness(place) }
                                .padding(bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                            ) {
                                PlacePhotoImage(
                                    photoUrl = place.photoUrl,
                                    fallbackKey = place.imageKey,
                                    contentDescription = place.name,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StatusPill(
                                        text = if (place.category == "PLAYA") "Playa" else "Turismo",
                                        backgroundColor = if (place.category == "PLAYA") ChickYellow else NavyDeep,
                                        contentColor = if (place.category == "PLAYA") NavyDeep else PureWhite,
                                        icon = if (place.category == "PLAYA") Icons.Rounded.BeachAccess else Icons.Rounded.Museum
                                    )
                                    StatusPill(
                                        text = DeviceActions.formatDistance(distKm),
                                        backgroundColor = PureWhite.copy(alpha = 0.92f),
                                        contentColor = NavyDeep
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(10.dp)
                                ) {
                                    RatingBadge(place.rating, place.reviewCount)
                                }
                            }

                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    place.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cs.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.LocationOn, null, tint = CoralSunset, modifier = Modifier.size(15.dp))
                                    Text(
                                        "${place.sector} · ${place.address}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = cs.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    place.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurface
                                )
                                if (place.hoursSummary.isNotBlank()) {
                                    Text(
                                        "Horario: ${place.hoursSummary}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OpenGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                val highlights = remember(place.catalogPreview) {
                                    place.catalogPreview.split("||").mapNotNull { entry ->
                                        val parts = entry.split("::")
                                        if (parts.size == 2) "${parts[0]}: ${parts[1]}" else null
                                    }
                                }
                                if (highlights.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        highlights.forEach { itemText ->
                                            StatusPill(
                                                text = itemText,
                                                backgroundColor = if (isDark) NightYellowSoft else ChickYellowSoft,
                                                contentColor = if (isDark) ChickYellow else NavyDeep
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(2.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onOpenBusiness(place) },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Info, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Ficha", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { onFocusOnMap(place.lat, place.lng, place.id) },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Map, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Mapa", maxLines = 1)
                                    }
                                    Button(
                                        onClick = { DeviceActions.openExternalMap(context, place.lat, place.lng, place.name) },
                                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Directions, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("GPS", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            TourismSubTab.CIRCUITS -> {
                item {
                    CircuitsPassportAndSlangSection(
                        visitedSpots = visitedSpots,
                        onFocusOnMap = onFocusOnMap
                    )
                }
                item {
                    SucreEfemeridesSection()
                }
            }

            TourismSubTab.AUDIO -> {
                item {
                    val activeStop = CumanaTourData.HISTORIC_STOPS.getOrNull(activeStopIndex)
                        ?: CumanaTourData.HISTORIC_STOPS.first()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDark) NightYellowSoft else ChickYellowSoft)
                            .border(1.dp, ChickYellow, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Headphones,
                            contentDescription = null,
                            tint = if (isDark) ChickYellow else NavyDeep
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${CumanaTourData.HISTORIC_STOPS.size} paradas narradas en 20 idiomas",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isDark) ChickYellow else NavyDeep
                            )
                            Text(
                                "Toca el botón de idioma para cambiar entre los 20 idiomas más hablados.",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { onFocusOnMap(activeStop.lat, activeStop.lng, "") },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Map, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Mapa")
                        }
                    }
                }
                item {
                    TourAndAudioSection(
                        activeStopIndex = activeStopIndex,
                        isSpeaking = isAudioSpeaking,
                        audioError = audioError,
                        visitedSpots = visitedSpots,
                        audioLanguage = audioLanguage,
                        onSelectLanguage = onSelectAudioLanguage,
                        onOpenLanguagePicker = onOpenLanguagePicker,
                        onSelectStop = onSelectTourStop,
                        onPlayStop = onPlayTourStop,
                        onStopAudio = onStopTourAudio,
                        onToggleVisited = onToggleSpotVisited
                    )
                }
            }

            TourismSubTab.BEACHES -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        MochimaGuideSectionContent(
                            beaches = beaches,
                            weather = weather,
                            boatReports = boatReports,
                            beachReports = beachReports,
                            currentUserId = currentUserId,
                            isModerator = isModerator,
                            onPublishBoatReport = onPublishBoatReport,
                            onDeleteBoatReport = onDeleteBoatReport,
                            onPublishBeachReport = onPublishBeachReport,
                            onDeleteBeachReport = onDeleteBeachReport
                        )
                        MarineGuideAndReservationsSection(
                            weather = weather,
                            bookings = tourBookings,
                            onCreateTourBooking = onCreateTourBooking
                        )
                    }
                }
            }

            TourismSubTab.TIPS -> {
                item {
                    Text(
                        "Datos curiosos de Cumaná y Venezuela",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onBackground
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryHeaderChip("Todos (${CumanaTourData.VENEZUELA_CUMANA_FUN_FACTS.size})", factScope == "TODOS", { factScope = "TODOS" })
                        CategoryHeaderChip("Cumaná", factScope == "CUMANA", { factScope = "CUMANA" }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                        CategoryHeaderChip("Venezuela", factScope == "VENEZUELA", { factScope = "VENEZUELA" }, accentSelected = CoralSunset)
                    }
                }
                items(filteredFacts, key = { it.id }) { fact ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(cs.surface)
                            .border(1.dp, cs.outline, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = if (fact.scope == "CUMANA") "Cumaná" else "Venezuela",
                                backgroundColor = if (fact.scope == "CUMANA") {
                                    if (isDark) NightYellowSoft else ChickYellowSoft
                                } else {
                                    if (isDark) NightGreenSoft else OpenGreenSoft
                                },
                                contentColor = if (fact.scope == "CUMANA") {
                                    if (isDark) ChickYellow else NavyDeep
                                } else {
                                    if (isDark) Color(0xFF8BE2C3) else OpenGreen
                                },
                                icon = Icons.Rounded.AutoAwesome
                            )
                            Text(
                                fact.tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = CoralSunset,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(fact.title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                        Text(fact.detail, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Tips prácticos para viajar y moverte",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onBackground
                    )
                }
                item {
                    val cats = remember {
                        listOf("TODAS" to "Todos") +
                            CumanaTourData.VENEZUELA_TRAVEL_TIPS.map { it.category }.distinct().map {
                                it to it.lowercase().replaceFirstChar { ch -> ch.uppercase() }
                            }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cats.forEach { (code, label) ->
                            CategoryHeaderChip(label, tipCategory == code, { tipCategory = code }, accentSelected = NavyDeep)
                        }
                    }
                }
                items(filteredTips, key = { it.id }) { itemTip ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(cs.surface)
                            .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isDark) NightYellowSoft else ChickYellowSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = if (isDark) ChickYellow else NavyDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                itemTip.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = CoralSunset,
                                fontWeight = FontWeight.Bold
                            )
                            Text(itemTip.title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                            Text(itemTip.tip, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showHorizonAr) {
        HorizonArDialog(
            userLat = userLat,
            userLng = userLng,
            onDismiss = { showHorizonAr = false }
        )
    }
}
