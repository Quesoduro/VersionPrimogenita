package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Museum
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudJobOffer
import com.example.data.cloud.CloudMarketListing
import com.example.data.cloud.CloudMedicineReport
import com.example.data.cloud.CloudPublicProfile
import com.example.data.local.BusinessEntity
import com.example.data.local.CumanaTourData
import com.example.data.local.NewsEntity
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.OpenGreenSoft
import com.example.util.AppUiStrings
import com.example.util.AudioGuideLanguage
import java.util.Locale

private data class GlobalSearchHit(
    val id: String,
    val group: String, // BIZ | MED | MARKET | JOB | NEWS | TOUR | USER
    val badge: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onSelect: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchSheet(
    businesses: List<BusinessEntity>,
    medicineReports: List<CloudMedicineReport>,
    marketListings: List<CloudMarketListing>,
    jobOffers: List<CloudJobOffer>,
    newsItems: List<NewsEntity>,
    publicProfiles: Map<String, CloudPublicProfile>,
    language: AudioGuideLanguage,
    uiStrings: AppUiStrings,
    onOpenBusiness: (BusinessEntity) -> Unit,
    onOpenMedicineBoard: () -> Unit,
    onOpenMarket: () -> Unit,
    onOpenJobs: () -> Unit,
    onOpenNews: () -> Unit,
    onOpenTourStop: (Int) -> Unit,
    onOpenPublicProfile: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var scopeFilter by remember { mutableStateOf("TODOS") }

    val hits = remember(
        query,
        scopeFilter,
        businesses,
        medicineReports,
        marketListings,
        jobOffers,
        newsItems,
        publicProfiles,
        language
    ) {
        val q = query.trim().lowercase()
        if (q.length < 2) {
            emptyList()
        } else {
            val all = mutableListOf<GlobalSearchHit>()
            businesses.filter {
                it.name.lowercase().contains(q) ||
                    it.sector.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.catalogPreview.lowercase().contains(q)
            }.take(10).forEach { b ->
                all += GlobalSearchHit(
                    id = "biz_${b.id}",
                    group = "BIZ",
                    badge = b.category,
                    title = b.name,
                    subtitle = "${b.sector} · ${b.hoursSummary}",
                    icon = Icons.Rounded.Storefront,
                    onSelect = {
                        onDismiss()
                        onOpenBusiness(b)
                    }
                )
            }
            medicineReports.filter {
                it.medicineName.lowercase().contains(q) ||
                    it.pharmacyName.lowercase().contains(q) ||
                    it.sector.lowercase().contains(q)
            }.take(8).forEach { m ->
                all += GlobalSearchHit(
                    id = "med_${m.id}",
                    group = "MED",
                    badge = "Medicina",
                    title = m.medicineName,
                    subtitle = "${m.pharmacyName} (${m.sector}) · $${String.format(Locale.US, "%.2f", m.priceUsd)} · ${m.stockStatus}",
                    icon = Icons.Rounded.LocalPharmacy,
                    onSelect = {
                        onDismiss()
                        onOpenMedicineBoard()
                    }
                )
            }
            marketListings.filter {
                it.title.lowercase().contains(q) ||
                    it.description.lowercase().contains(q) ||
                    it.zone.lowercase().contains(q)
            }.take(8).forEach { mk ->
                all += GlobalSearchHit(
                    id = "mk_${mk.id}",
                    group = "MARKET",
                    badge = "Mercado",
                    title = mk.title,
                    subtitle = "${mk.zone} · $${String.format(Locale.US, "%.2f", mk.priceUsd)} · ${mk.authorName}",
                    icon = Icons.Rounded.ShoppingBag,
                    onSelect = {
                        onDismiss()
                        onOpenMarket()
                    }
                )
            }
            jobOffers.filter {
                it.title.lowercase().contains(q) ||
                    it.company.lowercase().contains(q) ||
                    it.sector.lowercase().contains(q) ||
                    it.municipality.lowercase().contains(q)
            }.take(8).forEach { j ->
                all += GlobalSearchHit(
                    id = "job_${j.id}",
                    group = "JOB",
                    badge = "Empleo",
                    title = j.title,
                    subtitle = "${j.company} · ${j.municipality} · ${j.salaryRef}",
                    icon = Icons.Rounded.Work,
                    onSelect = {
                        onDismiss()
                        onOpenJobs()
                    }
                )
            }
            newsItems.filter {
                it.title.lowercase().contains(q) ||
                    it.summary.lowercase().contains(q) ||
                    it.source.lowercase().contains(q)
            }.take(6).forEach { n ->
                all += GlobalSearchHit(
                    id = "news_${n.id}",
                    group = "NEWS",
                    badge = "Noticia",
                    title = n.title,
                    subtitle = "${n.source} · ${n.timeLabel}",
                    icon = Icons.Rounded.Newspaper,
                    onSelect = {
                        onDismiss()
                        onOpenNews()
                    }
                )
            }
            CumanaTourData.HISTORIC_STOPS.forEachIndexed { idx, stop ->
                val title = stop.titleFor(language)
                val script = stop.scriptFor(language)
                if (title.lowercase().contains(q) || script.lowercase().contains(q) || stop.sector.lowercase().contains(q)) {
                    all += GlobalSearchHit(
                        id = "tour_${stop.id}",
                        group = "TOUR",
                        badge = "Turismo",
                        title = title,
                        subtitle = "${stop.sector} · ${stop.durationLabel}",
                        icon = Icons.Rounded.Museum,
                        onSelect = {
                            onDismiss()
                            onOpenTourStop(idx)
                        }
                    )
                }
            }
            publicProfiles.values.filter {
                it.displayName.lowercase().contains(q) ||
                    it.occupation.lowercase().contains(q) ||
                    it.bio.lowercase().contains(q)
            }.take(8).forEach { p ->
                all += GlobalSearchHit(
                    id = "usr_${p.uid}",
                    group = "USER",
                    badge = "Persona",
                    title = p.displayName,
                    subtitle = p.occupation.ifBlank { p.bio.ifBlank { "Vecino de Cumaná" } },
                    icon = Icons.Rounded.Person,
                    onSelect = {
                        onDismiss()
                        onOpenPublicProfile(p.uid)
                    }
                )
            }
            if (scopeFilter == "TODOS") all else all.filter { it.group == scopeFilter }
        }
    }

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
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = cs.primary)
                    Text(
                        "Búsqueda global en Primogénita",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = cs.onSurface)
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(uiStrings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "TODOS" to "Todo",
                    "BIZ" to "Comercios",
                    "MED" to "Medicinas",
                    "MARKET" to "Mercado",
                    "JOB" to "Empleos",
                    "TOUR" to "Turismo",
                    "NEWS" to "Noticias",
                    "USER" to "Personas"
                ).forEach { (key, label) ->
                    CategoryHeaderChip(
                        label = label,
                        selected = scopeFilter == key,
                        onClick = { scopeFilter = key },
                        accentSelected = ChickYellow,
                        contentSelected = NavyDeep
                    )
                }
            }

            if (query.trim().length < 2) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surface)
                        .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Encuentra todo en Sucre al instante",
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Busca comercios, farmacias, Mercado, empleos, noticias y vecinos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            } else if (hits.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.Search,
                    title = "Sin coincidencias para \"$query\"",
                    subtitle = "Prueba con otro término (ej. Losartán, Mochima, Castillo, Empanadas o Centro)."
                )
            } else {
                Text(
                    "${hits.size} resultado(s)",
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurfaceVariant
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(hits, key = { it.id }) { hit ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(cs.surface)
                                .border(1.dp, cs.outline, RoundedCornerShape(14.dp))
                                .clickable { hit.onSelect() }
                                .padding(12.dp)
                                .testTag("global_search_hit_${hit.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                hit.icon,
                                contentDescription = hit.badge,
                                tint = NavyDeep,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ChickYellowSoft)
                                    .padding(6.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    hit.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = cs.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    hit.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            StatusPill(
                                text = hit.badge,
                                backgroundColor = if (hit.group == "MED") OpenGreenSoft else NavySoft,
                                contentColor = if (hit.group == "MED") OpenGreen else NavyDeep
                            )
                        }
                    }
                }
            }
        }
    }
}
