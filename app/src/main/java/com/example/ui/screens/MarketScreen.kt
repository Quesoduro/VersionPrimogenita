package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.cloud.CloudChatThread
import com.example.data.cloud.CloudMarketListing
import com.example.data.cloud.CloudPriceReport
import com.example.data.cloud.CloudPublicProfile
import com.example.data.cloud.CloudShoppingList
import com.example.data.cloud.CloudTradeQuote
import com.example.data.cloud.CloudTradeRequest
import com.example.ui.components.CategoryHeaderChip
import com.example.ui.components.DecodedPhotoImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MixedChangeCalculatorSheet
import com.example.ui.components.SharedShoppingListSheet
import com.example.ui.components.StatusPill
import com.example.ui.components.TradeQuotesSheet
import com.example.ui.components.UserAvatar
import com.example.ui.theme.ChickYellow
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
import com.example.util.AudioGuideLanguage
import com.example.util.CUMANA_SECTORS
import com.example.util.CumanaGeo
import com.example.util.CurrencyHelper
import com.example.util.DeviceActions
import java.util.Locale

@Composable
fun MarketScreen(
    listings: List<CloudMarketListing>,
    publicProfiles: Map<String, CloudPublicProfile>,
    bcvUsdRate: Double,
    appLanguage: AudioGuideLanguage = AudioGuideLanguage.ES,
    currentUserId: String?,
    isModerator: Boolean = false,
    isPublishing: Boolean,
    favoriteIds: Set<String> = emptySet(),
    userLat: Double = CumanaGeo.DEFAULT_LAT,
    userLng: Double = CumanaGeo.DEFAULT_LNG,
    ratingSummaryFn: (String?) -> Pair<Float, Int> = { 0f to 0 },
    marketChatForListingFn: (String) -> CloudChatThread? = { null },
    onToggleFavorite: (String) -> Unit = {},
    onSubmitMarketRating: (CloudChatThread, Int, String) -> Unit = { _, _, _ -> },
    onOpenPublicProfile: (String) -> Unit,
    onChatSeller: (CloudMarketListing) -> Unit,
    onToggleStatus: (CloudMarketListing) -> Unit,
    onDeleteListing: (String) -> Unit,
    onReportListing: (CloudMarketListing) -> Unit,
    shoppingLists: List<CloudShoppingList> = emptyList(),
    priceReports: List<CloudPriceReport> = emptyList(),
    tradeRequests: List<CloudTradeRequest> = emptyList(),
    tradeQuotes: List<CloudTradeQuote> = emptyList(),
    onCreateShoppingList: (String, List<String>) -> Unit = { _, _ -> },
    onToggleShoppingItem: (CloudShoppingList, String) -> Unit = { _, _ -> },
    onJoinShoppingList: (String) -> Unit = {},
    onPublishTradeRequest: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onSubmitTradeQuote: (CloudTradeRequest, Double, String, String) -> Unit = { _, _, _, _ -> },
    onDeleteTradeRequest: (String) -> Unit = {},
    onPublishListing: (
        type: String,
        title: String,
        description: String,
        priceUsd: Double,
        zone: String,
        whatsapp: String?,
        photoUris: List<Uri>,
        acceptsSwap: Boolean
    ) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var search by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("ALL") } // ALL, PRODUCT, SERVICE, FAV
    var showFilters by remember { mutableStateOf(false) }
    var minPriceText by remember { mutableStateOf("") }
    var maxPriceText by remember { mutableStateOf("") }
    var maxDistanceKm by remember { mutableStateOf<Double?>(null) }
    var showComposer by remember { mutableStateOf(false) }
    var showShoppingLists by remember { mutableStateOf(false) }
    var showTradeQuotes by remember { mutableStateOf(false) }
    var showMixedCalc by remember { mutableStateOf(false) }
    var ratingTargetChat by remember { mutableStateOf<Pair<CloudChatThread, String>?>(null) }

    val distancesById = remember(listings, userLat, userLng) {
        listings.associate { item ->
            val center = CumanaGeo.sectorCenter(item.zone)
            val km = if (center != null) {
                DeviceActions.distanceKm(userLat, userLng, center.first, center.second)
            } else null
            item.id to km
        }
    }

    val filtered = remember(listings, search, filterType, favoriteIds, minPriceText, maxPriceText, maxDistanceKm, distancesById) {
        val q = search.trim().lowercase(Locale.getDefault())
        val minP = minPriceText.replace(',', '.').toDoubleOrNull()
        val maxP = maxPriceText.replace(',', '.').toDoubleOrNull()
        listings.filter { item ->
            val matchType = when (filterType) {
                "FAV" -> item.id in favoriteIds
                "ALL" -> true
                "RENT" -> item.type in setOf("RENT_ROOM", "RENT_LOCAL", "RENT_VEHICLE")
                "SWAP" -> item.type == "SWAP" || item.acceptsSwap
                else -> item.type == filterType
            }
            val matchQuery = q.isEmpty() ||
                item.title.lowercase(Locale.getDefault()).contains(q) ||
                item.description.lowercase(Locale.getDefault()).contains(q) ||
                item.zone.lowercase(Locale.getDefault()).contains(q)
            val matchMin = minP == null || item.priceUsd >= minP
            val matchMax = maxP == null || (item.priceUsd > 0.0 && item.priceUsd <= maxP)
            val dist = distancesById[item.id]
            val matchDist = maxDistanceKm == null || (dist != null && dist <= maxDistanceKm!!)
            matchType && matchQuery && matchMin && matchMax && matchDist
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Buscar productos o servicios...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = cs.primary) },
                        trailingIcon = {
                            if (search.isNotBlank()) {
                                IconButton(onClick = { search = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_clear_search))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .background(cs.surface, RoundedCornerShape(16.dp))
                            .testTag("market_search_input")
                    )
                    val hasExtraFilters = minPriceText.isNotBlank() || maxPriceText.isNotBlank() || maxDistanceKm != null
                    IconButton(
                        onClick = { showFilters = !showFilters },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (hasExtraFilters || showFilters) ChickYellow else cs.surface)
                            .border(1.dp, cs.outline, RoundedCornerShape(14.dp))
                            .testTag("market_filter_toggle")
                    ) {
                        Icon(
                            Icons.Rounded.Tune,
                            contentDescription = "Filtros de precio y cercanía",
                            tint = if (hasExtraFilters || showFilters) NavyDeep else cs.onSurface
                        )
                    }
                }
            }

            if (showFilters) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(cs.surface)
                            .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Filtrar por precio (USD) y cercanía", style = MaterialTheme.typography.labelLarge, color = cs.onSurface)
                            TextButton(onClick = {
                                minPriceText = ""
                                maxPriceText = ""
                                maxDistanceKm = null
                            }) {
                                Text("Limpiar")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = minPriceText,
                                onValueChange = { minPriceText = it },
                                label = { Text("Mín $") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = maxPriceText,
                                onValueChange = { maxPriceText = it },
                                label = { Text("Máx $") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                null to "Cualquier dist.",
                                2.0 to "≤ 2 km",
                                5.0 to "≤ 5 km",
                                10.0 to "≤ 10 km"
                            ).forEach { (km, label) ->
                                CategoryHeaderChip(
                                    label = label,
                                    selected = maxDistanceKm == km,
                                    onClick = { maxDistanceKm = km },
                                    accentSelected = ChickYellow,
                                    contentSelected = NavyDeep
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showShoppingLists = true },
                        modifier = Modifier.height(48.dp).testTag("market_shopping_list_button")
                    ) {
                        Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Listas (${shoppingLists.size})")
                    }
                    OutlinedButton(
                        onClick = { showTradeQuotes = true },
                        modifier = Modifier.height(48.dp).testTag("market_trade_quotes_button")
                    ) {
                        Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Presupuestos (${tradeRequests.size})")
                    }
                    OutlinedButton(
                        onClick = { showMixedCalc = true },
                        modifier = Modifier.height(48.dp).testTag("market_mixed_calc_button")
                    ) {
                        Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Vuelto mixto")
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "ALL" to "Todo",
                        "PRODUCT" to "Productos",
                        "SERVICE" to "Servicios",
                        "RENT" to "Alquileres",
                        "SWAP" to "Trueque",
                        "FAV" to "Favoritos (${favoriteIds.size})"
                    ).forEach { (code, label) ->
                        CategoryHeaderChip(label, filterType == code, { filterType = code })
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        EmptyStateCard(
                            icon = Icons.Rounded.ShoppingBag,
                            title = if (filterType == "FAV") "Sin favoritos guardados" else "Sin publicaciones",
                            subtitle = ""
                        )
                        if (filterType != "FAV") {
                            Button(
                                onClick = { showComposer = true },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("market_empty_publish_button")
                            ) {
                                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Publicar en Mercado")
                            }
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    val authorProfile = publicProfiles[item.authorUid]
                    val displayName = authorProfile?.displayName?.ifBlank { null } ?: item.authorName
                    val avatarUrl = authorProfile?.photoDataUrl?.ifBlank { null } ?: item.authorPhotoDataUrl
                    val (avgRating, ratingCount) = ratingSummaryFn(item.authorUid)
                    val marketChat = marketChatForListingFn(item.id)
                    MarketListingCard(
                        listing = item,
                        authorName = displayName,
                        authorAvatar = avatarUrl,
                        avgRating = avgRating,
                        ratingCount = ratingCount,
                        distanceKm = distancesById[item.id],
                        bcvUsdRate = bcvUsdRate,
                        appLanguage = appLanguage,
                        isFavorite = item.id in favoriteIds,
                        canRate = marketChat != null && currentUserId != null && item.authorUid != currentUserId,
                        isOwner = currentUserId != null && item.authorUid == currentUserId,
                        onOpenAuthor = { onOpenPublicProfile(item.authorUid) },
                        onToggleFavorite = { onToggleFavorite(item.id) },
                        onChatSeller = { onChatSeller(item) },
                        onRateClick = {
                            if (marketChat != null) {
                                ratingTargetChat = marketChat to displayName
                            }
                        },
                        onToggleStatus = { onToggleStatus(item) },
                        onDelete = { onDeleteListing(item.id) },
                        onReport = { onReportListing(item) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showComposer = true },
            containerColor = CoralSunset,
            contentColor = PureWhite,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("market_publish_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Publicar en Mercado")
        }
    }

    if (showComposer) {
        PublishMarketSheet(
            isPublishing = isPublishing,
            onDismiss = { showComposer = false },
            onPublish = { type, title, desc, priceUsd, zone, wa, uris, acceptsSwap ->
                onPublishListing(type, title, desc, priceUsd, zone, wa, uris, acceptsSwap)
                showComposer = false
            }
        )
    }

    if (showShoppingLists) {
        SharedShoppingListSheet(
            lists = shoppingLists,
            priceReports = priceReports,
            onCreateList = onCreateShoppingList,
            onToggleItem = onToggleShoppingItem,
            onJoinByCode = onJoinShoppingList,
            onDismiss = { showShoppingLists = false }
        )
    }

    if (showTradeQuotes) {
        TradeQuotesSheet(
            requests = tradeRequests,
            quotes = tradeQuotes,
            currentUserId = currentUserId,
            isModerator = isModerator,
            onPublishRequest = onPublishTradeRequest,
            onSubmitQuote = onSubmitTradeQuote,
            onDeleteRequest = onDeleteTradeRequest,
            onDismiss = { showTradeQuotes = false }
        )
    }

    if (showMixedCalc) {
        MixedChangeCalculatorSheet(
            bcvUsdRate = bcvUsdRate,
            onDismiss = { showMixedCalc = false }
        )
    }

    val ratePair = ratingTargetChat
    if (ratePair != null) {
        var stars by remember(ratePair.first.id) { mutableIntStateOf(5) }
        var comment by remember(ratePair.first.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { ratingTargetChat = null },
            title = { Text("Calificar a ${ratePair.second}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..5).forEach { idx ->
                            IconButton(
                                onClick = { stars = idx },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "$idx estrellas",
                                    tint = if (idx <= stars) ChickYellow else cs.outline,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Comentario breve (opcional)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitMarketRating(ratePair.first, stars, comment)
                        ratingTargetChat = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite)
                ) {
                    Text("Enviar")
                }
            },
            dismissButton = {
                TextButton(onClick = { ratingTargetChat = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun MarketListingCard(
    listing: CloudMarketListing,
    authorName: String,
    authorAvatar: String?,
    avgRating: Float,
    ratingCount: Int,
    distanceKm: Double?,
    bcvUsdRate: Double,
    appLanguage: AudioGuideLanguage = AudioGuideLanguage.ES,
    isFavorite: Boolean,
    canRate: Boolean,
    isOwner: Boolean,
    onOpenAuthor: () -> Unit,
    onToggleFavorite: () -> Unit,
    onChatSeller: () -> Unit,
    onRateClick: () -> Unit,
    onToggleStatus: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val isSold = listing.status == "SOLD"
    val convertedRef = if (listing.priceUsd > 0.0) {
        val local = CurrencyHelper.convertFromUsd(listing.priceUsd, appLanguage, bcvUsdRate)
        if (appLanguage == AudioGuideLanguage.EN) ""
        else CurrencyHelper.formatLocalAmount(local, appLanguage)
    } else ""
    val bsExtraRef = if (listing.priceUsd > 0.0 && bcvUsdRate > 0.0 && appLanguage != AudioGuideLanguage.ES) {
        String.format(Locale.getDefault(), "Bs. %.2f", listing.priceUsd * bcvUsdRate)
    } else ""

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cs.surface)
            .border(1.dp, cs.outline, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenAuthor),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UserAvatar(
                    name = authorName,
                    photoDataUrl = authorAvatar,
                    size = 36.dp
                )
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            authorName,
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (ratingCount > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isDark) NightYellowSoft else Color(0xFFFFF4C7))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Rounded.Star, null, tint = if (isDark) ChickYellow else Color(0xFFD4A400), modifier = Modifier.size(12.dp))
                                Text(
                                    String.format(Locale.US, "%.1f (%d)", avgRating, ratingCount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDark) ChickYellow else NavyDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(12.dp))
                        val zoneLabel = if (distanceKm != null) {
                            "${listing.zone} · ${DeviceActions.formatDistance(distanceKm)}"
                        } else listing.zone
                        Text(zoneLabel, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    }
                }
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("market_fav_${listing.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) "Quitar de favoritos" else "Guardar en favoritos",
                    tint = if (isFavorite) CoralSunset else cs.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val typeLabel = when (listing.type) {
                "SERVICE" -> "Servicio"
                "RENT_ROOM" -> "Alq. Cuarto"
                "RENT_LOCAL" -> "Alq. Local"
                "RENT_VEHICLE" -> "Alq. Vehículo"
                "SWAP" -> "Trueque"
                else -> "Producto"
            }
            StatusPill(
                text = typeLabel,
                backgroundColor = if (isDark) cs.surfaceVariant else NavySoft,
                contentColor = cs.onSurface
            )
            if (listing.acceptsSwap && listing.type != "SWAP") {
                StatusPill(
                    text = "Acepta trueque",
                    backgroundColor = if (isDark) NightYellowSoft else Color(0xFFFFF4C7),
                    contentColor = if (isDark) ChickYellow else NavyDeep
                )
            }
            if (ratingCount >= 3 && avgRating >= 4.0f) {
                StatusPill(
                    text = "Vendedor confiable",
                    backgroundColor = if (isDark) NightGreenSoft else OpenGreenSoft,
                    contentColor = if (isDark) Color(0xFF8BE2C3) else OpenGreen,
                    icon = Icons.Rounded.Verified
                )
            }
            StatusPill(
                text = if (isSold) "Vendido" else "Disponible",
                backgroundColor = if (isSold) {
                    if (isDark) NightCoralSoft else CoralSoft
                } else {
                    if (isDark) NightGreenSoft else OpenGreenSoft
                },
                contentColor = if (isSold) {
                    if (isDark) Color(0xFFFFB2A6) else CoralDeep
                } else {
                    if (isDark) Color(0xFF8BE2C3) else OpenGreen
                }
            )
        }

        val galleryPhotos = remember(listing.photoUrls, listing.photoDataUrl) {
            listing.photoUrls?.filter { it.isNotBlank() }?.takeIf { it.isNotEmpty() }
                ?: listOfNotNull(listing.photoDataUrl?.takeIf { it.isNotBlank() })
        }
        if (galleryPhotos.size == 1) {
            DecodedPhotoImage(
                photoSource = galleryPhotos.first(),
                contentDescription = listing.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(14.dp))
            )
        } else if (galleryPhotos.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                galleryPhotos.forEachIndexed { idx, src ->
                    DecodedPhotoImage(
                        photoSource = src,
                        contentDescription = "${listing.title} foto ${idx + 1}",
                        modifier = Modifier
                            .width(230.dp)
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = listing.title,
                style = MaterialTheme.typography.titleMedium,
                color = cs.onSurface,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (listing.priceUsd > 0.0) {
                        String.format(Locale.US, "$%.2f", listing.priceUsd)
                    } else "A convenir",
                    style = MaterialTheme.typography.titleMedium,
                    color = CoralSunset,
                    fontWeight = FontWeight.Bold
                )
                if (convertedRef.isNotBlank()) {
                    Text(convertedRef, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                }
                if (bsExtraRef.isNotBlank()) {
                    Text(bsExtraRef, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
            }
        }

        Text(listing.description, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)

        if (isOwner) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onToggleStatus,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isSold) "Activar" else "Vendido")
                }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = CoralSunset, modifier = Modifier.size(18.dp))
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onChatSeller,
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Privado", maxLines = 1)
                }
                if (!listing.whatsapp.isNullOrBlank()) {
                    Button(
                        onClick = {
                            DeviceActions.openWhatsApp(
                                context,
                                listing.whatsapp,
                                "Hola $authorName, vi '${listing.title}' en Mercado de Primogénita."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = OpenGreen, contentColor = PureWhite),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("WhatsApp", maxLines = 1)
                    }
                }
                if (canRate) {
                    IconButton(
                        onClick = onRateClick,
                        modifier = Modifier.testTag("market_rate_${listing.id}")
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = "Calificar vendedor", tint = ChickYellow)
                    }
                }
                IconButton(onClick = onReport) {
                    Icon(Icons.Rounded.Flag, contentDescription = "Reportar", tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PublishMarketSheet(
    isPublishing: Boolean,
    onDismiss: () -> Unit,
    onPublish: (String, String, String, Double, String, String?, List<Uri>, Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var type by remember { mutableStateOf("PRODUCT") }
    var acceptsSwap by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var zone by remember { mutableStateOf("Centro") }
    var whatsapp by remember { mutableStateOf("") }
    var photoUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(4)
    ) { uris ->
        if (uris.isNotEmpty()) photoUris = uris.take(4)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Publicar en Mercado", style = MaterialTheme.typography.headlineSmall, color = cs.onSurface)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = cs.onSurfaceVariant)
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "PRODUCT" to "Producto",
                    "SERVICE" to "Servicio",
                    "RENT_ROOM" to "Alq. Cuarto",
                    "RENT_LOCAL" to "Alq. Local",
                    "RENT_VEHICLE" to "Alq. Vehículo",
                    "SWAP" to "Trueque"
                ).forEach { (code, label) ->
                    CategoryHeaderChip(
                        label = label,
                        selected = type == code,
                        onClick = {
                            type = code
                            if (code == "SWAP") acceptsSwap = true
                        },
                        accentSelected = NavyDeep
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(cs.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Acepto intercambio / trueque", style = MaterialTheme.typography.labelLarge, color = cs.onSurface)
                    Text(
                        if (type == "SWAP") "Activado por publicación de trueque" else "Permite ofertas de cambio o parte de pago",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
                Switch(
                    checked = if (type == "SWAP") true else acceptsSwap,
                    onCheckedChange = { if (type != "SWAP") acceptsSwap = it },
                    enabled = type != "SWAP"
                )
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CUMANA_SECTORS.drop(1).forEach { s ->
                    CategoryHeaderChip(s, zone == s, { zone = s }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("market_title_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Precio USD (0 = convenir)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("WhatsApp (opc.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                maxLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("market_desc_input")
            )
            if (photoUris.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    photoUris.forEachIndexed { idx, uri ->
                        DecodedPhotoImage(
                            photoSource = uri.toString(),
                            contentDescription = "Foto ${idx + 1}",
                            bypassDataSaver = true,
                            modifier = Modifier
                                .size(110.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                }
            }
            OutlinedButton(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, null, tint = cs.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (photoUris.isNotEmpty()) "Fotos seleccionadas (${photoUris.size}/4)" else "Adjuntar hasta 4 fotos",
                    color = cs.primary
                )
            }
            Button(
                onClick = {
                    val price = priceText.replace(',', '.').toDoubleOrNull() ?: 0.0
                    val finalSwap = type == "SWAP" || acceptsSwap
                    onPublish(type, title, description, price, zone, whatsapp.ifBlank { null }, photoUris, finalSwap)
                },
                enabled = !isPublishing,
                colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("market_submit_button")
            ) {
                Text(if (isPublishing) "Publicando..." else "Publicar")
            }
        }
    }
}
