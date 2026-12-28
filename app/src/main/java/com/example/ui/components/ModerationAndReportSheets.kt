package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import com.example.data.cloud.CloudAppRelease
import com.example.data.cloud.CloudModerationReport
import com.example.data.cloud.CloudVerificationRequest
import com.example.data.local.BusinessEntity
import com.example.ui.state.ReportDialogTarget
import com.example.util.AppUpdateHelper
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.OpenGreen
import com.example.ui.theme.OpenGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SeaMist
import com.example.ui.theme.SlateMuted

@Composable
fun VerifiedBusinessBadge(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(NavyDeep)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(Icons.Rounded.Verified, contentDescription = "Negocio verificado", tint = ChickYellow, modifier = Modifier.size(14.dp))
        Text("Verificado", style = MaterialTheme.typography.labelSmall, color = PureWhite, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ContributorBadge(score: Int, modifier: Modifier = Modifier) {
    if (score <= 0) return
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(ChickYellowSoft)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(Icons.Rounded.VolunteerActivism, contentDescription = "Vecino colaborador", tint = NavyDeep, modifier = Modifier.size(14.dp))
        Text("Vecino colaborador · $score", style = MaterialTheme.typography.labelSmall, color = NavyDeep, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ReportContentDialog(
    target: ReportDialogTarget,
    onSubmit: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var reason by remember { mutableStateOf("INFO_FALSA") }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text("Reportar contenido", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(target.targetLabel, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "INFO_FALSA" to "Info falsa",
                        "SPAM" to "Spam",
                        "OFENSIVO" to "Ofensivo",
                        "CERRADO_DUPLICADO" to "Cerrado/Dup."
                    ).forEach { (k, label) ->
                        FilterChip(
                            selected = reason == k,
                            onClick = { reason = k },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoralSoft,
                                selectedLabelColor = CoralDeep
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Detalles adicionales (opcional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(reason, details) },
                colors = ButtonDefaults.buttonColors(containerColor = CoralDeep, contentColor = PureWhite)
            ) {
                Text("Enviar reporte")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModerationSheet(
    isModerator: Boolean,
    reports: List<CloudModerationReport>,
    businesses: List<BusinessEntity>,
    verifiedIds: Set<String>,
    verificationRequests: List<CloudVerificationRequest> = emptyList(),
    onResolveReport: (String, String, String) -> Unit,
    onToggleBusinessVerified: (String, Boolean) -> Unit,
    onResolveVerificationRequest: (String, Boolean, String) -> Unit = { _, _, _ -> },
    latestRelease: CloudAppRelease? = null,
    onPublishRelease: (String, Int, Int, String, String, Boolean) -> Unit = { _, _, _, _, _, _ -> },
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var noteDraft by remember { mutableStateOf("") }
    var relVersionName by remember(latestRelease) { mutableStateOf(latestRelease?.latestVersionName?.takeIf { it != "0.1" } ?: "0.2") }
    var relVersionCode by remember(latestRelease) { mutableStateOf((maxOf(latestRelease?.latestVersionCode ?: 0, AppUpdateHelper.currentVersionCode)).coerceAtLeast(2).toString()) }
    var relMinCode by remember(latestRelease) { mutableStateOf((maxOf(latestRelease?.minSupportedVersionCode ?: 0, 2)).toString()) }
    var relUrl by remember(latestRelease) { mutableStateOf(latestRelease?.downloadUrl ?: "") }
    var relNotes by remember(latestRelease) { mutableStateOf(latestRelease?.releaseNotes?.ifBlank { "Reels directos y mejoras." } ?: "Reels directos y mejoras.") }
    var relMandatory by remember(latestRelease) { mutableStateOf(latestRelease?.mandatory ?: true) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SeaMist
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = NavyDeep)
                    Text(
                        if (isModerator) "Panel de moderación" else "Mis reportes",
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = NavyDeep)
                }
            }

            if (reports.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PureWhite)
                        .padding(16.dp)
                ) {
                    Text(
                        if (isModerator) "Sin reportes pendientes." else "Sin reportes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted
                    )
                }
            } else {
                reports.forEach { rep ->
                    val (bg, fg) = when (rep.status) {
                        "RESOLVED" -> OpenGreenSoft to OpenGreen
                        "DISMISSED" -> NavySoft to SlateMuted
                        else -> CoralSoft to CoralDeep
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(PureWhite)
                            .border(1.dp, NavySoft, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatusPill(rep.reason, ChickYellowSoft, NavyDeep)
                            StatusPill(rep.status, bg, fg)
                        }
                        Text(rep.targetLabel, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                        if (rep.details.isNotBlank()) {
                            Text(rep.details, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                        }
                        if (rep.resolutionNote.isNotBlank()) {
                            Text("Resolución: ${rep.resolutionNote}", style = MaterialTheme.typography.labelSmall, color = OpenGreen)
                        }
                        if (isModerator && rep.status == "OPEN") {
                            OutlinedTextField(
                                value = noteDraft,
                                onValueChange = { noteDraft = it },
                                label = { Text("Nota de resolución") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        onResolveReport(rep.id, "RESOLVED", noteDraft.ifBlank { "Atendido" })
                                        noteDraft = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = OpenGreen, contentColor = PureWhite)
                                ) {
                                    Text("Resolver")
                                }
                                OutlinedButton(
                                    onClick = {
                                        onResolveReport(rep.id, "DISMISSED", noteDraft.ifBlank { "Descartado" })
                                        noteDraft = ""
                                    }
                                ) {
                                    Text("Descartar")
                                }
                            }
                        }
                    }
                }
            }

            if (isModerator) {
                if (verificationRequests.isNotEmpty()) {
                    HorizontalDivider()
                    Text("Solicitudes de verificación", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                    verificationRequests.forEach { vr ->
                        val (vBg, vFg) = when (vr.status) {
                            "APPROVED" -> OpenGreenSoft to OpenGreen
                            "REJECTED" -> CoralSoft to CoralDeep
                            else -> ChickYellowSoft to NavyDeep
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(PureWhite)
                                .border(1.dp, NavySoft, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                StatusPill(vr.accountType, NavySoft, NavyDeep)
                                StatusPill(vr.status, vBg, vFg)
                            }
                            Text(vr.businessName, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                            Text("${vr.applicantName} (${vr.applicantEmail}) · Doc: ${vr.documentRef}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                            if (vr.whatsapp.isNotBlank()) {
                                Text("WhatsApp: ${vr.whatsapp}", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                            }
                            if (vr.status == "PENDING") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onResolveVerificationRequest(vr.id, true, "Aprobado por moderación") },
                                        colors = ButtonDefaults.buttonColors(containerColor = OpenGreen, contentColor = PureWhite)
                                    ) {
                                        Text("Aprobar")
                                    }
                                    OutlinedButton(onClick = { onResolveVerificationRequest(vr.id, false, "Documento incompleto") }) {
                                        Text("Rechazar")
                                    }
                                }
                            }
                        }
                    }
                }
                HorizontalDivider()
                Text("Negocios verificados", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                businesses.take(15).forEach { biz ->
                    val isVerified = biz.id in verifiedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PureWhite)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(biz.name, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                            Text(biz.sector, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                        }
                        Switch(
                            checked = isVerified,
                            onCheckedChange = { onToggleBusinessVerified(biz.id, it) }
                        )
                    }
                }

                HorizontalDivider()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PureWhite)
                        .border(1.dp, NavySoft, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = NavyDeep)
                        Column {
                            Text("Publicar actualización", style = MaterialTheme.typography.titleMedium, color = NavyDeep, fontWeight = FontWeight.Bold)
                            Text(
                                "Instalada: v${AppUpdateHelper.currentVersionName} (${AppUpdateHelper.currentVersionCode})" +
                                    (latestRelease?.let { " · Publicada: v${it.latestVersionName} (${it.latestVersionCode})" } ?: ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = relVersionName,
                            onValueChange = { relVersionName = it },
                            label = { Text("Versión") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = relVersionCode,
                            onValueChange = { relVersionCode = it.filter(Char::isDigit) },
                            label = { Text("Build") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                    OutlinedTextField(
                        value = relMinCode,
                        onValueChange = { relMinCode = it.filter(Char::isDigit) },
                        label = { Text("Mínimo") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = relUrl,
                        onValueChange = { relUrl = it },
                        label = { Text("Enlace APK (HTTPS)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = relNotes,
                        onValueChange = { relNotes = it },
                        label = { Text("Novedades") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Obligatoria", style = MaterialTheme.typography.bodySmall, color = NavyDeep)
                        Switch(checked = relMandatory, onCheckedChange = { relMandatory = it })
                    }
                    Button(
                        onClick = {
                            val code = relVersionCode.toIntOrNull() ?: AppUpdateHelper.currentVersionCode
                            val minCode = (relMinCode.toIntOrNull() ?: code).coerceIn(1, code)
                            onPublishRelease(relVersionName, code, minCode, relUrl, relNotes, relMandatory)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("publish_release_button")
                    ) {
                        Text("Publicar actualización")
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
