package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.data.cloud.CloudAppRelease
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.PureWhite
import com.example.util.AppUpdateHelper

@Composable
fun AppUpdateDialog(
    release: CloudAppRelease,
    isMandatory: Boolean,
    onInstallUpdate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val hasDownloadUrl = AppUpdateHelper.isSafeHttpsUrl(release.downloadUrl)

    AlertDialog(
        onDismissRequest = {
            if (!isMandatory) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !isMandatory,
            dismissOnClickOutside = !isMandatory
        ),
        containerColor = cs.surface,
        icon = {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = "Actualización disponible",
                tint = if (isMandatory) CoralDeep else NavyDeep,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = if (isMandatory) "Actualización obligatoria" else "Nueva versión disponible",
                style = MaterialTheme.typography.titleLarge,
                color = cs.onSurface,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(NavySoft)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Actual", style = MaterialTheme.typography.labelSmall, color = NavyDeep)
                        Text(
                            "v${AppUpdateHelper.currentVersionName} (${AppUpdateHelper.currentVersionCode})",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyDeep,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isMandatory) CoralSoft else ChickYellowSoft)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            "Nueva",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isMandatory) CoralDeep else NavyDeep
                        )
                        Text(
                            "v${release.latestVersionName} (${release.latestVersionCode})",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isMandatory) CoralDeep else NavyDeep,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (release.releaseNotes.isNotBlank()) {
                    Text(
                        text = "Novedades:",
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurface
                    )
                    Text(
                        text = release.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "Mejoras y correcciones disponibles.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
                if (!hasDownloadUrl) {
                    Text(
                        text = "Enlace aún no disponible.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoralDeep
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onInstallUpdate(release.downloadUrl) },
                enabled = hasDownloadUrl,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isMandatory) CoralDeep else NavyDeep,
                    contentColor = PureWhite
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("install_update_button")
            ) {
                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Actualizar ahora")
            }
        },
        dismissButton = {
            if (!isMandatory) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("dismiss_update_button")
                ) {
                    Text("Más tarde")
                }
            }
        }
    )
}
