package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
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
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.cloud.CloudBusinessPromotion
import com.example.data.cloud.CloudBusinessReview
import com.example.data.cloud.CloudServiceBooking
import com.example.data.cloud.GoogleSignInButton
import com.example.data.local.BusinessEntity
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.OpenGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SeaMist
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.WhatsAppGreen
import com.example.util.BusinessQrCodeView
import com.example.util.DeviceActions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessDetailSheet(
    business: BusinessEntity,
    distanceKm: Double,
    reviews: List<CloudBusinessReview>,
    isSignedIn: Boolean,
    canEdit: Boolean = false,
    isVerified: Boolean = false,
    promos: List<CloudBusinessPromotion> = emptyList(),
    currentUserId: String? = null,
    serviceBookings: List<CloudServiceBooking> = emptyList(),
    onCreateServiceBooking: (serviceName: String, dateSlot: String, note: String) -> Unit = { _, _, _ -> },
    onSendOrderInChat: (String) -> Unit = {},
    onEdit: () -> Unit = {},
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSubmitReview: (Int, String) -> Unit,
    onCopyPagoMovil: (String) -> Unit,
    onPublishPromo: (String, String, String, Uri?) -> Unit = { _, _, _, _ -> },
    onDeletePromo: (String) -> Unit = {},
    onOpenDirectChat: () -> Unit = {},
    onReportBusiness: () -> Unit = {},
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var reviewStars by remember { mutableIntStateOf(5) }
    var reviewComment by remember { mutableStateOf("") }
    var showQrCard by remember { mutableStateOf(false) }
    var cartQuantities by remember(business.id) { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var bookingService by remember(business.id) { mutableStateOf("Consulta / Servicio general") }
    var bookingSlot by remember(business.id) { mutableStateOf("Hoy 3:00 PM") }
    var bookingNote by remember(business.id) { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OpenStatusBadge(business.openNow, business.onDuty)
                        if (isVerified) {
                            VerifiedBusinessBadge()
                        } else if (business.featured) {
                            StatusPill("Destacado", ChickYellow, NavyDeep)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = business.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = NavyDeep
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${business.sector} · ${DeviceActions.formatDistance(distanceKm)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted
                    )
                }
                if (canEdit) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("business_edit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Editar negocio",
                            tint = NavyDeep
                        )
                    }
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("business_favorite_button")
                ) {
                    Icon(
                        imageVector = if (business.favorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (business.favorite) stringResource(R.string.cd_remove_favorite) else stringResource(R.string.cd_favorite),
                        tint = if (business.favorite) CoralSunset else NavyDeep
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = SlateMuted
                    )
                }
            }

            if (business.photoUrl.isNotBlank() || drawableForKey(business.imageKey) != null) {
                Spacer(Modifier.height(12.dp))
                PlacePhotoImage(
                    photoUrl = business.photoUrl,
                    fallbackKey = business.imageKey,
                    contentDescription = business.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(16.dp))
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RatingBadge(business.rating, business.reviewCount + reviews.size)
                Text(
                    text = business.category.lowercase().replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelLarge,
                    color = SlateMuted
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = business.description,
                style = MaterialTheme.typography.bodyLarge,
                color = NavyDeep
            )

            Spacer(Modifier.height(14.dp))
            // Primary Action Row: WhatsApp, Call, Directions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        DeviceActions.openWhatsApp(
                            context,
                            business.whatsapp,
                            "Hola ${business.name}, los encontré en Primogénita Cumaná."
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("business_whatsapp_button")
                ) {
                    Icon(Icons.Rounded.Chat, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("WhatsApp", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { DeviceActions.dialPhone(context, business.phone) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Call, null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Llamar", maxLines = 1)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    DeviceActions.openExternalMap(context, business.lat, business.lng, business.name)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("business_directions_button")
            ) {
                Icon(Icons.Rounded.Directions, null, tint = NavyDeep, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Cómo llegar", color = NavyDeep)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenDirectChat,
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Forum, null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Mensaje interno", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onReportBusiness,
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Flag, contentDescription = "Reportar comercio", tint = SlateMuted, modifier = Modifier.size(17.dp))
                }
            }

            Spacer(Modifier.height(16.dp))
            // Info box: Address & Schedule
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SeaMist)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.LocationOn, null, tint = CoralSunset, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(business.address, style = MaterialTheme.typography.bodyMedium, color = NavyDeep)
                }
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Schedule, null, tint = NavyDeep, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(business.weeklyHours, style = MaterialTheme.typography.bodyMedium, color = NavyDeep)
                }
                Text("Métodos de pago", style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                PaymentChipRow(business.paymentMethods, maxItems = 6)

                if (business.pagoMovilData.isNotBlank()) {
                    val parts = business.pagoMovilData.split("|")
                    if (parts.size == 3) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ChickYellowSoft)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Pago Móvil", style = MaterialTheme.typography.labelSmall, color = NavyDeep, fontWeight = FontWeight.Bold)
                                Text("${parts[0]} · ${parts[1]} · ${parts[2]}", style = MaterialTheme.typography.bodySmall, color = NavyDeep)
                            }
                            IconButton(
                                onClick = {
                                    onCopyPagoMovil("${parts[0]} ${parts[1]} ${parts[2]}")
                                },
                                modifier = Modifier.testTag("copy_pago_movil_button")
                            ) {
                                Icon(Icons.Rounded.ContentCopy, stringResource(R.string.action_copy_pago_movil), tint = NavyDeep)
                            }
                        }
                    }
                }
            }

            // Catalog Preview + Mini Cart (#24)
            val catalogItems = business.catalogPreview.split("||").mapNotNull { entry ->
                val pair = entry.split("::")
                if (pair.size == 2) pair[0] to pair[1] else null
            }
            if (catalogItems.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text("Catálogo y pedido rápido", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                ) {
                    catalogItems.forEachIndexed { index, (item, price) ->
                        val qty = cartQuantities[item] ?: 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item, style = MaterialTheme.typography.bodyMedium, color = NavyDeep)
                                Text(price, style = MaterialTheme.typography.labelLarge, color = CoralSunset)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (qty > 0) {
                                    IconButton(onClick = {
                                        cartQuantities = cartQuantities.toMutableMap().apply {
                                            if (qty <= 1) remove(item) else put(item, qty - 1)
                                        }
                                    }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Quitar $item", tint = NavyDeep)
                                    }
                                    Text("$qty", style = MaterialTheme.typography.labelLarge, color = NavyDeep, fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = {
                                    cartQuantities = cartQuantities.toMutableMap().apply { put(item, qty + 1) }
                                }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Agregar $item", tint = OpenGreen)
                                }
                            }
                        }
                        if (index < catalogItems.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
                val totalCartCount = cartQuantities.values.sum()
                if (totalCartCount > 0) {
                    val orderSummary = buildString {
                        append("Pedido para ${business.name}:\n")
                        cartQuantities.forEach { (prod, q) ->
                            val unit = catalogItems.firstOrNull { it.first == prod }?.second ?: ""
                            append("• $q x $prod ($unit)\n")
                        }
                    }.trim()
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { DeviceActions.openWhatsApp(context, business.whatsapp, orderSummary) },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pedir ($totalCartCount)", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onSendOrderInChat(orderSummary) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Al chat", maxLines = 1)
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            // #25 Store QR Verification Card
            OutlinedButton(
                onClick = { showQrCard = !showQrCard },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("business_qr_toggle")
            ) {
                Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (showQrCard) "Ocultar QR del local" else "Ver QR para verificar comercio", color = NavyDeep)
            }
            if (showQrCard) {
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    BusinessQrCodeView(businessId = business.id, businessName = business.name)
                }
            }

            Spacer(Modifier.height(14.dp))
            // #26 Appointment / Service Slot Booking
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SeaMist)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(18.dp))
                    Text("Reservar cita o turno", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Hoy 10:00 AM", "Hoy 3:00 PM", "Mañana 9:00 AM", "Mañana 2:00 PM").forEach { slot ->
                        CategoryHeaderChip(slot, bookingSlot == slot, { bookingSlot = slot }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                    }
                }
                OutlinedTextField(value = bookingService, onValueChange = { bookingService = it }, label = { Text("Servicio / motivo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bookingNote, onValueChange = { bookingNote = it }, label = { Text("Teléfono o nota") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = { onCreateServiceBooking(bookingService, bookingSlot, bookingNote) },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("business_book_slot_button")
                ) {
                    Text("Solicitar turno · $bookingSlot")
                }
                val myBizBookings = serviceBookings.filter { it.businessId == business.id }
                myBizBookings.take(2).forEach { bk ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(OpenGreenSoft)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${bk.serviceName} · ${bk.dateSlot}", style = MaterialTheme.typography.labelSmall, color = NavyDeep)
                        StatusPill(bk.status, PureWhite, OpenGreen)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            BusinessPromosSection(
                promos = promos,
                canAddPromo = canEdit || isSignedIn,
                currentUserId = currentUserId,
                onPublishPromo = onPublishPromo,
                onDeletePromo = onDeletePromo
            )

            Spacer(Modifier.height(18.dp))
            Text("Reseñas", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
            Spacer(Modifier.height(8.dp))

            if (isSignedIn) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NavySoft)
                        .padding(14.dp)
                ) {
                    Text("Deja tu calificación", style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                    Row {
                        for (star in 1..5) {
                            IconButton(onClick = { reviewStars = star }) {
                                Icon(
                                    imageVector = if (star <= reviewStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "$star estrellas",
                                    tint = if (star <= reviewStars) ChickYellow else SlateMuted,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = reviewComment,
                        onValueChange = { reviewComment = it },
                        placeholder = { Text("¿Qué tal la atención y disponibilidad?") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (reviewComment.trim().length >= 3) {
                                onSubmitReview(reviewStars, reviewComment)
                                reviewComment = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                        modifier = Modifier.align(Alignment.End).height(48.dp)
                    ) {
                        Text("Publicar reseña")
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SeaMist)
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Inicia sesión para opinar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted
                    )
                    Spacer(Modifier.height(8.dp))
                    GoogleSignInButton(
                        onAuthSuccess = onAuthSuccess,
                        onAuthError = onAuthError,
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            if (reviews.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                reviews.forEach { r ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(r.authorName, style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                                Text("★ ${r.rating}", style = MaterialTheme.typography.labelLarge, color = CoralSunset)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(r.comment, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                        }
                    }
                }
            }
        }
    }
}
