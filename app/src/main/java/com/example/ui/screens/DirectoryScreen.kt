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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.cloud.CloudBusinessPromotion
import com.example.data.local.BusinessEntity
import com.example.ui.components.CategoryHeaderChip
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.OpenStatusBadge
import com.example.ui.components.PaymentChipRow
import com.example.ui.components.PlacePhotoImage
import com.example.ui.components.RatingBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.drawableForKey
import com.example.ui.state.ServiceHubSection
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.WhatsAppGreen
import com.example.util.DeviceActions
import com.example.util.QrCodeHelper

@Composable
fun DirectoryScreen(
    businesses: List<BusinessEntity>,
    heroPhotoUrl: String = "",
    promos: List<CloudBusinessPromotion> = emptyList(),
    distanceFn: (Double, Double) -> Double,
    onOpenBusiness: (BusinessEntity) -> Unit,
    onToggleFavorite: (BusinessEntity) -> Unit,
    onOpenServiceSection: (ServiceHubSection) -> Unit,
    onAddBusiness: () -> Unit = {}
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("TODOS") }
    var onlyFlashPromos by remember { mutableStateOf(false) }
    var showQrLookupDialog by remember { mutableStateOf(false) }

    val featured = remember(businesses) { businesses.filter { it.featured } }
    val promoBizIds = remember(promos) { promos.map { it.businessId }.toSet() }
    val filtered = remember(businesses, query, selectedCategory, onlyFlashPromos, promoBizIds) {
        val q = query.trim().lowercase()
        businesses.filter { b ->
            val matchCat = selectedCategory == "TODOS" || b.category == selectedCategory
            val matchPromo = !onlyFlashPromos || b.id in promoBizIds
            val matchQuery = q.isEmpty() ||
                b.name.lowercase().contains(q) ||
                b.sector.lowercase().contains(q) ||
                b.category.lowercase().contains(q) ||
                b.catalogPreview.lowercase().contains(q) ||
                b.description.lowercase().contains(q)
            matchCat && matchPromo && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Coastal Hero Banner introducing Primogénita Cumaná
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .aspectRatio(16f / 9f)
            ) {
                PlacePhotoImage(
                    photoUrl = heroPhotoUrl,
                    fallbackKey = "hero",
                    contentDescription = "Castillo de San Antonio de la Eminencia, Cumaná",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x220B2545), Color(0xCC0B2545))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    StatusPill("La Primogénita · Sucre", ChickYellow, NavyDeep)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Cumaná",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite
                    )
                }
            }
        }

        // Quick Utility Row (Pharmacies, Weather, Mochima, Currency Calculator)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(ChickYellow)
                            .clickable { onOpenServiceSection(ServiceHubSection.EMERGENCY) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.LocalPharmacy, null, tint = NavyDeep, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("De Turno", style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                            Text("Farmacias 24H", style = MaterialTheme.typography.labelSmall, color = NavyDeep)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(NavyDeep)
                            .clickable { onOpenServiceSection(ServiceHubSection.CALCULATOR) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Calculate, null, tint = ChickYellow, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Calculadora", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                            Text("USD / EUR ↔ Bs.", style = MaterialTheme.typography.labelSmall, color = ChickYellow)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(PureWhite)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                            .clickable { onOpenServiceSection(ServiceHubSection.WEATHER) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.WbSunny, null, tint = CoralSunset, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Clima y Mar", style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                            Text("Golfo de Cariaco", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CoralSunset)
                            .clickable { onOpenServiceSection(ServiceHubSection.MOCHIMA) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.BeachAccess, null, tint = PureWhite, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Mochima", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                            Text("Playas y lanchas", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFEFEA))
                        }
                    }
                }
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar comercio o sector...") },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = NavyDeep) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Clear, stringResource(R.string.cd_clear_search), tint = SlateMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                    focusedBorderColor = NavyDeep,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .testTag("directory_search_input")
            )
        }

        // Flash Promos "Solo hoy" + QR Check-in (#25, #28)
        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryHeaderChip(
                        label = "⚡ Solo hoy (${promos.size})",
                        selected = onlyFlashPromos,
                        onClick = { onlyFlashPromos = !onlyFlashPromos },
                        accentSelected = CoralDeep,
                        contentSelected = PureWhite
                    )
                    OutlinedButton(
                        onClick = { showQrLookupDialog = true },
                        modifier = Modifier.height(48.dp).testTag("directory_verify_qr_button")
                    ) {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Verificar por QR", color = NavyDeep)
                    }
                }
                if (promos.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(promos, key = { it.id }) { promo ->
                            val targetBiz = businesses.firstOrNull { it.id == promo.businessId }
                            Column(
                                modifier = Modifier
                                    .width(220.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CoralSoft)
                                    .border(1.dp, CoralSunset, RoundedCornerShape(14.dp))
                                    .clickable { if (targetBiz != null) onOpenBusiness(targetBiz) }
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = CoralDeep, modifier = Modifier.size(14.dp))
                                    Text("SOLO HOY", style = MaterialTheme.typography.labelSmall, color = CoralDeep, fontWeight = FontWeight.Bold)
                                }
                                Text(promo.title, style = MaterialTheme.typography.titleSmall, color = NavyDeep, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (promo.priceRef.isNotBlank()) {
                                    Text(promo.priceRef, style = MaterialTheme.typography.labelLarge, color = CoralDeep, fontWeight = FontWeight.Bold)
                                }
                                if (targetBiz != null) {
                                    Text(targetBiz.name, style = MaterialTheme.typography.labelSmall, color = SlateMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Category chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "TODOS" to "Todos",
                    "FARMACIA" to "Farmacias",
                    "COMIDA" to "Comida",
                    "REPUESTOS" to "Repuestos",
                    "SERVICIOS" to "Servicios",
                    "TURISMO" to "Turismo",
                    "PLAYA" to "Playas",
                    "BANCO" to "Bancos"
                ).forEach { (code, label) ->
                    CategoryHeaderChip(
                        label = label,
                        selected = selectedCategory == code,
                        onClick = { selectedCategory = code },
                        accentSelected = NavyDeep
                    )
                }
            }
        }

        // Featured carousel (when not searching)
        if (query.isBlank() && selectedCategory == "TODOS" && featured.isNotEmpty()) {
            item {
                Text(
                    text = "Destacados",
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyDeep,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(featured, key = { "feat_${it.id}" }) { biz ->
                        Column(
                            modifier = Modifier
                                .width(230.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(PureWhite)
                                .border(1.5.dp, ChickYellow, RoundedCornerShape(18.dp))
                                .clickable { onOpenBusiness(biz) }
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill("Destacado", ChickYellow, NavyDeep)
                                RatingBadge(biz.rating, biz.reviewCount)
                            }
                            Text(biz.name, style = MaterialTheme.typography.titleSmall, color = NavyDeep, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${biz.sector} · ${biz.hoursSummary}", style = MaterialTheme.typography.bodySmall, color = SlateMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            PaymentChipRow(biz.paymentMethods, maxItems = 3)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Comercios (${filtered.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyDeep
                )
                Button(
                    onClick = onAddBusiness,
                    colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                    modifier = Modifier.height(48.dp).testTag("directory_add_business_button")
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Agregar")
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Storefront,
                    title = "Sin resultados",
                    subtitle = "",
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }
        } else {
            items(filtered, key = { it.id }) { biz ->
                val dist = distanceFn(biz.lat, biz.lng)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(PureWhite)
                        .border(
                            width = if (biz.featured) 1.5.dp else 1.dp,
                            color = if (biz.featured) ChickYellow else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable { onOpenBusiness(biz) }
                        .padding(14.dp)
                        .testTag("business_card_${biz.id}")
                ) {
                    if (biz.photoUrl.isNotBlank() || drawableForKey(biz.imageKey) != null) {
                        PlacePhotoImage(
                            photoUrl = biz.photoUrl,
                            fallbackKey = biz.imageKey,
                            contentDescription = biz.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 7f)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    Row(verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OpenStatusBadge(biz.openNow, biz.onDuty)
                                RatingBadge(biz.rating, biz.reviewCount)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(biz.name, style = MaterialTheme.typography.titleLarge, color = NavyDeep)
                            Text(
                                text = "${biz.sector} · ${DeviceActions.formatDistance(dist)} · ${biz.hoursSummary}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted
                            )
                        }
                        IconButton(onClick = { onToggleFavorite(biz) }) {
                            Icon(
                                imageVector = if (biz.favorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (biz.favorite) stringResource(R.string.cd_remove_favorite) else stringResource(R.string.cd_favorite),
                                tint = if (biz.favorite) CoralSunset else SlateMuted
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    PaymentChipRow(biz.paymentMethods, maxItems = 4)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                DeviceActions.openWhatsApp(context, biz.whatsapp, "Hola ${biz.name}, vi su perfil en Primogénita Cumaná.")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Chat, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("WhatsApp")
                        }
                        Button(
                            onClick = { onOpenBusiness(biz) },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Ver más")
                        }
                    }
                }
            }
        }
    }

    if (showQrLookupDialog) {
        var qrCodeText by remember { mutableStateOf("") }
        val matched = remember(qrCodeText, businesses) {
            val parsed = QrCodeHelper.parseBusinessIdFromPayload(qrCodeText)
            if (parsed == null) null else businesses.firstOrNull { it.id.equals(parsed, ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = { showQrLookupDialog = false },
            title = { Text("Verificar comercio por QR") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pega el código QR del local.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = qrCodeText,
                        onValueChange = { qrCodeText = it },
                        label = { Text("Código QR o ID del local") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (matched != null) {
                        Text("✓ Comercio encontrado: ${matched.name} (${matched.sector})", style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = matched != null,
                    onClick = {
                        if (matched != null) {
                            showQrLookupDialog = false
                            onOpenBusiness(matched)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite)
                ) {
                    Text("Abrir y calificar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showQrLookupDialog = false }) { Text("Cerrar") }
            }
        )
    }
}
