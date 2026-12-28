package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.cloud.InAppAlertItem
import com.example.data.local.CumanaTourData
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
import com.example.util.AlertNotificationHelper
import com.example.util.CUMANA_SECTORS

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlertsSheet(
    subscribedSectors: List<String>,
    alertTopics: List<String>,
    alertFeed: List<InAppAlertItem>,
    onSaveSubscriptions: (List<String>, List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var hasPerm by remember { mutableStateOf(AlertNotificationHelper.hasNotificationPermission(context)) }
    var selectedSectors by remember(subscribedSectors) { mutableStateOf(subscribedSectors.toSet()) }
    var selectedTopics by remember(alertTopics) { mutableStateOf(alertTopics.toSet()) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPerm = granted
    }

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
                Text(
                    "Alertas por sector",
                    style = MaterialTheme.typography.titleLarge,
                    color = NavyDeep,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = NavyDeep)
                }
            }

            // Notification permission status card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (hasPerm) OpenGreenSoft else ChickYellowSoft)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        if (hasPerm) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = if (hasPerm) OpenGreen else NavyDeep
                    )
                    Text(
                        if (hasPerm) "Notificaciones activas" else "Notificaciones desactivadas",
                        style = MaterialTheme.typography.titleSmall,
                        color = NavyDeep
                    )
                }
                if (!hasPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                        modifier = Modifier.testTag("request_notif_permission_button")
                    ) {
                        Text("Permitir notificaciones")
                    }
                }
            }

            Text("Temas de alerta", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CumanaTourData.ALERT_TOPICS.forEach { topic ->
                    val selected = topic in selectedTopics
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedTopics = if (selected) selectedTopics - topic else selectedTopics + topic
                        },
                        label = { Text(topic) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyDeep,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }

            Text("Sectores que sigues", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CUMANA_SECTORS.forEach { sector ->
                    val selected = sector in selectedSectors
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedSectors = if (selected) selectedSectors - sector else selectedSectors + sector
                        },
                        label = { Text(sector) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChickYellow,
                            selectedLabelColor = NavyDeep
                        )
                    )
                }
            }

            Button(
                onClick = {
                    onSaveSubscriptions(selectedSectors.toList(), selectedTopics.toList())
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_alerts_button")
            ) {
                Text("Guardar")
            }

            HorizontalDivider()

            Text("Avisos recientes", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
            if (alertFeed.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PureWhite)
                        .padding(16.dp)
                ) {
                    Text(
                        "Sin alertas nuevas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted
                    )
                }
            } else {
                alertFeed.forEach { alert ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(PureWhite)
                            .border(1.dp, CoralSoft, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill(alert.topic, CoralSoft, CoralDeep)
                            StatusPill(alert.sector, NavySoft, NavyDeep)
                        }
                        Text(alert.title, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                        Text(alert.body, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
