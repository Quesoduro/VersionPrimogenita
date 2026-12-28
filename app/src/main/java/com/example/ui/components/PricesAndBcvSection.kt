package com.example.ui.components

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudPriceReport
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.OpenGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateMuted
import com.example.util.AppPreferences
import com.example.util.CUMANA_SECTORS
import com.example.util.CurrencyHelper
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PricesAndBcvSection(
    usdRate: Double,
    eurRate: Double,
    bcvLabel: String,
    isRefreshingBcv: Boolean,
    prices: List<CloudPriceReport>,
    currentUserId: String?,
    onRefreshBcv: () -> Unit,
    onManualBcv: (Double, Double) -> Unit,
    onPublishPrice: (String, String, String, String, Double, String) -> Unit,
    onDeletePrice: (String) -> Unit,
    onReportPrice: (CloudPriceReport) -> Unit
) {
    val appLanguage by AppPreferences.appLanguage.collectAsStateWithLifecycle()
    var categoryFilter by remember { mutableStateOf("TODOS") }
    var showManualDialog by remember { mutableStateOf(false) }
    var showAddForm by remember { mutableStateOf(false) }

    var manualUsdText by remember(usdRate) { mutableStateOf(String.format("%.2f", usdRate)) }
    var manualEurText by remember(eurRate) { mutableStateOf(String.format("%.2f", eurRate)) }

    var newCategory by remember { mutableStateOf("ABASTOS") }
    var productName by remember { mutableStateOf("") }
    var storeName by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf("Centro") }
    var priceUsdText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val filtered = remember(prices, categoryFilter) {
        if (categoryFilter == "TODOS") prices else prices.filter { it.category == categoryFilter }
    }
    val lowestByProduct = remember(filtered) {
        filtered.groupBy { it.productName.trim().lowercase() }
            .mapValues { (_, items) -> items.minOfOrNull { it.priceUsd } ?: 0.0 }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // BCV Official Rate Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(NavyDeep)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Tasa BCV en vivo", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    Text(bcvLabel, style = MaterialTheme.typography.labelSmall, color = ChickYellow)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { showManualDialog = !showManualDialog }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Editar tasa manual", tint = ChickYellow)
                    }
                    IconButton(onClick = onRefreshBcv, enabled = !isRefreshingBcv) {
                        if (isRefreshingBcv) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = ChickYellow,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Actualizar BCV", tint = PureWhite)
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PureWhite.copy(alpha = 0.12f))
                        .padding(10.dp)
                ) {
                    Text("USD Oficial", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.8f))
                    Text(
                        "Bs. ${String.format("%.2f", usdRate)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = ChickYellow,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PureWhite.copy(alpha = 0.12f))
                        .padding(10.dp)
                ) {
                    Text("EUR Oficial", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.8f))
                    Text(
                        "Bs. ${String.format("%.2f", eurRate)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showManualDialog) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PureWhite)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Ajustar tasa manualmente", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = manualUsdText,
                        onValueChange = { manualUsdText = it },
                        label = { Text("USD → Bs") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = manualEurText,
                        onValueChange = { manualEurText = it },
                        label = { Text("EUR → Bs") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    onClick = {
                        val u = manualUsdText.replace(",", ".").toDoubleOrNull() ?: usdRate
                        val e = manualEurText.replace(",", ".").toDoubleOrNull() ?: eurRate
                        onManualBcv(u, e)
                        showManualDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChickYellow, contentColor = NavyDeep),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Aplicar")
                }
            }
        }

        // Price Comparator Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Comparador de precios", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
            Button(
                onClick = { showAddForm = !showAddForm },
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                modifier = Modifier.testTag("add_price_toggle")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(if (showAddForm) "Cerrar" else "Reportar")
            }
        }

        if (showAddForm) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(PureWhite)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("ABASTOS", "FARMACIA", "GASOLINA", "GENERAL").forEach { cat ->
                        FilterChip(
                            selected = newCategory == cat,
                            onClick = { newCategory = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChickYellow,
                                selectedLabelColor = NavyDeep
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = productName,
                    onValueChange = { productName = it },
                    label = { Text("Producto o servicio (ej. Harina PAN 1kg)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = storeName,
                    onValueChange = { storeName = it },
                    label = { Text("Abasto, farmacia o estación") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CUMANA_SECTORS.forEach { s ->
                        FilterChip(
                            selected = sector == s,
                            onClick = { sector = s },
                            label = { Text(s) }
                        )
                    }
                }
                OutlinedTextField(
                    value = priceUsdText,
                    onValueChange = { priceUsdText = it },
                    label = { Text("Precio ref. en USD") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Nota (ej. Pago Móvil / oferta)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val usd = priceUsdText.replace(",", ".").toDoubleOrNull() ?: 0.0
                        if (productName.isNotBlank() && storeName.isNotBlank() && usd > 0.0) {
                            onPublishPrice(newCategory, productName, storeName, sector, usd, note)
                            productName = ""
                            storeName = ""
                            priceUsdText = ""
                            note = ""
                            showAddForm = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChickYellow, contentColor = NavyDeep),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Publicar")
                }
            }
        }

        // Category Filters
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("TODOS", "ABASTOS", "FARMACIA", "GASOLINA", "GENERAL").forEach { cat ->
                FilterChip(
                    selected = categoryFilter == cat,
                    onClick = { categoryFilter = cat },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NavyDeep,
                        selectedLabelColor = PureWhite
                    )
                )
            }
        }

        PriceTrendChartCard(prices = prices, usdRate = usdRate)

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PureWhite)
                    .padding(16.dp)
            ) {
                Text(
                    "Sin precios reportados.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )
            }
        } else {
            filtered.forEach { item ->
                val isLowest = (lowestByProduct[item.productName.trim().lowercase()] == item.priceUsd) &&
                    filtered.count { it.productName.trim().lowercase() == item.productName.trim().lowercase() } > 1
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PureWhite)
                        .border(
                            width = if (isLowest) 1.5.dp else 1.dp,
                            color = if (isLowest) OpenGreen else NavySoft,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(item.category, NavySoft, NavyDeep)
                            if (isLowest) {
                                StatusPill("Más bajo", OpenGreenSoft, OpenGreen)
                            }
                        }
                        Text(
                            CurrencyHelper.formatUsdWithLanguageCurrency(item.priceUsd, appLanguage, usdRate),
                            style = MaterialTheme.typography.labelLarge,
                            color = OpenGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(item.productName, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                    Text("${item.storeName} · ${item.sector}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    if (item.note.isNotBlank()) {
                        Text(item.note, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Por ${item.authorName}", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                        Row {
                            if (item.authorId == currentUserId) {
                                IconButton(onClick = { onDeletePrice(item.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Eliminar precio", tint = CoralDeep, modifier = Modifier.size(18.dp))
                                }
                            } else {
                                IconButton(onClick = { onReportPrice(item) }) {
                                    Icon(Icons.Rounded.Flag, contentDescription = "Reportar precio", tint = SlateMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
