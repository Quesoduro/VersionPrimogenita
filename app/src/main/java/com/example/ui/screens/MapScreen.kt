package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.cloud.CloudServiceHistory
import com.example.data.cloud.CloudStationReport
import com.example.data.cloud.CloudTrafficAlert
import com.example.data.local.BusinessEntity
import com.example.data.local.CumanaTourData
import com.example.data.local.SectorScheduleEntity
import com.example.data.remote.OsmPlaceResult
import com.example.ui.components.CategoryHeaderChip
import com.example.ui.components.FloatingTourMiniBar
import com.example.ui.components.OpenStatusBadge
import com.example.ui.components.PaymentChipRow
import com.example.ui.components.PlacePhotoImage
import com.example.ui.components.RatingBadge
import com.example.ui.components.ServiceHistoryChart
import com.example.ui.components.StatusPill
import com.example.ui.components.drawableForKey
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
import com.example.ui.theme.WhatsAppGreen
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.LinearProgressIndicator
import com.example.util.AudioGuideLanguage
import com.example.util.CUMANA_SECTORS
import com.example.util.CumanaGeo
import com.example.util.DeviceActions
import com.example.util.MapOfflineCacheHelper
import com.example.util.SUCRE_OFFLINE_QUADRANTS
import com.example.util.rememberDeviceHealthStatus
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.infowindow.InfoWindow
import java.io.File

private val MAP_CATEGORIES = listOf(
    "TODOS" to "Todos",
    "FARMACIA" to "De turno",
    "COMIDA" to "Comida",
    "REPUESTOS" to "Repuestos",
    "SERVICIOS" to "Servicios",
    "TURISMO" to "Turismo",
    "PLAYA" to "Playas",
    "BANCO" to "Bancos",
    "TIENDA" to "Tiendas"
)

