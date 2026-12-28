package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.cloud.CloudJobOffer
import com.example.data.cloud.CloudPublicProfile
import com.example.data.local.CumanaSeedData
import com.example.data.local.JobEntity
import com.example.data.local.UserProfileEntity
import com.example.ui.components.CategoryHeaderChip
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatar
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
import com.example.util.DeviceActions
import com.example.util.SUCRE_MUNICIPALITIES

private val JOB_SECTORS = listOf(
    "Comercio",
    "Salud",
    "Tecnología",
    "Oficios",
    "Turismo",
    "Educación",
    "Logística",
    "Gastronomía",
    "Otro"
)

private val JOB_MODALITIES = listOf(
    "Presencial",
    "Medio tiempo",
    "Por turnos",
    "Remoto",
    "Por proyecto"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsScreen(
    jobs: List<JobEntity>,
    jobOffers: List<CloudJobOffer> = emptyList(),
    publicProfiles: Map<String, CloudPublicProfile> = emptyMap(),
    profile: UserProfileEntity,
    currentUserId: String? = null,
    isModerator: Boolean = false,
    isRefreshingJobs: Boolean,
    isPublishingOffer: Boolean = false,
    onRefreshJobs: (String) -> Unit,
    onApplyQuick: (JobEntity) -> Unit,
    onOpenProfileCv: () -> Unit,
    onPublishJobOffer: (
        title: String,
        company: String,
        sector: String,
        municipality: String,
        modality: String,
        salaryRef: String,
        description: String,
        requirements: String,
        whatsapp: String?
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onToggleJobOfferStatus: (CloudJobOffer) -> Unit = {},
    onDeleteJobOffer: (String) -> Unit = {},
    onChatEmployer: (CloudJobOffer) -> Unit = {},
    onOpenPublicProfile: (String) -> Unit = {},
    onReportJobOffer: (CloudJobOffer) -> Unit = {}
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var selectedSector by remember { mutableStateOf("Todos") }
    var searchQuery by remember { mutableStateOf("") }
    var showComposer by remember { mutableStateOf(false) }
    var pendingDeleteOffer by remember { mutableStateOf<CloudJobOffer?>(null) }

    val portals = remember { CumanaSeedData.jobPortals() }

    val filteredOffers = remember(jobOffers, selectedSector, searchQuery) {
        val q = searchQuery.trim().lowercase()
        jobOffers.filter { offer ->
            val matchFilter = when (selectedSector) {
                "Todos", "Empleadores" -> true
                "Portales web" -> false
                else -> offer.sector.equals(selectedSector, ignoreCase = true)
            }
            val matchQuery = q.isEmpty() ||
                offer.title.lowercase().contains(q) ||
                offer.company.lowercase().contains(q) ||
                offer.municipality.lowercase().contains(q) ||
                offer.description.lowercase().contains(q) ||
                offer.requirements.lowercase().contains(q)
            matchFilter && matchQuery
        }
    }

    val filtered = remember(jobs, selectedSector, searchQuery) {
        val q = searchQuery.trim().lowercase()
        jobs.filter { job ->
            val matchFilter = when (selectedSector) {
                "Todos" -> true
                "Empleadores" -> false
                "Portales web" -> job.isWebListing
                else -> job.sector.equals(selectedSector, ignoreCase = true)
            }
            val matchQuery = q.isEmpty() ||
                job.title.lowercase().contains(q) ||
                job.company.lowercase().contains(q) ||
                job.neighborhood.lowercase().contains(q) ||
                job.description.lowercase().contains(q)
            matchFilter && matchQuery
        }
    }

    val runJobSearch = {
        keyboardController?.hide()
        onRefreshJobs(searchQuery.trim())
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(NavyDeep)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Badge, null, tint = ChickYellow, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenProfileCv)
                    ) {
                        Text("Empleos en Sucre", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        Text(
                            text = if (profile.trade.isNotBlank()) "Tu perfil: ${profile.trade}" else "Toca para completar tu CV rápido",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChickYellow
                        )
                    }
                    IconButton(onClick = { onRefreshJobs(searchQuery.trim()) }) {
                        if (isRefreshingJobs) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = ChickYellow)
                        } else {
                            Icon(Icons.Rounded.Refresh, "Actualizar vacantes reales", tint = ChickYellow)
                        }
                    }
                }
                Button(
                    onClick = { showComposer = true },
                    colors = ButtonDefaults.buttonColors(containerColor = ChickYellow, contentColor = NavyDeep),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("jobs_open_composer_button")
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("¿Buscas empleados? Publicar oferta laboral", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Direct verified Job Portals bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Portales web",
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onBackground
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    portals.forEach { (portalName, portalUrl) ->
                        val isPrimary = portalName == "Computrabajo"
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isPrimary) CoralSunset else cs.surface)
                                .border(
                                    width = 1.dp,
                                    color = if (isPrimary) CoralSunset else cs.outline,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(portalUrl)))
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("job_portal_${portalName.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Rounded.OpenInBrowser,
                                contentDescription = "Abrir $portalName",
                                tint = if (isPrimary) PureWhite else cs.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = portalName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isPrimary) PureWhite else cs.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Live Job Role Search Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar puesto, empresa o ciudad...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = cs.primary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                searchQuery = ""
                                onRefreshJobs("")
                            }) {
                                Icon(Icons.Rounded.Clear, stringResource(R.string.cd_clear_search), tint = cs.onSurfaceVariant)
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { runJobSearch() }),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = cs.surface,
                        unfocusedContainerColor = cs.surface,
                        focusedBorderColor = cs.primary,
                        unfocusedBorderColor = cs.outline
                    ),
                    modifier = Modifier.weight(1f).testTag("jobs_search_input")
                )
                Button(
                    onClick = { runJobSearch() },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = ChickYellow),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(52.dp).testTag("jobs_search_button")
                ) {
                    Text("Buscar")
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
                (listOf("Todos", "Empleadores", "Portales web") + JOB_SECTORS).forEach { sec ->
                    CategoryHeaderChip(
                        label = sec,
                        selected = selectedSector == sec,
                        onClick = { selectedSector = sec },
                        accentSelected = when (sec) {
                            "Portales web" -> CoralSunset
                            "Empleadores" -> OpenGreen
                            else -> ChickYellow
                        },
                        contentSelected = if (sec == "Portales web" || sec == "Empleadores") PureWhite else NavyDeep,
                        testTag = "jobs_filter_${sec.lowercase()}"
                    )
                }
            }
        }

        // Cloud Employer Job Offers Section
        if (filteredOffers.isNotEmpty()) {
            item {
                Text(
                    text = "Ofertas de empleadores (${filteredOffers.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }
            items(filteredOffers, key = { "offer_${it.id}" }) { offer ->
                val isOwner = currentUserId != null && offer.authorUid == currentUserId
                val isClosed = offer.status == "CERRADA"
                val authorProf = publicProfiles[offer.authorUid]
                val displayAuthor = authorProf?.displayName?.ifBlank { null } ?: offer.authorName
                val avatarUrl = authorProf?.photoDataUrl ?: offer.authorPhotoDataUrl

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cs.surface)
                        .border(
                            width = if (!isClosed) 1.5.dp else 1.dp,
                            color = if (!isClosed) OpenGreen.copy(alpha = 0.55f) else cs.outline,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = if (isClosed) "Cerrada" else "Vacante activa",
                                backgroundColor = when {
                                    isClosed -> cs.surfaceVariant
                                    isDark -> NightGreenSoft
                                    else -> OpenGreenSoft
                                },
                                contentColor = when {
                                    isClosed -> cs.onSurfaceVariant
                                    isDark -> Color(0xFF8BE2C3)
                                    else -> OpenGreen
                                }
                            )
                            StatusPill(
                                text = offer.sector,
                                backgroundColor = if (isDark) NightYellowSoft else ChickYellowSoft,
                                contentColor = if (isDark) ChickYellow else NavyDeep
                            )
                        }
                        Text(
                            text = offer.salaryRef.ifBlank { "A convenir" },
                            style = MaterialTheme.typography.titleSmall,
                            color = CoralSunset,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = offer.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onSurface
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Business, null, tint = cs.primary, modifier = Modifier.size(16.dp))
                        Text(
                            text = "${offer.company} · ${offer.municipality} · ${offer.modality}",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = offer.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurface
                    )

                    if (offer.requirements.isNotBlank()) {
                        Text(
                            text = "Requisitos: ${offer.requirements}",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }

                    // Employer identity row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.surfaceVariant.copy(alpha = 0.45f))
                            .clickable { onOpenPublicProfile(offer.authorUid) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UserAvatar(
                            name = displayAuthor,
                            photoDataUrl = avatarUrl,
                            size = 28.dp
                        )
                        Text(
                            text = "Publicado por $displayAuthor",
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (!isOwner) {
                            IconButton(
                                onClick = { onReportJobOffer(offer) },
                                modifier = Modifier.testTag("job_offer_report_${offer.id}")
                            ) {
                                Icon(
                                    Icons.Rounded.Flag,
                                    contentDescription = "Reportar oferta",
                                    tint = cs.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isOwner) {
                            OutlinedButton(
                                onClick = { onToggleJobOfferStatus(offer) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("job_offer_toggle_${offer.id}")
                            ) {
                                Text(if (isClosed) "Reabrir vacante" else "Cerrar vacante")
                            }
                            OutlinedButton(
                                onClick = { pendingDeleteOffer = offer },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralDeep),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("job_offer_delete_${offer.id}")
                            ) {
                                Icon(Icons.Rounded.Delete, "Eliminar oferta", tint = CoralDeep, modifier = Modifier.size(18.dp))
                            }
                        } else {
                            Button(
                                onClick = { onChatEmployer(offer) },
                                enabled = !isClosed,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyDeep,
                                    contentColor = PureWhite
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("job_offer_chat_${offer.id}")
                            ) {
                                Icon(Icons.Rounded.Chat, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isClosed) "Vacante cerrada" else "Postular por chat")
                            }
                            if (!offer.whatsapp.isNullOrBlank() && !isClosed) {
                                OutlinedButton(
                                    onClick = {
                                        val cvLine = if (profile.trade.isNotBlank()) "Soy ${profile.displayName} (${profile.trade})." else "Soy ${profile.displayName}."
                                        DeviceActions.openWhatsApp(
                                            context,
                                            offer.whatsapp,
                                            "Hola, me postulo a '${offer.title}' en ${offer.company}. $cvLine ${profile.bio}"
                                        )
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("job_offer_wa_${offer.id}")
                                ) {
                                    Icon(Icons.Rounded.Chat, "WhatsApp", tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("WhatsApp", color = WhatsAppGreen)
                                }
                            }
                            if (isModerator) {
                                IconButton(
                                    onClick = { pendingDeleteOffer = offer },
                                    modifier = Modifier.testTag("job_offer_mod_delete_${offer.id}")
                                ) {
                                    Icon(Icons.Rounded.Delete, "Eliminar oferta (moderador)", tint = CoralDeep)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (filteredOffers.isEmpty() && filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.WorkOutline,
                    title = "Sin vacantes con ese filtro",
                    subtitle = "Prueba otro sector o publica una oferta para buscar empleados en Sucre."
                )
            }
        } else if (filtered.isNotEmpty()) {
            if (filteredOffers.isNotEmpty()) {
                item {
                    Text(
                        text = "Directorio y portales (${filtered.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            items(filtered, key = { it.id }) { job ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cs.surface)
                        .border(
                            width = if (job.featured) 1.5.dp else 1.dp,
                            color = if (job.featured) ChickYellow else cs.outline,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                text = job.sourcePortal.ifBlank { "Local" },
                                backgroundColor = when {
                                    job.isWebListing && isDark -> NightGreenSoft
                                    job.isWebListing -> Color(0xFFE3F7F0)
                                    else -> NavySoft
                                },
                                contentColor = when {
                                    job.isWebListing && isDark -> Color(0xFF8BE2C3)
                                    job.isWebListing -> Color(0xFF138A63)
                                    else -> NavyDeep
                                }
                            )
                            StatusPill(
                                text = job.sector,
                                backgroundColor = if (isDark) NightYellowSoft else ChickYellowSoft,
                                contentColor = if (isDark) ChickYellow else NavyDeep
                            )
                        }
                        Text(
                            text = if (job.isWebListing) job.publishedLabel else job.salaryRef,
                            style = MaterialTheme.typography.titleSmall,
                            color = CoralSunset
                        )
                    }
                    Text(job.title, style = MaterialTheme.typography.titleLarge, color = cs.onSurface)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${job.company} · ${job.neighborhood} · ${job.modality}",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    Text(job.description, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
                    Text(job.requirements, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (job.isWebListing && job.applyUrl.startsWith("http")) {
                            Button(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(job.applyUrl)))
                                    }
                                    onApplyQuick(job)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("open_web_job_${job.id}")
                            ) {
                                Icon(Icons.Rounded.OpenInBrowser, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Ver oferta en ${job.sourcePortal}")
                            }
                        } else {
                            Button(
                                onClick = { onApplyQuick(job) },
                                enabled = !job.applied,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (job.applied) {
                                        if (isDark) NightGreenSoft else OpenGreenSoft
                                    } else {
                                        NavyDeep
                                    },
                                    contentColor = if (job.applied) {
                                        if (isDark) Color(0xFF8BE2C3) else OpenGreen
                                    } else {
                                        PureWhite
                                    },
                                    disabledContainerColor = if (isDark) NightGreenSoft else OpenGreenSoft,
                                    disabledContentColor = if (isDark) Color(0xFF8BE2C3) else OpenGreen
                                ),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .testTag("apply_job_${job.id}")
                            ) {
                                if (job.applied) {
                                    Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Postulado")
                                } else {
                                    Text("Postular")
                                }
                            }
                            if (job.whatsapp.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        val cvLine = if (profile.trade.isNotBlank()) "Soy ${profile.displayName} (${profile.trade})." else "Soy ${profile.displayName}."
                                        DeviceActions.openWhatsApp(
                                            context,
                                            job.whatsapp,
                                            "Hola, me postulo a '${job.title}' en ${job.company}. $cvLine ${profile.bio}"
                                        )
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Chat, "Contactar por WhatsApp", tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showComposer) {
        JobOfferComposerSheet(
            initialCompany = profile.trade,
            initialWhatsapp = profile.phone,
            isPublishing = isPublishingOffer,
            onSubmit = { title, company, sector, municipality, modality, salaryRef, description, requirements, wa ->
                onPublishJobOffer(title, company, sector, municipality, modality, salaryRef, description, requirements, wa)
                showComposer = false
            },
            onDismiss = { showComposer = false }
        )
    }

    val toDelete = pendingDeleteOffer
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteOffer = null },
            title = { Text("¿Eliminar oferta laboral?") },
            text = { Text("Se borrará la vacante \"${toDelete.title}\" en ${toDelete.company}.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteJobOffer(toDelete.id)
                    pendingDeleteOffer = null
                }) {
                    Text("Eliminar", color = CoralDeep)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteOffer = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JobOfferComposerSheet(
    initialCompany: String,
    initialWhatsapp: String,
    isPublishing: Boolean,
    onSubmit: (
        title: String,
        company: String,
        sector: String,
        municipality: String,
        modality: String,
        salaryRef: String,
        description: String,
        requirements: String,
        whatsapp: String?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var title by remember { mutableStateOf("") }
    var company by remember { mutableStateOf(initialCompany) }
    var sector by remember { mutableStateOf(JOB_SECTORS.first()) }
    var municipality by remember { mutableStateOf(SUCRE_MUNICIPALITIES.first()) }
    var modality by remember { mutableStateOf(JOB_MODALITIES.first()) }
    var salaryRef by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var requirements by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf(initialWhatsapp) }

    val canSubmit = title.trim().length >= 3 &&
        company.trim().length >= 2 &&
        description.trim().length >= 4 &&
        !isPublishing

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Crear oferta laboral", style = MaterialTheme.typography.titleLarge, color = cs.onSurface)
                    Text("Encuentra personal en todo el estado Sucre", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = cs.onSurfaceVariant)
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 100) title = it },
                label = { Text("Puesto o cargo solicitado *") },
                placeholder = { Text("Ej. Cajero(a), Barista, Técnico electricista") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("job_offer_title_input")
            )

            OutlinedTextField(
                value = company,
                onValueChange = { if (it.length <= 100) company = it },
                label = { Text("Empresa, comercio o empleador *") },
                placeholder = { Text("Ej. Panadería La Primogénita") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("job_offer_company_input")
            )

            Text("Sector", style = MaterialTheme.typography.labelLarge, color = cs.onSurface)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                JOB_SECTORS.forEach { sec ->
                    CategoryHeaderChip(
                        label = sec,
                        selected = sector == sec,
                        onClick = { sector = sec },
                        accentSelected = ChickYellow,
                        contentSelected = NavyDeep
                    )
                }
            }

            Text("Municipio / ciudad (Estado Sucre)", style = MaterialTheme.typography.labelLarge, color = cs.onSurface)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SUCRE_MUNICIPALITIES.forEach { muni ->
                    CategoryHeaderChip(
                        label = muni,
                        selected = municipality == muni,
                        onClick = { municipality = muni },
                        accentSelected = NavyDeep,
                        contentSelected = PureWhite
                    )
                }
            }

            Text("Modalidad", style = MaterialTheme.typography.labelLarge, color = cs.onSurface)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                JOB_MODALITIES.forEach { mod ->
                    CategoryHeaderChip(
                        label = mod,
                        selected = modality == mod,
                        onClick = { modality = mod },
                        accentSelected = CoralSunset,
                        contentSelected = PureWhite
                    )
                }
            }

            OutlinedTextField(
                value = salaryRef,
                onValueChange = { if (it.length <= 60) salaryRef = it },
                label = { Text("Salario o pago referencial") },
                placeholder = { Text("Ej. $180/mes + bono, o A convenir") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("job_offer_salary_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 600) description = it },
                label = { Text("Funciones y horario *") },
                placeholder = { Text("Describe las tareas, horario y zona exacta de trabajo...") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth().testTag("job_offer_desc_input")
            )

            OutlinedTextField(
                value = requirements,
                onValueChange = { if (it.length <= 400) requirements = it },
                label = { Text("Requisitos (opcional)") },
                placeholder = { Text("Ej. Experiencia previa, buena presencia, disponibilidad inmediata") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("job_offer_req_input")
            )

            OutlinedTextField(
                value = whatsapp,
                onValueChange = { if (it.length <= 25) whatsapp = it },
                label = { Text("WhatsApp de contacto (opcional)") },
                placeholder = { Text("58414...") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("job_offer_wa_input")
            )

            Button(
                onClick = {
                    onSubmit(
                        title.trim(),
                        company.trim(),
                        sector,
                        municipality,
                        modality,
                        salaryRef.trim(),
                        description.trim(),
                        requirements.trim(),
                        whatsapp.trim().ifBlank { null }
                    )
                },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = ChickYellow),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("job_offer_submit_button")
            ) {
                if (isPublishing) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ChickYellow)
                    Spacer(Modifier.width(8.dp))
                    Text("Publicando...")
                } else {
                    Text("Publicar oferta laboral", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
