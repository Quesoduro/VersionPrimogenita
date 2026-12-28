package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.BusinessEntity
import com.example.data.remote.OsmPlaceResult
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SeaMist
import com.example.ui.theme.SlateMuted
import com.example.util.CUMANA_SECTORS
import com.example.util.CumanaGeo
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
import java.io.File

private val BUSINESS_CATEGORIES = listOf(
    "FARMACIA" to "Farmacia",
    "COMIDA" to "Comida",
    "REPUESTOS" to "Repuestos",
    "SERVICIOS" to "Servicios",
    "TIENDA" to "Tienda",
    "BANCO" to "Banco",
    "TURISMO" to "Turismo",
    "PLAYA" to "Playa"
)

private val PAYMENT_OPTIONS = listOf("Pago Móvil", "Punto", "USD", "Zelle", "Efectivo")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessEditorSheet(
    existing: BusinessEntity?,
    prefillOsm: OsmPlaceResult?,
    userLat: Double,
    userLng: Double,
    onSave: (
        existingId: String?,
        name: String,
        category: String,
        sector: String,
        address: String,
        lat: Double,
        lng: Double,
        hoursSummary: String,
        weeklyHours: String,
        openNow: Boolean,
        onDuty: Boolean,
        whatsapp: String,
        phone: String,
        paymentMethods: String,
        pagoMovilData: String,
        catalogPreview: String,
        description: String,
        photoUrl: String
    ) -> Unit,
    onDelete: (BusinessEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var confirmDelete by remember { mutableStateOf(false) }

    var name by remember(existing, prefillOsm) { mutableStateOf(existing?.name ?: prefillOsm?.name.orEmpty()) }
    var category by remember(existing, prefillOsm) { mutableStateOf(existing?.category ?: prefillOsm?.category ?: "TIENDA") }
    var sector by remember(existing) { mutableStateOf(existing?.sector ?: "Centro") }
    var address by remember(existing, prefillOsm) { mutableStateOf(existing?.address ?: prefillOsm?.displayAddress.orEmpty()) }
    var pinLat by remember(existing, prefillOsm) {
        mutableDoubleStateOf(
            existing?.lat?.let { CumanaGeo.clampToSucre(it, CumanaGeo.DEFAULT_LNG).first }
                ?: prefillOsm?.lat?.let { CumanaGeo.clampToSucre(it, CumanaGeo.DEFAULT_LNG).first }
                ?: userLat.takeIf { CumanaGeo.isInsideSucre(it, userLng) }
                ?: CumanaGeo.DEFAULT_LAT
        )
    }
    var pinLng by remember(existing, prefillOsm) {
        mutableDoubleStateOf(
            existing?.lng?.let { CumanaGeo.clampToSucre(CumanaGeo.DEFAULT_LAT, it).second }
                ?: prefillOsm?.lng?.let { CumanaGeo.clampToSucre(CumanaGeo.DEFAULT_LAT, it).second }
                ?: userLng.takeIf { CumanaGeo.isInsideSucre(userLat, it) }
                ?: CumanaGeo.DEFAULT_LNG
        )
    }
    var hoursSummary by remember(existing) { mutableStateOf(existing?.hoursSummary ?: "Abierto · 8:00 a. m. – 6:00 p. m.") }
    var weeklyHours by remember(existing) { mutableStateOf(existing?.weeklyHours ?: "Lun–Sáb: 8:00 a. m. – 6:00 p. m.") }
    var openNow by remember(existing) { mutableStateOf(existing?.openNow ?: true) }
    var onDuty by remember(existing) { mutableStateOf(existing?.onDuty ?: false) }
    var whatsapp by remember(existing) { mutableStateOf(existing?.whatsapp.orEmpty()) }
    var phone by remember(existing) { mutableStateOf(existing?.phone.orEmpty()) }
    var description by remember(existing) { mutableStateOf(existing?.description.orEmpty()) }
    var photoUri by remember(existing) { mutableStateOf(existing?.photoUrl.orEmpty()) }

    val existingPm = remember(existing) { existing?.pagoMovilData?.split("|").orEmpty() }
    var pmBank by remember(existing) { mutableStateOf(existingPm.getOrNull(0).orEmpty()) }
    var pmPhone by remember(existing) { mutableStateOf(existingPm.getOrNull(1).orEmpty()) }
    var pmRif by remember(existing) { mutableStateOf(existingPm.getOrNull(2).orEmpty()) }

    val selectedPayments = remember(existing) {
        mutableStateListOf<String>().apply {
            val init = existing?.paymentMethods?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
                ?: listOf("Pago Móvil", "Efectivo")
            addAll(init)
        }
    }

    val catalogRows = remember(existing) {
        mutableStateListOf<Pair<String, String>>().apply {
            val parsed = existing?.catalogPreview?.split("||")?.mapNotNull { entry ->
                val pair = entry.split("::")
                if (pair.size == 2 && pair[0].isNotBlank()) pair[0] to pair[1] else null
            }.orEmpty()
            addAll(parsed)
        }
    }
    var newProductName by remember { mutableStateOf("") }
    var newProductPrice by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SeaMist
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (existing == null) "Nuevo negocio" else "Editar negocio",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NavyDeep
                    )
                    Text(
                        text = "Toca el mapa para ubicar",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMuted
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = NavyDeep)
                }
            }
            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Interactive Mini OpenStreetMap Pin Picker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(185.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.5.dp, NavyDeep.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                ) {
                    MiniOsmPinPicker(
                        lat = pinLat,
                        lng = pinLng,
                        onPickLocation = { la, lo ->
                            pinLat = la
                            pinLng = lo
                        }
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(ChickYellow)
                            .clickable {
                                if (CumanaGeo.isInsideSucre(userLat, userLng)) {
                                    pinLat = userLat
                                    pinLng = userLng
                                } else {
                                    pinLat = CumanaGeo.DEFAULT_LAT
                                    pinLng = CumanaGeo.DEFAULT_LNG
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.MyLocation, null, tint = NavyDeep, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Usar GPS", style = MaterialTheme.typography.labelSmall, color = NavyDeep, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = String.format("Pin: %.5f, %.5f", pinLat, pinLng),
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateMuted
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del negocio *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("editor_business_name")
                )

                Text("Categoría", style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BUSINESS_CATEGORIES.forEach { (code, label) ->
                        CategoryHeaderChip(
                            label = label,
                            selected = category == code,
                            onClick = { category = code },
                            accentSelected = NavyDeep
                        )
                    }
                }

                Text("Sector", style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CUMANA_SECTORS.drop(1).forEach { s ->
                        CategoryHeaderChip(
                            label = s,
                            selected = sector == s,
                            onClick = { sector = s },
                            accentSelected = ChickYellow,
                            contentSelected = NavyDeep
                        )
                    }
                }

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Dirección / punto de referencia *") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción breve del comercio") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                // Hours & Status Switches
                OutlinedTextField(
                    value = hoursSummary,
                    onValueChange = { hoursSummary = it },
                    label = { Text("Horario") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = weeklyHours,
                    onValueChange = { weeklyHours = it },
                    label = { Text("Horario semanal") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PureWhite)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Abierto ahora", style = MaterialTheme.typography.bodyMedium, color = NavyDeep)
                    Switch(
                        checked = openNow,
                        onCheckedChange = { openNow = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = NavyDeep, checkedThumbColor = ChickYellow)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PureWhite)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("De turno 24H", style = MaterialTheme.typography.bodyMedium, color = NavyDeep)
                    Switch(
                        checked = onDuty,
                        onCheckedChange = { onDuty = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = CoralSunset, checkedThumbColor = PureWhite)
                    )
                }

                // Contact
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = whatsapp,
                        onValueChange = { whatsapp = it },
                        label = { Text("WhatsApp (58...)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Teléfono") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Payments
                Text("Métodos de pago", style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PAYMENT_OPTIONS.forEach { method ->
                        val active = method in selectedPayments
                        CategoryHeaderChip(
                            label = method,
                            selected = active,
                            onClick = {
                                if (active && selectedPayments.size > 1) selectedPayments.remove(method)
                                else if (!active) selectedPayments.add(method)
                            },
                            accentSelected = ChickYellow,
                            contentSelected = NavyDeep
                        )
                    }
                }
                Text("Pago Móvil", style = MaterialTheme.typography.labelMedium, color = SlateMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = pmBank, onValueChange = { pmBank = it }, label = { Text("Banco") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = pmPhone, onValueChange = { pmPhone = it }, label = { Text("Teléf.") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = pmRif, onValueChange = { pmRif = it }, label = { Text("CI/RIF") }, singleLine = true, modifier = Modifier.weight(1f))
                }

                // Dynamic Products & Prices Catalog Editor
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("Catálogo", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                catalogRows.forEachIndexed { idx, (itemName, itemPrice) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PureWhite)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(itemName, style = MaterialTheme.typography.bodyMedium, color = NavyDeep, modifier = Modifier.weight(1f))
                        Text(itemPrice, style = MaterialTheme.typography.labelLarge, color = CoralSunset)
                        IconButton(onClick = { catalogRows.removeAt(idx) }) {
                            Icon(Icons.Rounded.RemoveCircleOutline, "Quitar producto", tint = CoralDeep)
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newProductName,
                        onValueChange = { newProductName = it },
                        label = { Text("Producto o servicio") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                    OutlinedTextField(
                        value = newProductPrice,
                        onValueChange = { newProductPrice = it },
                        label = { Text("Precio") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                    IconButton(
                        onClick = {
                            if (newProductName.trim().isNotEmpty()) {
                                catalogRows.add(newProductName.trim() to newProductPrice.trim().ifBlank { "Consultar" })
                                newProductName = ""
                                newProductPrice = ""
                            }
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ChickYellow)
                    ) {
                        Icon(Icons.Rounded.Add, "Agregar producto", tint = NavyDeep)
                    }
                }

                // Zero-permission Photo Picker
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, null, tint = NavyDeep)
                    Spacer(Modifier.width(8.dp))
                    Text(if (photoUri.isBlank()) "Agregar foto del local" else "Cambiar foto seleccionada", color = NavyDeep)
                }
                if (photoUri.isNotBlank()) {
                    AsyncImage(
                        model = photoUri,
                        contentDescription = "Vista previa del negocio",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }

                // Save Button
                Button(
                    onClick = {
                        val pagoMovil = if (pmBank.isNotBlank() && pmPhone.isNotBlank() && pmRif.isNotBlank()) {
                            "${pmBank.trim()}|${pmPhone.trim()}|${pmRif.trim()}"
                        } else {
                            ""
                        }
                        val catalogCsv = catalogRows.joinToString("||") { "${it.first}::${it.second}" }
                        onSave(
                            existing?.id,
                            name,
                            category,
                            sector,
                            address,
                            pinLat,
                            pinLng,
                            hoursSummary,
                            weeklyHours,
                            openNow,
                            onDuty,
                            whatsapp,
                            phone,
                            selectedPayments.joinToString(","),
                            pagoMovil,
                            catalogCsv,
                            description,
                            photoUri
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("editor_save_business_button")
                ) {
                    Icon(Icons.Rounded.Save, null, tint = ChickYellow, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (existing == null) "Guardar negocio" else "Guardar cambios")
                }

                if (existing != null) {
                    OutlinedButton(
                        onClick = { confirmDelete = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralDeep),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Delete, null, tint = CoralDeep, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Eliminar negocio", color = CoralDeep)
                    }
                }
            }
        }
    }

    if (confirmDelete && existing != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("¿Eliminar negocio?") },
            text = { Text("Se borrará \"${existing.name}\" del mapa y el directorio.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete(existing)
                }) {
                    Text("Eliminar", color = CoralDeep)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancelar", color = NavyDeep)
                }
            }
        )
    }
}

@Composable
private fun MiniOsmPinPicker(
    lat: Double,
    lng: Double,
    onPickLocation: (Double, Double) -> Unit
) {
    val context = LocalContext.current
    val (clampedLat, clampedLng) = CumanaGeo.clampToSucre(lat, lng)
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
            isHorizontalMapRepetitionEnabled = false
            isVerticalMapRepetitionEnabled = false
            minZoomLevel = 9.0
            maxZoomLevel = 19.0
            setScrollableAreaLimitDouble(sucreBounds)
            controller.setZoom(14.5)
            controller.setCenter(GeoPoint(clampedLat, clampedLng))
            var isClamping = false
            addMapListener(object : MapListener {
                override fun onScroll(event: ScrollEvent?): Boolean {
                    if (!isClamping) {
                        val c = this@apply.mapCenter
                        val (sLat, sLng) = CumanaGeo.clampToSucre(c.latitude, c.longitude)
                        if (kotlin.math.abs(c.latitude - sLat) > 0.0005 || kotlin.math.abs(c.longitude - sLng) > 0.0005) {
                            isClamping = true
                            this@apply.controller.setCenter(GeoPoint(sLat, sLng))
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

    var lastAnimatedCoords by remember { mutableStateOf(clampedLat to clampedLng) }
    var lastMarkerSignature by remember { mutableStateOf("") }

    androidx.compose.runtime.LaunchedEffect(clampedLat, clampedLng) {
        val target = clampedLat to clampedLng
        if (target != lastAnimatedCoords) {
            lastAnimatedCoords = target
            mapView.controller.animateTo(GeoPoint(clampedLat, clampedLng))
        }
    }

    DisposableEffect(mapView) {
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        update = { view ->
            val signature = "${clampedLat}_${clampedLng}"
            if (view.overlays.isEmpty() || lastMarkerSignature != signature) {
                lastMarkerSignature = signature
                val point = GeoPoint(clampedLat, clampedLng)
                view.overlays.clear()
                view.overlays.add(
                    MapEventsOverlay(object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                            if (p != null) {
                                val (la, lo) = CumanaGeo.clampToSucre(p.latitude, p.longitude)
                                onPickLocation(la, lo)
                            }
                            return true
                        }

                        override fun longPressHelper(p: GeoPoint?): Boolean = false
                    })
                )
                val marker = Marker(view).apply {
                    position = point
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = "Ubicación en Sucre"
                }
                view.overlays.add(marker)
                view.invalidate()
            }
        },
        modifier = Modifier.fillMaxWidth().height(185.dp)
    )
}
