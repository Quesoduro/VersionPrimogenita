package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Timeline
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudPriceReport
import com.example.data.cloud.CloudShoppingList
import com.example.data.cloud.CloudTradeQuote
import com.example.data.cloud.CloudTradeRequest
import com.example.ui.theme.*
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.OpenGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WhatsAppGreen
import com.example.util.CUMANA_SECTORS
import com.example.util.DeviceActions
import java.util.Locale

// #29 Mixed Change Calculator (USD + Bs Cash + Pago Movil)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MixedChangeCalculatorSheet(
    bcvUsdRate: Double,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var totalUsdText by remember { mutableStateOf("10") }
    var paidUsdCashText by remember { mutableStateOf("5") }
    var paidBsCashText by remember { mutableStateOf("") }
    var paidPagoMovilBsText by remember { mutableStateOf("") }

    val totalUsd = totalUsdText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val totalBs = totalUsd * bcvUsdRate
    val paidUsd = paidUsdCashText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val paidBsCash = paidBsCashText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val paidPm = paidPagoMovilBsText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val totalPaidUsd = paidUsd + ((paidBsCash + paidPm) / bcvUsdRate.coerceAtLeast(1.0))
    val diffUsd = totalPaidUsd - totalUsd
    val diffBs = diffUsd * bcvUsdRate

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Calculate, contentDescription = null, tint = NavyDeep)
                    Text("Calculadora de vuelto mixto", style = MaterialTheme.typography.titleLarge, color = cs.onSurface)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = cs.onSurface)
                }
            }
            Text(
                "Tasa BCV: ${String.format(Locale.US, "%.2f", bcvUsdRate)} Bs/$",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )

            OutlinedTextField(
                value = totalUsdText,
                onValueChange = { totalUsdText = it },
                label = { Text("Total a pagar (USD) · Eq. Bs. ${String.format(Locale.US, "%.2f", totalBs)}") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("mixed_calc_total_usd")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = paidUsdCashText,
                    onValueChange = { paidUsdCashText = it },
                    label = { Text("Efectivo USD") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = paidBsCashText,
                    onValueChange = { paidBsCashText = it },
                    label = { Text("Efectivo Bs.") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = paidPagoMovilBsText,
                onValueChange = { paidPagoMovilBsText = it },
                label = { Text("Pago Móvil / Biopago (Bs.)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            val positive = diffUsd >= -0.005
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (positive) OpenGreenSoft else CoralSoft)
                    .border(1.dp, if (positive) OpenGreen else CoralDeep, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    if (positive) "Vuelto a entregar:" else "Falta por pagar:",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (positive) OpenGreen else CoralDeep,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "$${String.format(Locale.US, "%.2f", kotlin.math.abs(diffUsd))}  ·  Bs. ${String.format(Locale.US, "%.2f", kotlin.math.abs(diffBs))}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (positive) OpenGreen else CoralDeep,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// #22 Historical Price Trend Chart Card
@Composable
fun PriceTrendChartCard(
    prices: List<CloudPriceReport>,
    usdRate: Double
) {
    val cs = MaterialTheme.colorScheme
    val products = remember(prices) {
        prices.map { it.productName.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .take(8)
    }
    if (products.isEmpty()) return

    var selectedProduct by remember(products) { mutableStateOf(products.first()) }
    val series = remember(prices, selectedProduct) {
        prices.filter { it.productName.trim().equals(selectedProduct, ignoreCase = true) && it.priceUsd > 0.0 }
            .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
            .takeLast(10)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PureWhite)
            .border(1.dp, NavySoft, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.Timeline, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(18.dp))
            Text("Histórico de precios", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            products.forEach { prod ->
                CategoryHeaderChip(prod, selectedProduct == prod, { selectedProduct = prod }, accentSelected = ChickYellow, contentSelected = NavyDeep)
            }
        }
        if (series.size >= 2) {
            val minVal = series.minOf { it.priceUsd }
            val maxVal = series.maxOf { it.priceUsd }.let { if (it <= minVal) minVal + 1.0 else it }
            val first = series.first().priceUsd
            val last = series.last().priceUsd
            val deltaPct = ((last - first) / first.coerceAtLeast(0.01)) * 100.0
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .padding(vertical = 4.dp)
            ) {
                val path = Path()
                series.forEachIndexed { idx, p ->
                    val x = (idx.toFloat() / (series.size - 1)) * size.width
                    val norm = ((p.priceUsd - minVal) / (maxVal - minVal)).toFloat().coerceIn(0f, 1f)
                    val y = size.height - (norm * (size.height - 16f) + 8f)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, color = NavyDeep, style = Stroke(width = 5f, cap = StrokeCap.Round))
                series.forEachIndexed { idx, p ->
                    val x = (idx.toFloat() / (series.size - 1)) * size.width
                    val norm = ((p.priceUsd - minVal) / (maxVal - minVal)).toFloat().coerceIn(0f, 1f)
                    val y = size.height - (norm * (size.height - 16f) + 8f)
                    drawCircle(color = CoralSunset, radius = 8f, center = Offset(x, y))
                }
            }
            Text(
                text = "Último: $${String.format(Locale.US, "%.2f", last)} (Bs. ${String.format(Locale.US, "%.2f", last * usdRate)}) · Variación: ${if (deltaPct >= 0) "+" else ""}${String.format(Locale.US, "%.1f", deltaPct)}%",
                style = MaterialTheme.typography.labelSmall,
                color = if (deltaPct > 2) CoralDeep else OpenGreen,
                fontWeight = FontWeight.Bold
            )
        } else {
            val single = series.firstOrNull()
            Text(
                text = if (single != null) {
                    "1 reporte reciente: $${String.format(Locale.US, "%.2f", single.priceUsd)} en ${single.storeName}. Reporta más para ver la curva."
                } else "Sin suficientes puntos históricos.",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )
        }
    }
}

// #23 Shared Shopping Lists Sheet w/ Smart Cheapest Store Matcher
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharedShoppingListSheet(
    lists: List<CloudShoppingList>,
    priceReports: List<CloudPriceReport>,
    onCreateList: (title: String, items: List<String>) -> Unit,
    onToggleItem: (CloudShoppingList, String) -> Unit,
    onJoinByCode: (code: String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("Mercado semanal") }
    var itemsText by remember { mutableStateOf("") }
    var joinCode by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.ShoppingCart, contentDescription = null, tint = NavyDeep)
                    Text("Listas de compras compartidas", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Cerrar") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = joinCode,
                    onValueChange = { joinCode = it },
                    label = { Text("Código compartido (ej. LST-A1B2)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { onJoinByCode(joinCode); joinCode = "" },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                    modifier = Modifier.height(52.dp)
                ) {
                    Text("Unirme")
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cs.surface)
                    .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Nueva lista inteligente", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nombre de la lista") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = itemsText,
                    onValueChange = { itemsText = it },
                    label = { Text("Productos separados por coma (ej. Harina PAN, Arroz, Queso)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val parsed = itemsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        if (parsed.isNotEmpty()) {
                            onCreateList(title.ifBlank { "Mercado" }, parsed)
                            itemsText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Crear lista compartida")
                }
            }

            lists.forEach { list ->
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(list.title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                            Text("Código: ${list.shareCode} · ${list.memberUids.size} persona(s)", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                        }
                        OutlinedButton(onClick = { DeviceActions.copyToClipboard(context, "Lista", list.shareCode) }, modifier = Modifier.height(48.dp)) {
                            Text("Copiar")
                        }
                    }
                    HorizontalDivider()
                    list.items.forEach { item ->
                        val checked = item in list.checkedItems
                        val cheapest = priceReports.filter {
                            it.productName.contains(item, ignoreCase = true) && it.priceUsd > 0.0
                        }.minByOrNull { it.priceUsd }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleItem(list, item) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (checked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                contentDescription = item,
                                tint = if (checked) OpenGreen else cs.onSurfaceVariant
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
                                if (cheapest != null) {
                                    Text(
                                        "Más económico en ${cheapest.storeName}: $${String.format(Locale.US, "%.2f", cheapest.priceUsd)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OpenGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// #27 Trade Repair Quotes Board Sheet
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeQuotesSheet(
    requests: List<CloudTradeRequest>,
    quotes: List<CloudTradeQuote>,
    currentUserId: String?,
    isModerator: Boolean,
    onPublishRequest: (category: String, title: String, sector: String, desc: String) -> Unit,
    onSubmitQuote: (CloudTradeRequest, Double, String, String) -> Unit,
    onDeleteRequest: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var category by remember { mutableStateOf("PLOMERIA") }
    var title by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf("Centro") }
    var desc by remember { mutableStateOf("") }
    var quoteTarget by remember { mutableStateOf<CloudTradeRequest?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Build, contentDescription = null, tint = NavyDeep)
                    Text("Presupuestos para oficios", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Cerrar") }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cs.surface)
                    .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Publicar avería o trabajo para cotizar", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("PLOMERIA", "ELECTRICIDAD", "REFRIGERACION", "HERRERIA", "ALBANILERIA", "MECANICA").forEach { cat ->
                        CategoryHeaderChip(cat, category == cat, { category = cat }, accentSelected = NavyDeep)
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CUMANA_SECTORS.drop(1).forEach { sec ->
                        CategoryHeaderChip(sec, sector == sec, { sector = sec }, accentSelected = ChickYellow, contentSelected = NavyDeep)
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Avería (ej. Fuga en tubería)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Detalles de lo que necesitas") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        onPublishRequest(category, title, sector, desc)
                        title = ""
                        desc = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Solicitar cotizaciones")
                }
            }

            requests.forEach { req ->
                val reqQuotes = quotes.filter { it.requestId == req.id }
                val canDelete = (currentUserId != null && req.authorUid == currentUserId) || isModerator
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
                        StatusPill("${req.category} · ${req.sector}", NavySoft, NavyDeep)
                        StatusPill("${reqQuotes.size} cotiz.", ChickYellowSoft, NavyDeep)
                    }
                    Text(req.title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                    Text(req.description, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    reqQuotes.forEach { q ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(OpenGreenSoft)
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${q.technicianName} · $${String.format(Locale.US, "%.2f", q.estimatedUsd)}", style = MaterialTheme.typography.labelLarge, color = OpenGreen)
                                if (q.note.isNotBlank()) Text(q.note, style = MaterialTheme.typography.bodySmall, color = NavyDeep)
                            }
                            if (q.whatsapp.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { DeviceActions.openWhatsApp(context, q.whatsapp, "Hola ${q.technicianName}, vi tu presupuesto para '${req.title}' en Primogénita.") },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Contactar")
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { quoteTarget = req },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Enviar presupuesto")
                        }
                        if (canDelete) {
                            IconButton(onClick = { onDeleteRequest(req.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = CoralDeep)
                            }
                        }
                    }
                }
            }
        }
    }

    val qTarget = quoteTarget
    if (qTarget != null) {
        var usd by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var wa by remember { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { quoteTarget = null },
            title = { Text("Cotizar: ${qTarget.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = usd, onValueChange = { usd = it }, label = { Text("Costo estimado USD") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = wa, onValueChange = { wa = it }, label = { Text("Tu WhatsApp") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Qué incluye / disponibilidad") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitQuote(qTarget, usd.replace(',', '.').toDoubleOrNull() ?: 0.0, note, wa)
                        quoteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite)
                ) {
                    Text("Enviar")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { quoteTarget = null }) { Text("Cancelar") }
            }
        )
    }
}