private val NIGHT_TILE_FILTER: ColorMatrixColorFilter by lazy {
    // Inverted slightly desaturated night palette for OSM tiles
    val matrix = ColorMatrix(
        floatArrayOf(
            -0.82f, 0f, 0f, 0f, 225f,
            0f, -0.80f, 0f, 0f, 232f,
            0f, 0f, -0.72f, 0f, 240f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    ColorMatrixColorFilter(matrix)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    businesses: List<BusinessEntity>,
    osmSearchResults: List<OsmPlaceResult>,
    isSearchingOsm: Boolean,
    userLat: Double,
    userLng: Double,
    usingGps: Boolean,
    distanceFn: (Double, Double) -> Double,
    canEditFn: (BusinessEntity) -> Boolean,
    onRequestLocation: () -> Unit,
    onLocationDenied: () -> Unit,
    onSearchOsm: (String) -> Unit,
    onClearOsmSearch: () -> Unit,
    onOpenBusiness: (BusinessEntity) -> Unit,
    onAddBusiness: () -> Unit,
    onEditBusiness: (BusinessEntity) -> Unit,
    onRegisterOsmPlace: (OsmPlaceResult) -> Unit,
    stationReports: List<CloudStationReport> = emptyList(),
    sectorSchedules: List<SectorScheduleEntity> = emptyList(),
    serviceHistory: List<CloudServiceHistory> = emptyList(),
    tourStopIndex: Int = 0,
    audioLanguage: AudioGuideLanguage = AudioGuideLanguage.ES,
    isTourSpeaking: Boolean = false,
    onSelectTourStop: (Int) -> Unit = {},
    onToggleTourPlay: () -> Unit = {},
    onOpenFullTourGuide: () -> Unit = {},
    onOpenStationsBoard: () -> Unit = {},
    onOpenUtilitiesBoard: () -> Unit = {},
    trafficAlerts: List<CloudTrafficAlert> = emptyList(),
    currentUserId: String? = null,
    isModerator: Boolean = false,
    onPublishTrafficAlert: (String, String, String, String, Double, Double) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteTrafficAlert: (String) -> Unit = {},
    confirmCountFn: (String, String) -> Int = { _, _ -> 0 },
    hasConfirmedFn: (String, String) -> Boolean = { _, _ -> false },
    onToggleConfirm: (String, String) -> Unit = { _, _ -> },
    onEnableUltraLight: () -> Unit = {},
    mapFocusCoords: Triple<Double, Double, String>? = null,
    onConsumeMapFocus: () -> Unit = {}
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val deviceHealth = rememberDeviceHealthStatus()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("TODOS") }
    var openNowOnly by remember { mutableStateOf(false) }
    var radiusKmFilter by remember { mutableStateOf(0.0) } // 0.0 = Todos, 0.5, 1.0, 5.0
    var showExpiredTraffic by remember { mutableStateOf(false) }
    var listMode by remember { mutableStateOf(false) }
    var mapLayer by remember { mutableStateOf("COMERCIOS") } // COMERCIOS, SERVICIOS, VIAL, TRANSPORTE, ESTACIONES, TOUR
    var utilityFilter by remember { mutableStateOf("TODOS") } // TODOS, AGUA, LUZ, GAS
    var selectedPin by remember { mutableStateOf<BusinessEntity?>(null) }
    var selectedOsmPin by remember { mutableStateOf<OsmPlaceResult?>(null) }
    var selectedSector by remember { mutableStateOf<SectorScheduleEntity?>(null) }
    var selectedTrafficAlert by remember { mutableStateOf<CloudTrafficAlert?>(null) }
    var selectedTransitStop by remember { mutableStateOf<CumanaTourData.TransitStopAnchor?>(null) }
    var showTrafficSheet by remember { mutableStateOf(false) }
    var showOfflineSheet by remember { mutableStateOf(false) }
    var dismissLowBatteryBanner by remember { mutableStateOf(false) }
    var pendingGpsCenter by remember { mutableStateOf(false) }
    val pinBitmapCache = remember { mutableMapOf<String, BitmapDrawable>() }
    val lastOverlaySignature = remember { mutableStateOf("") }

    fun cachedPinDrawable(fillColor: Int, strokeColor: Int, sizeDp: Int): BitmapDrawable {
        val key = "$fillColor|$strokeColor|$sizeDp"
        return pinBitmapCache.getOrPut(key) {
            createPinDrawable(context, fillColor, strokeColor, sizeDp)
        }
    }

    val sucreBounds = remember {
        BoundingBox(
            CumanaGeo.SUCRE_MAX_LAT,
            CumanaGeo.SUCRE_MAX_LNG,
            CumanaGeo.SUCRE_MIN_LAT,
            CumanaGeo.SUCRE_MIN_LNG
        )
    }

    val mapView = remember {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidTileCache = File(context.cacheDir, "osmdroid").apply { mkdirs() }
        }
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            isTilesScaledToDpi = true
            isHorizontalMapRepetitionEnabled = false
            isVerticalMapRepetitionEnabled = false
            minZoomLevel = 9.0
            maxZoomLevel = 19.0
            setScrollableAreaLimitDouble(sucreBounds)
            setBuiltInZoomControls(false)
            controller.setZoom(14.2)
            controller.setCenter(GeoPoint(CumanaGeo.DEFAULT_LAT, CumanaGeo.DEFAULT_LNG))
            setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_POINTER_DOWN ->
                        v.parent?.requestDisallowInterceptTouchEvent(true)
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                        v.parent?.requestDisallowInterceptTouchEvent(false)
                }
                false
            }
            var isClamping = false
            addMapListener(object : MapListener {
                override fun onScroll(event: ScrollEvent?): Boolean {
                    if (!isClamping) {
                        val center = this@apply.mapCenter
                        val (safeLat, safeLng) = CumanaGeo.clampToSucre(center.latitude, center.longitude)
                        if (kotlin.math.abs(center.latitude - safeLat) > 0.0004 ||
                            kotlin.math.abs(center.longitude - safeLng) > 0.0004
                        ) {
                            isClamping = true
                            this@apply.controller.setCenter(GeoPoint(safeLat, safeLng))
                            isClamping = false
                        }
                    }
                    return false
                }

                override fun onZoom(event: ZoomEvent?): Boolean {
                    if (!isClamping && this@apply.zoomLevelDouble < 9.0) {
                        isClamping = true
                        this@apply.controller.setZoom(9.0)
                        isClamping = false
                    }
                    return false
                }
            })
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        mapView.onResume()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            InfoWindow.closeAllInfoWindowsOn(mapView)
            mapView.onPause()
            mapView.onDetach()
        }
    }

    LaunchedEffect(mapFocusCoords) {
        val target = mapFocusCoords ?: return@LaunchedEffect
        val (rawLat, rawLng, bizId) = target
        val (safeLat, safeLng) = CumanaGeo.clampToSucre(rawLat, rawLng)
        mapLayer = if (bizId.isBlank()) "TOUR" else "COMERCIOS"
        selectedCategory = "TODOS"
        openNowOnly = false
        listMode = false
        selectedOsmPin = null
        selectedSector = null
        selectedTrafficAlert = null
        selectedPin = if (bizId.isNotBlank()) businesses.firstOrNull { it.id == bizId } else null
        mapView.controller.animateTo(GeoPoint(safeLat, safeLng), 16.0, 500L)
        onConsumeMapFocus()
    }

    LaunchedEffect(osmSearchResults) {
        val first = osmSearchResults.firstOrNull() ?: return@LaunchedEffect
        val (safeLat, safeLng) = CumanaGeo.clampToSucre(first.lat, first.lng)
        listMode = false
        selectedPin = null
        selectedSector = null
        selectedTrafficAlert = null
        selectedOsmPin = first
        mapView.controller.animateTo(GeoPoint(safeLat, safeLng), 15.0, 500L)
    }

    LaunchedEffect(pendingGpsCenter, usingGps, userLat, userLng) {
        if (pendingGpsCenter && usingGps && CumanaGeo.isInsideSucre(userLat, userLng)) {
            val (safeLat, safeLng) = CumanaGeo.clampToSucre(userLat, userLng)
            mapView.controller.animateTo(GeoPoint(safeLat, safeLng), 15.2, 500L)
            pendingGpsCenter = false
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            pendingGpsCenter = true
            onRequestLocation()
        } else {
            pendingGpsCenter = false
            onLocationDenied()
        }
    }

    val filteredBusinesses = remember(businesses, selectedCategory, openNowOnly, radiusKmFilter, searchQuery, userLat, userLng) {
        val q = searchQuery.trim().lowercase()
        businesses.filter { b ->
            val matchCat = selectedCategory == "TODOS" || b.category == selectedCategory ||
                (selectedCategory == "FARMACIA" && b.onDuty)
            val matchOpen = !openNowOnly || b.openNow || b.onDuty
            val matchRadius = radiusKmFilter <= 0.0 || distanceFn(b.lat, b.lng) <= radiusKmFilter
            val matchQuery = q.isEmpty() ||
                b.name.lowercase().contains(q) ||
                b.sector.lowercase().contains(q) ||
                b.catalogPreview.lowercase().contains(q) ||
                b.address.lowercase().contains(q)
            matchCat && matchOpen && matchRadius && matchQuery
        }.sortedBy { distanceFn(it.lat, it.lng) }
    }

    // #13 Auto-archive stale traffic alerts older than 12h unless confirmed
    val visibleTrafficAlerts = remember(trafficAlerts, showExpiredTraffic) {
        val now = System.currentTimeMillis()
        val maxAgeMs = 12L * 60L * 60L * 1000L
        trafficAlerts.filter { alert ->
            if (showExpiredTraffic) true
            else {
                val created = alert.createdAt?.toDate()?.time ?: now
                val confirmedCount = confirmCountFn("TRAFFIC_ALERT", alert.id)
                (now - created) <= maxAgeMs || confirmedCount > 0
            }
        }
    }

    val triggerOsmSearch = {
        val q = searchQuery.trim()
        if (q.length >= 2) {
            keyboardController?.hide()
            onSearchOsm(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = cs.surface, shadowElevation = 1.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            if (it.isBlank()) {
                                onClearOsmSearch()
                                selectedOsmPin = null
                            }
                        },
                        placeholder = { Text("Buscar en Estado Sucre...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, null, tint = cs.primary) },
                        trailingIcon = {
                            if (isSearchingOsm) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = cs.primary)
                            } else if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    searchQuery = ""
                                    onClearOsmSearch()
                                    selectedOsmPin = null
                                }) {
                                    Icon(Icons.Rounded.Clear, stringResource(R.string.cd_clear_search), tint = cs.onSurfaceVariant)
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { triggerOsmSearch() }),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = cs.surfaceVariant,
                            unfocusedContainerColor = cs.surfaceVariant,
                            focusedBorderColor = cs.primary,
                            unfocusedBorderColor = cs.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("map_search_input")
                    )
                    Button(
                        onClick = { triggerOsmSearch() },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = ChickYellow),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(52.dp).testTag("map_search_osm_button")
                    ) {
                        Text("OSM")
                    }
                }

                // Layer selector chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        "COMERCIOS" to "Comercios",
                        "SERVICIOS" to "Agua/Luz/Gas",
                        "VIAL" to "Vial/Clima",
                        "TRANSPORTE" to "Transporte",
                        "ESTACIONES" to "Gas/Farmacia",
                        "TOUR" to "Tour histórico"
                    ).forEach { (key, label) ->
                        CategoryHeaderChip(
                            label = label,
                            selected = mapLayer == key,
                            onClick = {
                                mapLayer = key
                                if (key != "SERVICIOS") selectedSector = null
                                if (key != "COMERCIOS") selectedPin = null
                                if (key != "VIAL") selectedTrafficAlert = null
                            },
                            accentSelected = when (key) {
                                "TOUR" -> ChickYellow
                                "SERVICIOS" -> CoralSunset
                                "VIAL" -> Color(0xFF1A73E8)
                                else -> NavyDeep
                            },
                            contentSelected = if (key == "TOUR") NavyDeep else PureWhite,
                            testTag = "map_layer_$key"
                        )
                    }
                }

                if (mapLayer == "SERVICIOS") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            "TODOS" to "Todo",
                            "AGUA" to "Agua",
                            "LUZ" to "Luz",
                            "GAS" to "Gas"
                        ).forEach { (code, label) ->
                            CategoryHeaderChip(
                                label = label,
                                selected = utilityFilter == code,
                                onClick = { utilityFilter = code },
                                accentSelected = CoralSunset,
                                contentSelected = PureWhite,
                                testTag = "map_utility_$code"
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryHeaderChip(
                            label = "Abierto ahora",
                            selected = openNowOnly,
                            onClick = { openNowOnly = !openNowOnly },
                            accentSelected = ChickYellow,
                            contentSelected = NavyDeep,
                            testTag = "map_filter_open_now"
                        )
                        // #9 Cerca de mí radius filter
                        listOf(
                            0.0 to "Todo Sucre",
                            0.5 to "500 m",
                            1.0 to "1 km",
                            5.0 to "5 km"
                        ).forEach { (km, label) ->
                            CategoryHeaderChip(
                                label = label,
                                selected = radiusKmFilter == km,
                                onClick = { radiusKmFilter = km },
                                accentSelected = OpenGreen,
                                contentSelected = PureWhite,
                                testTag = "map_radius_${km}"
                            )
                        }
                        if (mapLayer == "VIAL") {
                            CategoryHeaderChip(
                                label = if (showExpiredTraffic) "Ocultar >12h" else "Ver >12h",
                                selected = showExpiredTraffic,
                                onClick = { showExpiredTraffic = !showExpiredTraffic },
                                accentSelected = CoralSunset,
                                contentSelected = PureWhite
                            )
                        }
                        MAP_CATEGORIES.forEach { (code, label) ->
                            CategoryHeaderChip(
                                label = label,
                                selected = selectedCategory == code,
                                onClick = { selectedCategory = code },
                                accentSelected = NavyDeep,
                                contentSelected = PureWhite,
                                testTag = "map_cat_$code"
                            )
                        }
                    }
                }
            }
        }

        // #10 Low battery / weak network automatic lite banner
        if (deviceHealth.shouldSuggestEmergencyLite && !dismissLowBatteryBanner) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDark) NightCoralSoft else CoralSoft)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Warning, contentDescription = null, tint = CoralDeep, modifier = Modifier.size(18.dp))
                Text(
                    text = if (!deviceHealth.isNetworkAvailable) {
                        "Sin datos móviles · Mapa usa caché offline"
                    } else {
                        "Batería ${deviceHealth.batteryPercent}% o señal baja · Activa modo ultra ligero"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurface,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = {
                        onEnableUltraLight()
                        dismissLowBatteryBanner = true
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Modo ligero")
                }
            }
        }

        // Main Map (isolated square card) or Sector List Area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (!listMode) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick zone jump chips so users never get lost over water
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            Triple("Cumaná Centro", 10.46369 to -64.17330, 14.5),
                            Triple("San Luis", 10.42750 to -64.20900, 14.5),
                            Triple("El Peñón", 10.46600 to -64.12900, 14.5),
                            Triple("Brasil", 10.44420 to -64.16720, 14.5),
                            Triple("Mochima", 10.35470 to -64.35320, 13.5),
                            Triple("Araya", 10.57610 to -64.25820, 13.5),
                            Triple("Carúpano", 10.66560 to -63.24980, 13.8)
                        ).forEach { (zoneName, coords, zoom) ->
                            CategoryHeaderChip(
                                label = zoneName,
                                selected = false,
                                onClick = {
                                    mapView.controller.animateTo(GeoPoint(coords.first, coords.second), zoom, 450L)
                                },
                                accentSelected = NavyDeep
                            )
                        }
                    }

                    // Bounded interactive square map container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.5.dp, cs.outline, RoundedCornerShape(22.dp))
                    ) {
                val overlaySignature = remember(
                    usingGps,
                    userLat,
                    userLng,
                    mapLayer,
                    utilityFilter,
                    filteredBusinesses,
                    selectedPin?.id,
                    sectorSchedules,
                    selectedSector?.sectorId,
                    visibleTrafficAlerts,
                    selectedTrafficAlert?.id,
                    selectedTransitStop?.id,
                    stationReports,
                    tourStopIndex,
                    audioLanguage,
                    osmSearchResults,
                    selectedOsmPin?.osmId
                ) {
                    buildString {
                        append(usingGps).append('|').append(userLat).append('|').append(userLng)
                        append('|').append(mapLayer).append('|').append(utilityFilter)
                        append('|').append(selectedPin?.id.orEmpty())
                        append('|').append(selectedSector?.sectorId.orEmpty())
                        append('|').append(selectedTrafficAlert?.id.orEmpty())
                        append('|').append(selectedTransitStop?.id.orEmpty())
                        append('|').append(tourStopIndex).append('|').append(audioLanguage.code)
                        append('|').append(selectedOsmPin?.osmId.orEmpty())
                        append('|').append(filteredBusinesses.joinToString(",") { "${it.id}:${it.openNow}:${it.onDuty}" })
                        append('|').append(sectorSchedules.joinToString(",") { "${it.sectorId}:${it.waterStatus}:${it.powerStatus}:${it.gasNote}" })
                        append('|').append(visibleTrafficAlerts.joinToString(",") { it.id })
                        append('|').append(stationReports.joinToString(",") { "${it.id}:${it.status}" })
                        append('|').append(osmSearchResults.joinToString(",") { it.osmId })
                    }
                }

                AndroidView(
                    factory = { mapView },
                    update = { view ->
                        view.setUseDataConnection(deviceHealth.isNetworkAvailable)
                        view.overlayManager.tilesOverlay.setColorFilter(
                            if (isDark) NIGHT_TILE_FILTER else null
                        )
                        if (!view.overlays.isEmpty() && lastOverlaySignature.value == overlaySignature) {
                            view.invalidate()
                            return@AndroidView
                        }
                        lastOverlaySignature.value = overlaySignature
                        InfoWindow.closeAllInfoWindowsOn(view)
                        view.overlays.clear()

                        // Dismiss active preview card or OSM popup on empty map tap
                        view.overlays.add(
                            MapEventsOverlay(object : MapEventsReceiver {
                                override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                                    InfoWindow.closeAllInfoWindowsOn(view)
                                    selectedPin = null
                                    selectedOsmPin = null
                                    selectedSector = null
                                    selectedTrafficAlert = null
                                    selectedTransitStop = null
                                    return false
                                }

                                override fun longPressHelper(p: GeoPoint?): Boolean = false
                            })
                        )

                        // Subtle Estado Sucre boundary rectangle
                        val borderPoly = Polygon(view).apply {
                            points = listOf(
                                GeoPoint(CumanaGeo.SUCRE_MAX_LAT, CumanaGeo.SUCRE_MIN_LNG),
                                GeoPoint(CumanaGeo.SUCRE_MAX_LAT, CumanaGeo.SUCRE_MAX_LNG),
                                GeoPoint(CumanaGeo.SUCRE_MIN_LAT, CumanaGeo.SUCRE_MAX_LNG),
                                GeoPoint(CumanaGeo.SUCRE_MIN_LAT, CumanaGeo.SUCRE_MIN_LNG)
                            )
                            fillPaint.color = 0x00000000
                            outlinePaint.color = 0x550B2545
                            outlinePaint.strokeWidth = 3f
                        }
                        view.overlays.add(borderPoly)

                        if (usingGps && CumanaGeo.isInsideSucre(userLat, userLng)) {
                            val userMarker = Marker(view).apply {
                                position = GeoPoint(userLat, userLng)
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                                title = "Tu ubicación"
                                icon = cachedPinDrawable(0xFF1A73E8.toInt(), 0xFFFFFFFF.toInt(), sizeDp = 20)
                            }
                            view.overlays.add(userMarker)
                        }

                        when (mapLayer) {
                            "COMERCIOS" -> {
                                filteredBusinesses.forEach { biz ->
                                    val isSelected = selectedPin?.id == biz.id
                                    val fillColor = when {
                                        biz.onDuty || biz.featured -> 0xFFFFD633.toInt()
                                        biz.category in listOf("COMIDA", "PLAYA", "TURISMO") -> 0xFFFF6B57.toInt()
                                        else -> 0xFF0B2545.toInt()
                                    }
                                    val strokeColor = if (isSelected) 0xFFFF6B57.toInt() else 0xFFFFFFFF.toInt()
                                    val (safeLat, safeLng) = CumanaGeo.clampToSucre(biz.lat, biz.lng)
                                    val marker = Marker(view).apply {
                                        position = GeoPoint(safeLat, safeLng)
                                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                        title = biz.name
                                        snippet = "${biz.sector} · ${biz.hoursSummary}"
                                        icon = cachedPinDrawable(fillColor, strokeColor, sizeDp = if (isSelected) 34 else 26)
                                        setOnMarkerClickListener { _, _ ->
                                            selectedOsmPin = null
                                            selectedSector = null
                                            selectedTrafficAlert = null
                                            selectedPin = biz
                                            view.controller.animateTo(position)
                                            true
                                        }
                                    }
                                    view.overlays.add(marker)
                                }
                            }

                            "SERVICIOS" -> {
                                sectorSchedules.forEach { sec ->
                                    val coords = CumanaGeo.sectorCenter(sec.sectorName) ?: return@forEach
                                    val (safeLat, safeLng) = CumanaGeo.clampToSucre(coords.first, coords.second)
                                    val centerPt = GeoPoint(safeLat, safeLng)
                                    val effectiveStatus = effectiveServiceStatus(sec, utilityFilter)
                                    val (fillHex, strokeHex) = when (effectiveStatus) {
                                        "CORTE" -> 0x66E04D3B.toInt() to 0xFFE04D3B.toInt()
                                        "PARCIAL" -> 0x66FFD633.toInt() to 0xFFE0B400.toInt()
                                        "ACTIVO" -> 0x55138A63.toInt() to 0xFF138A63.toInt()
                                        else -> 0x447B8FA6.toInt() to 0xFF7B8FA6.toInt()
                                    }
                                    val isSelected = selectedSector?.sectorId == sec.sectorId
                                    val circle = Polygon(view).apply {
                                        points = Polygon.pointsAsCircle(centerPt, 620.0)
                                        fillPaint.color = fillHex
                                        outlinePaint.color = if (isSelected) 0xFF0B2545.toInt() else strokeHex
                                        outlinePaint.strokeWidth = if (isSelected) 6f else 3.5f
                                        title = sec.sectorName
                                        setOnClickListener { _, _, _ ->
                                            selectedPin = null
                                            selectedOsmPin = null
                                            selectedTrafficAlert = null
                                            selectedSector = sec
                                            view.controller.animateTo(centerPt)
                                            true
                                        }
                                    }
                                    view.overlays.add(circle)

                                    val pin = Marker(view).apply {
                                        position = centerPt
                                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                                        title = sec.sectorName
                                        snippet = "Agua: ${sec.waterStatus} · Luz: ${sec.powerStatus}"
                                        icon = cachedPinDrawable(strokeHex, 0xFFFFFFFF.toInt(), sizeDp = if (isSelected) 32 else 22)
                                        setOnMarkerClickListener { _, _ ->
                                            selectedPin = null
                                            selectedOsmPin = null
                                            selectedTrafficAlert = null
                                            selectedSector = sec
                                            view.controller.animateTo(centerPt)
                                            true
                                        }
                                    }
                                    view.overlays.add(pin)
                                }
                            }

                            "VIAL" -> {
                                visibleTrafficAlerts.forEach { alert ->
                                    val (safeLat, safeLng) = CumanaGeo.clampToSucre(alert.lat, alert.lng)
                                    val centerPt = GeoPoint(safeLat, safeLng)
                                    val (fillHex, strokeHex) = when (alert.alertType) {
                                        "LLUVIA", "MAREA_ALTA" -> if (alert.severity == "ALTA") {
                                            0x661A73E8.toInt() to 0xFF1A73E8.toInt()
                                        } else {
                                            0x440097A7.toInt() to 0xFF0097A7.toInt()
                                        }
                                        "CHOQUE", "CIERRE_VIA" -> 0x66E04D3B.toInt() to 0xFFE04D3B.toInt()
                                        else -> 0x66F59E0B.toInt() to 0xFFD97706.toInt()
                                    }
                                    val radiusMeters = when (alert.severity) {
                                        "ALTA" -> 520.0
                                        "MODERADA" -> 360.0
                                        else -> 240.0
                                    }
                                    val isSelected = selectedTrafficAlert?.id == alert.id
                                    val circle = Polygon(view).apply {
                                        points = Polygon.pointsAsCircle(centerPt, radiusMeters)
                                        fillPaint.color = fillHex
                                        outlinePaint.color = if (isSelected) 0xFF0B2545.toInt() else strokeHex
                                        outlinePaint.strokeWidth = if (isSelected) 6f else 3f
                                        title = trafficAlertLabel(alert.alertType)
                                        setOnClickListener { _, _, _ ->
                                            selectedPin = null
                                            selectedOsmPin = null
                                            selectedSector = null
                                            selectedTransitStop = null
                                            selectedTrafficAlert = alert
                                            view.controller.animateTo(centerPt)
                                            true
                                        }
                                    }
                                    view.overlays.add(circle)

                                    val pin = Marker(view).apply {
                                        position = centerPt
                                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                                        title = "${trafficAlertLabel(alert.alertType)} · ${alert.sector}"
                                        snippet = alert.description
                                        icon = cachedPinDrawable(
                                            strokeHex,
                                            if (isSelected) 0xFFFFD633.toInt() else 0xFFFFFFFF.toInt(),
                                            sizeDp = if (isSelected) 34 else 26
                                        )
                                        setOnMarkerClickListener { _, _ ->
                                            selectedPin = null
                                            selectedOsmPin = null
                                            selectedSector = null
                                            selectedTransitStop = null
                                            selectedTrafficAlert = alert
                                            view.controller.animateTo(centerPt)
                                            true
                                        }
                                    }
                                    view.overlays.add(pin)
                                }
                            }

                            "TRANSPORTE" -> {
                                CumanaTourData.TRANSIT_LINES.forEach { line ->
                                    val color = when (line.routeType) {
                                        "PENERO", "FERRY" -> 0xFFFF6B57.toInt()
                                        "MOTOTAXI" -> 0xFFE8BE14.toInt()
                                        else -> 0xFF0B2545.toInt()
                                    }
                                    val poly = Polyline().apply {
                                        setPoints(line.waypoints.map {
                                            val (la, lo) = CumanaGeo.clampToSucre(it.first, it.second)
                                            GeoPoint(la, lo)
                                        })
                                        outlinePaint.color = color
                                        outlinePaint.strokeWidth = 9f
                                        title = "${line.name} · Bs. ${line.baseFareBs.toInt()}"
                                    }
                                    view.overlays.add(poly)
                                }
                                // #2 Official buseta and night mototaxi stops in Cumaná, Carúpano & Araya
                                CumanaTourData.OFFICIAL_TRANSIT_STOPS.forEach { stop ->
                                    val stopColor = when (stop.stopType) {
                                        "MOTOTAXI_SEGURA" -> 0xFFE8BE14.toInt()
                                        "TERMINAL_MARITIMO" -> 0xFFFF6B57.toInt()
                                        else -> 0xFF0B2545.toInt()
                                    }
                                    val isSel = selectedTransitStop?.id == stop.id
                                    val (la, lo) = CumanaGeo.clampToSucre(stop.lat, stop.lng)
                                    view.overlays.add(Marker(view).apply {
                                        position = GeoPoint(la, lo)
                                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                                        title = "${stop.city} · ${stop.name}"
                                        snippet = "${stop.schedule} · ${stop.note}"
                                        icon = cachedPinDrawable(
                                            stopColor,
                                            if (isSel) 0xFFFF6B57.toInt() else 0xFFFFFFFF.toInt(),
                                            sizeDp = if (isSel) 36 else 28
                                        )
                                        setOnMarkerClickListener { _, _ ->
                                            selectedPin = null
                                            selectedOsmPin = null
                                            selectedSector = null
                                            selectedTrafficAlert = null
                                            selectedTransitStop = stop
                                            view.controller.animateTo(position, 15.5, 450L)
                                            true
                                        }
                                    })
                                }
                            }

                            "ESTACIONES" -> {
                                val byId = stationReports.associateBy { it.id }
                                CumanaTourData.ANCHOR_STATIONS.forEach { st ->
                                    val live = byId[st.id]
                                    val color = when (live?.status) {
                                        "SIN_COLA", "ABIERTA" -> 0xFF138A63.toInt()
                                        "COLA_CORTA" -> 0xFFFFD633.toInt()
                                        "COLA_LARGA", "SIN_COMBUSTIBLE", "CERRADA" -> 0xFFE04D3B.toInt()
                                        else -> 0xFF0B2545.toInt()
                                    }
                                    val (la, lo) = CumanaGeo.clampToSucre(st.lat, st.lng)
                                    view.overlays.add(Marker(view).apply {
                                        position = GeoPoint(la, lo)
                                        title = st.name
                                        snippet = "${live?.status ?: "SIN REPORTE"} · ${live?.note.orEmpty()}"
                                        icon = cachedPinDrawable(color, 0xFFFFFFFF.toInt(), sizeDp = 30)
                                        setOnMarkerClickListener { _, _ ->
                                            onOpenStationsBoard()
                                            true
                                        }
                                    })
                                }
                            }

                            "TOUR" -> {
                                val tourPoly = Polyline().apply {
                                    setPoints(CumanaTourData.HISTORIC_STOPS.map {
                                        val (la, lo) = CumanaGeo.clampToSucre(it.lat, it.lng)
                                        GeoPoint(la, lo)
                                    })
                                    outlinePaint.color = 0xFFFF6B57.toInt()
                                    outlinePaint.strokeWidth = 8f
                                }
                                view.overlays.add(tourPoly)
                                CumanaTourData.HISTORIC_STOPS.forEachIndexed { idx, stop ->
                                    val isCurrent = idx == tourStopIndex
                                    val (la, lo) = CumanaGeo.clampToSucre(stop.lat, stop.lng)
                                    view.overlays.add(Marker(view).apply {
                                        position = GeoPoint(la, lo)
                                        title = "${stop.order}. ${stop.titleFor(audioLanguage)}"
                                        snippet = "${stop.sector} · ${stop.durationLabel}"
                                        icon = cachedPinDrawable(
                                            if (isCurrent) 0xFFFFD633.toInt() else 0xFF0B2545.toInt(),
                                            if (isCurrent) 0xFFFF6B57.toInt() else 0xFFFFFFFF.toInt(),
                                            sizeDp = if (isCurrent) 36 else 26
                                        )
                                        setOnMarkerClickListener { _, _ ->
                                            onSelectTourStop(idx)
                                            view.controller.animateTo(position, 16.0, 450L)
                                            true
                                        }
                                    })
                                }
                            }
                        }

                        osmSearchResults.forEach { osm ->
                            val isSelected = selectedOsmPin?.osmId == osm.osmId
                            val (la, lo) = CumanaGeo.clampToSucre(osm.lat, osm.lng)
                            val marker = Marker(view).apply {
                                position = GeoPoint(la, lo)
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                title = osm.name
                                snippet = osm.displayAddress
                                icon = cachedPinDrawable(
                                    0xFF138A63.toInt(),
                                    if (isSelected) 0xFFFFD633.toInt() else 0xFFFFFFFF.toInt(),
                                    sizeDp = if (isSelected) 34 else 25
                                )
                                setOnMarkerClickListener { _, _ ->
                                    selectedPin = null
                                    selectedSector = null
                                    selectedTrafficAlert = null
                                    selectedOsmPin = osm
                                    view.controller.animateTo(position)
                                    true
                                }
                            }
                            view.overlays.add(marker)
                        }

                        view.invalidate()
                    },
                    modifier = Modifier.fillMaxSize().testTag("cumana_osm_map")
                )

                // Top-left live count / heatmap legend badge
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(cs.surface.copy(alpha = 0.94f))
                        .border(1.dp, cs.outline, RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (mapLayer == "SERVICIOS") {
                        HeatDot(OpenGreen, "Activo")
                        HeatDot(ChickYellow, "Parcial")
                        HeatDot(CoralSunset, "Corte")
                    } else if (mapLayer == "VIAL") {
                        HeatDot(Color(0xFF1A73E8), "Clima/Marea")
                        HeatDot(Color(0xFFD97706), "Tráfico")
                        HeatDot(Color(0xFFE04D3B), "Choque/Cierre")
                    } else {
                        Text(
                            text = if (osmSearchResults.isNotEmpty()) {
                                "Sucre · ${filteredBusinesses.size} locales · ${osmSearchResults.size} OSM"
                            } else {
                                "Estado Sucre · ${filteredBusinesses.size} lugares"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Right-side compact map controls (GPS & Zoom only so square stays clean)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    MapControlButton(
                        icon = Icons.Rounded.MyLocation,
                        contentDescription = "Centrar en mi ubicación",
                        onClick = {
                            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                            if (fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED) {
                                pendingGpsCenter = true
                                onRequestLocation()
                                if (usingGps && CumanaGeo.isInsideSucre(userLat, userLng)) {
                                    val (safeLat, safeLng) = CumanaGeo.clampToSucre(userLat, userLng)
                                    mapView.controller.animateTo(GeoPoint(safeLat, safeLng), 15.2, 500L)
                                    pendingGpsCenter = false
                                }
                            } else {
                                locationLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        containerColor = if (usingGps) ChickYellow else cs.surface,
                        tint = if (usingGps) NavyDeep else cs.onSurface,
                        testTag = "map_gps_button"
                    )
                    MapControlButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Acercar mapa",
                        onClick = { mapView.controller.zoomIn() },
                        containerColor = cs.surface,
                        tint = cs.onSurface
                    )
                    MapControlButton(
                        icon = Icons.Rounded.Remove,
                        contentDescription = "Alejar mapa",
                        onClick = { mapView.controller.zoomOut() },
                        containerColor = cs.surface,
                        tint = cs.onSurface
                    )
                }

                if (mapLayer == "TOUR") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        FloatingTourMiniBar(
                            stopIndex = tourStopIndex,
                            isSpeaking = isTourSpeaking,
                            audioLanguage = audioLanguage,
                            onPrev = { onSelectTourStop((tourStopIndex - 1).coerceAtLeast(0)) },
                            onTogglePlay = onToggleTourPlay,
                            onNext = { onSelectTourStop((tourStopIndex + 1).coerceAtMost(CumanaTourData.HISTORIC_STOPS.lastIndex)) },
                            onOpenFullGuide = onOpenFullTourGuide
                        )
                    }
                }
                    } // end square map Box

                    // Compact action bar below square map
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { listMode = true },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("map_toggle_list_button")
                        ) {
                            Icon(Icons.Rounded.FormatListBulleted, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Lista (${filteredBusinesses.size})", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showOfflineSheet = true },
                            modifier = Modifier.height(48.dp).testTag("map_offline_cache_button")
                        ) {
                            Icon(Icons.Rounded.CloudDownload, contentDescription = "Mapa offline", modifier = Modifier.size(18.dp))
                        }
                        if (mapLayer == "VIAL") {
                            Button(
                                onClick = { showTrafficSheet = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A73E8), contentColor = PureWhite),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("map_report_traffic_fab")
                            ) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reportar", maxLines = 1)
                            }
                        } else {
                            Button(
                                onClick = onAddBusiness,
                                colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("map_add_business_fab")
                            ) {
                                Icon(Icons.Rounded.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Agregar", maxLines = 1)
                            }
                        }
                    }

                    Text(
                        text = "Toca un pin para ver detalles.",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                } // end scrollable Column
            } else {
                // Sector List Mode
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Lugares (${filteredBusinesses.size})", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onAddBusiness,
                                colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Agregar")
                            }
                            OutlinedButton(
                                onClick = { listMode = false },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Map, null, tint = cs.primary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Mapa", color = cs.primary)
                            }
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredBusinesses, key = { it.id }) { biz ->
                            val dist = distanceFn(biz.lat, biz.lng)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(cs.surface)
                                    .border(1.dp, cs.outline, RoundedCornerShape(18.dp))
                                    .clickable { onOpenBusiness(biz) }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OpenStatusBadge(biz.openNow, biz.onDuty)
                                        RatingBadge(biz.rating, biz.reviewCount)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(biz.name, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                                    Text(
                                        "${biz.sector} · ${DeviceActions.formatDistance(dist)} · ${biz.hoursSummary}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    PaymentChipRow(biz.paymentMethods, maxItems = 3)
                                }
                                IconButton(
                                    onClick = { DeviceActions.openExternalMap(context, biz.lat, biz.lng, biz.name) }
                                ) {
                                    Icon(Icons.Rounded.Directions, stringResource(R.string.cd_directions), tint = cs.primary)
                                }
                            }
                        }
                    }
                }
            }

            // Sector Heatmap Detail Card + 7-day chart
            val secCard = selectedSector
            androidx.compose.animation.AnimatedVisibility(
                visible = secCard != null && mapLayer == "SERVICIOS" && !listMode,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
            ) {
                if (secCard != null) {
                    Surface(
                        color = cs.surface,
                        shadowElevation = 10.dp,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CoralSunset, RoundedCornerShape(22.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(secCard.sectorName, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                                    Text(
                                        "Reporte: ${secCard.reporterName} · ${secCard.updatedLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { selectedSector = null }) {
                                    Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = cs.onSurfaceVariant)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WaterDrop, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(16.dp))
                                SectorStatusPill(secCard.waterStatus)
                                Text(secCard.waterNote, style = MaterialTheme.typography.bodySmall, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Bolt, null, tint = CoralSunset, modifier = Modifier.size(16.dp))
                                SectorStatusPill(secCard.powerStatus)
                                Text(secCard.powerNote, style = MaterialTheme.typography.bodySmall, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (secCard.gasNote.isNotBlank()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.LocalFireDepartment, null, tint = CoralSunset, modifier = Modifier.size(16.dp))
                                    Text("Gas: ${secCard.gasNote}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            ServiceHistoryChart(
                                sectorId = secCard.sectorId,
                                sectorName = secCard.sectorName,
                                history = serviceHistory
                            )
                            Button(
                                onClick = onOpenUtilitiesBoard,
                                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Actualizar reporte del sector")
                            }
                        }
                    }
                }
            }

            // Floating Business Preview Card
            val preview = selectedPin
            androidx.compose.animation.AnimatedVisibility(
                visible = preview != null && !listMode,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
            ) {
                if (preview != null) {
                    val dist = distanceFn(preview.lat, preview.lng)
                    Surface(
                        color = cs.surface,
                        shadowElevation = 10.dp,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ChickYellow, RoundedCornerShape(22.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                if (preview.photoUrl.isNotBlank() || drawableForKey(preview.imageKey) != null) {
                                    PlacePhotoImage(
                                        photoUrl = preview.photoUrl,
                                        fallbackKey = preview.imageKey,
                                        contentDescription = preview.name,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Spacer(Modifier.width(10.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OpenStatusBadge(preview.openNow, preview.onDuty)
                                        RatingBadge(preview.rating, preview.reviewCount)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(preview.name, style = MaterialTheme.typography.titleMedium, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${preview.sector} · ${DeviceActions.formatDistance(dist)} · ${preview.hoursSummary}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (canEditFn(preview)) {
                                    IconButton(onClick = { onEditBusiness(preview) }) {
                                        Icon(Icons.Rounded.Edit, "Editar negocio", tint = cs.primary)
                                    }
                                }
                                IconButton(onClick = { selectedPin = null }) {
                                    Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = cs.onSurfaceVariant)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onOpenBusiness(preview) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                                    modifier = Modifier.weight(1.2f).height(48.dp)
                                ) {
                                    Text("Ver perfil", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Button(
                                    onClick = {
                                        DeviceActions.openWhatsApp(context, preview.whatsapp, "Hola ${preview.name}, los encontré en Primogénita Cumaná.")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                                    modifier = Modifier.weight(0.6f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Chat, stringResource(R.string.cd_whatsapp), modifier = Modifier.size(18.dp))
                                }
                                OutlinedButton(
                                    onClick = { DeviceActions.openExternalMap(context, preview.lat, preview.lng, preview.name) },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Directions, stringResource(R.string.cd_directions), tint = cs.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Floating OpenStreetMap Place Search Result Card
            val osmPreview = selectedOsmPin
            androidx.compose.animation.AnimatedVisibility(
                visible = osmPreview != null && !listMode,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
            ) {
                if (osmPreview != null) {
                    Surface(
                        color = cs.surface,
                        shadowElevation = 10.dp,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, OpenGreen, RoundedCornerShape(22.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Column(modifier = Modifier.weight(1f)) {
                                    StatusPill(
                                        "OpenStreetMap",
                                        if (isDark) NightGreenSoft else OpenGreenSoft,
                                        if (isDark) Color(0xFF8BE2C3) else OpenGreen
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(osmPreview.name, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                                    Text(osmPreview.displayAddress, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                }
                                IconButton(onClick = { selectedOsmPin = null }) {
                                    Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = cs.onSurfaceVariant)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onRegisterOsmPlace(osmPreview) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                                    modifier = Modifier.weight(1.2f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.AddLocationAlt, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Registrar aquí")
                                }
                                OutlinedButton(
                                    onClick = { DeviceActions.openExternalMap(context, osmPreview.lat, osmPreview.lng, osmPreview.name) },
                                    modifier = Modifier.weight(0.8f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Directions, null, tint = cs.primary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Ruta", color = cs.primary)
                                }
                            }
                        }
                    }
                }
            }

            // Live Rain / High Tide / Traffic Alert Detail Card
            val alertCard = selectedTrafficAlert
            androidx.compose.animation.AnimatedVisibility(
                visible = alertCard != null && mapLayer == "VIAL" && !listMode,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
            ) {
                if (alertCard != null) {
                    val accent = when (alertCard.alertType) {
                        "LLUVIA", "MAREA_ALTA" -> Color(0xFF1A73E8)
                        "CHOQUE", "CIERRE_VIA" -> Color(0xFFE04D3B)
                        else -> Color(0xFFD97706)
                    }
                    val icon = when (alertCard.alertType) {
                        "LLUVIA" -> Icons.Rounded.Cloud
                        "MAREA_ALTA" -> Icons.Rounded.Waves
                        "TRAFICO" -> Icons.Rounded.DirectionsCar
                        "CIERRE_VIA" -> Icons.Rounded.Block
                        else -> Icons.Rounded.Warning
                    }
                    val canDelete = (currentUserId != null && alertCard.authorUid == currentUserId) || isModerator
                    Surface(
                        color = cs.surface,
                        shadowElevation = 10.dp,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, accent, RoundedCornerShape(22.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            trafficAlertLabel(alertCard.alertType),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = cs.onSurface
                                        )
                                        StatusPill(
                                            text = alertCard.severity,
                                            backgroundColor = accent.copy(alpha = 0.16f),
                                            contentColor = accent
                                        )
                                    }
                                    Text(
                                        "${alertCard.sector} · Por ${alertCard.authorName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                                if (canDelete) {
                                    IconButton(onClick = {
                                        onDeleteTrafficAlert(alertCard.id)
                                        selectedTrafficAlert = null
                                    }) {
                                        Icon(Icons.Rounded.Delete, "Eliminar alerta", tint = CoralDeep)
                                    }
                                }
                                IconButton(onClick = { selectedTrafficAlert = null }) {
                                    Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = cs.onSurfaceVariant)
                                }
                            }
                            Text(alertCard.description, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
                            // #12 Crowd confirmation button
                            val confirmedByMe = hasConfirmedFn("TRAFFIC_ALERT", alertCard.id)
                            val confirmTotal = confirmCountFn("TRAFFIC_ALERT", alertCard.id)
                            OutlinedButton(
                                onClick = { onToggleConfirm("TRAFFIC_ALERT", alertCard.id) },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.ThumbUp, contentDescription = null, tint = if (confirmedByMe) OpenGreen else cs.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (confirmedByMe) "Confirmado ($confirmTotal)" else "Yo también lo confirmo ($confirmTotal)",
                                    color = if (confirmedByMe) OpenGreen else cs.primary
                                )
                            }
                        }
                    }
                }
            }

            // #2 Official Buseta / Safe Night Mototaxi Stop Card
            val transitStop = selectedTransitStop
            androidx.compose.animation.AnimatedVisibility(
                visible = transitStop != null && mapLayer == "TRANSPORTE" && !listMode,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
            ) {
                if (transitStop != null) {
                    val badgeColor = when (transitStop.stopType) {
                        "MOTOTAXI_SEGURA" -> ChickYellow
                        "TERMINAL_MARITIMO" -> CoralSunset
                        else -> NavyDeep
                    }
                    Surface(
                        color = cs.surface,
                        shadowElevation = 10.dp,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, badgeColor, RoundedCornerShape(22.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (transitStop.stopType == "MOTOTAXI_SEGURA") Icons.Rounded.TwoWheeler else Icons.Rounded.DirectionsBus,
                                    contentDescription = null,
                                    tint = if (transitStop.stopType == "MOTOTAXI_SEGURA") Color(0xFFB38F00) else badgeColor,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(transitStop.name, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                                    Text("${transitStop.city} · ${transitStop.schedule}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                }
                                IconButton(onClick = { selectedTransitStop = null }) {
                                    Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = cs.onSurfaceVariant)
                                }
                            }
                            Text(transitStop.note, style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                            Button(
                                onClick = { DeviceActions.openExternalMap(context, transitStop.lat, transitStop.lng, transitStop.name) },
                                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Cómo llegar a la parada")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTrafficSheet) {
        TrafficAlertComposerSheet(
            usingGps = usingGps,
            userLat = userLat,
            userLng = userLng,
            onSubmit = { type, severity, sector, desc, lat, lng ->
                onPublishTrafficAlert(type, severity, sector, desc, lat, lng)
                showTrafficSheet = false
            },
            onDismiss = { showTrafficSheet = false }
        )
    }

    // #6 Offline Sucre Map Quadrant Downloader Sheet
    if (showOfflineSheet) {
        var downloadingId by remember { mutableStateOf<String?>(null) }
        var progressPair by remember { mutableStateOf(0 to 0) }
        var cacheStatusMsg by remember { mutableStateOf<String?>(null) }
        ModalBottomSheet(
            onDismissRequest = { showOfflineSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = cs.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Mapa offline de Sucre", style = MaterialTheme.typography.headlineSmall, color = cs.onSurface)
                    IconButton(onClick = { showOfflineSheet = false }) {
                        Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = cs.onSurfaceVariant)
                    }
                }
                Text(
                    "Descarga zonas para ver el mapa sin señal.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
                cacheStatusMsg?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.labelMedium, color = OpenGreen, fontWeight = FontWeight.Bold)
                }
                SUCRE_OFFLINE_QUADRANTS.forEach { q ->
                    val isThisDownloading = downloadingId == q.id
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(cs.surfaceVariant)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(q.title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                        Text(q.subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        if (isThisDownloading && progressPair.second > 0) {
                            LinearProgressIndicator(
                                progress = { (progressPair.first.toFloat() / progressPair.second.toFloat()).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("${progressPair.first} / ${progressPair.second} cuadrículas", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                        }
                        Button(
                            onClick = {
                                downloadingId = q.id
                                progressPair = 0 to 1
                                scope.launch {
                                    MapOfflineCacheHelper.downloadQuadrant(q, mapView) { done, total ->
                                        progressPair = done to total
                                    }.onSuccess { total ->
                                        cacheStatusMsg = "${q.title}: descargado en caché (~$total mosaicos)"
                                    }.onFailure {
                                        cacheStatusMsg = "Descarga iniciada en segundo plano"
                                    }
                                    downloadingId = null
                                }
                            },
                            enabled = downloadingId == null,
                            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isThisDownloading) "Descargando..." else "Guardar cuadrante offline")
                        }
                    }
                }
            }
        }
    }
}

private fun trafficAlertLabel(type: String): String = when (type) {
    "LLUVIA" -> "Lluvia / Inundación"
    "MAREA_ALTA" -> "Marea alta"
    "TRAFICO" -> "Tráfico pesado"
    "CHOQUE" -> "Choque"
    "CIERRE_VIA" -> "Cierre de vía"
    else -> type
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrafficAlertComposerSheet(
    usingGps: Boolean,
    userLat: Double,
    userLng: Double,
    onSubmit: (String, String, String, String, Double, Double) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var alertType by remember { mutableStateOf("LLUVIA") }
    var severity by remember { mutableStateOf("MODERADA") }
    var sector by remember { mutableStateOf(CUMANA_SECTORS.firstOrNull() ?: "Centro") }
    var description by remember { mutableStateOf("") }
    var useCurrentGps by remember { mutableStateOf(usingGps) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Reportar clima o tráfico", style = MaterialTheme.typography.titleLarge, color = cs.onSurface)
            Text("Tipo de alerta", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "LLUVIA" to "Lluvia",
                    "MAREA_ALTA" to "Marea alta",
                    "TRAFICO" to "Tráfico",
                    "CHOQUE" to "Choque",
                    "CIERRE_VIA" to "Cierre vía"
                ).forEach { (code, label) ->
                    CategoryHeaderChip(
                        label = label,
                        selected = alertType == code,
                        onClick = { alertType = code },
                        accentSelected = Color(0xFF1A73E8),
                        contentSelected = PureWhite
                    )
                }
            }
            Text("Gravedad", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("LEVE", "MODERADA", "ALTA").forEach { sev ->
                    CategoryHeaderChip(
                        label = sev,
                        selected = severity == sev,
                        onClick = { severity = sev },
                        accentSelected = if (sev == "ALTA") Color(0xFFE04D3B) else if (sev == "MODERADA") Color(0xFFD97706) else OpenGreen,
                        contentSelected = PureWhite
                    )
                }
            }
            Text("Sector", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CUMANA_SECTORS.forEach { sec ->
                    CategoryHeaderChip(
                        label = sec,
                        selected = sector == sec,
                        onClick = {
                            sector = sec
                            useCurrentGps = false
                        },
                        accentSelected = NavyDeep,
                        contentSelected = PureWhite
                    )
                }
            }
            if (usingGps) {
                CategoryHeaderChip(
                    label = if (useCurrentGps) "Usando mi GPS actual" else "Usar mi GPS actual",
                    selected = useCurrentGps,
                    onClick = { useCurrentGps = !useCurrentGps },
                    accentSelected = OpenGreen,
                    contentSelected = PureWhite
                )
            }
            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 280) description = it },
                label = { Text("Descripción breve") },
                placeholder = { Text("Ej. Calle inundada cerca del puente...") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("traffic_alert_desc_input")
            )
            Button(
                onClick = {
                    val center = CumanaGeo.sectorCenter(sector) ?: (CumanaGeo.DEFAULT_LAT to CumanaGeo.DEFAULT_LNG)
                    val lat = if (useCurrentGps && usingGps) userLat else center.first
                    val lng = if (useCurrentGps && usingGps) userLng else center.second
                    onSubmit(alertType, severity, sector, description.trim(), lat, lng)
                },
                enabled = description.trim().length >= 3,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A73E8), contentColor = PureWhite),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("traffic_alert_submit_button")
            ) {
                Text("Publicar en el mapa")
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

private fun effectiveServiceStatus(sec: SectorScheduleEntity, filter: String): String {
    fun gasStatus(): String {
        val note = sec.gasNote
        return when {
            note.isBlank() -> "SIN_REPORTE"
            note.contains("sin", ignoreCase = true) || note.contains("corte", ignoreCase = true) -> "CORTE"
            note.contains("cola", ignoreCase = true) || note.contains("parcial", ignoreCase = true) -> "PARCIAL"
            else -> "ACTIVO"
        }
    }

    return when (filter) {
        "AGUA" -> sec.waterStatus
        "LUZ" -> sec.powerStatus
        "GAS" -> gasStatus()
        else -> {
            val all = listOf(sec.waterStatus, sec.powerStatus, gasStatus())
            when {
                "CORTE" in all -> "CORTE"
                "PARCIAL" in all -> "PARCIAL"
                "ACTIVO" in all -> "ACTIVO"
                else -> "SIN_REPORTE"
            }
        }
    }
}

@Composable
private fun SectorStatusPill(status: String) {
    val isDark = LocalIsDarkTheme.current
    val (bg, fg, label) = when (status) {
        "ACTIVO" -> Triple(
            if (isDark) NightGreenSoft else OpenGreenSoft,
            if (isDark) Color(0xFF8BE2C3) else OpenGreen,
            "Activo"
        )
        "PARCIAL" -> Triple(
            if (isDark) NightYellowSoft else ChickYellowSoft,
            if (isDark) ChickYellow else NavyDeep,
            "Parcial"
        )
        "CORTE" -> Triple(
            if (isDark) NightCoralSoft else CoralSoft,
            if (isDark) Color(0xFFFFB2A6) else CoralDeep,
            "Corte"
        )
        else -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, "Sin rep.")
    }
    StatusPill(label, bg, fg)
}

@Composable
private fun HeatDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun MapControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    containerColor: Color,
    tint: Color,
    testTag: String = ""
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        shadowElevation = 4.dp,
        modifier = Modifier
            .size(48.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(22.dp))
        }
    }
}

private fun createPinDrawable(
    context: Context,
    fillColor: Int,
    strokeColor: Int,
    sizeDp: Int
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val sizePx = (sizeDp * density).toInt().coerceAtLeast(32)
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = sizePx / 2f
    val cy = sizePx / 2f
    val radius = sizePx / 2f - density * 2f

    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = strokeColor
        style = Paint.Style.FILL
    }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillColor
        style = Paint.Style.FILL
    }
    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (fillColor == 0xFFFFD633.toInt()) 0xFF0B2545.toInt() else 0xFFFFFFFF.toInt()
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, radius, strokePaint)
    canvas.drawCircle(cx, cy, radius - density * 2.5f, fillPaint)
    canvas.drawCircle(cx, cy, radius * 0.30f, dotPaint)
    return BitmapDrawable(context.resources, bitmap)
}
