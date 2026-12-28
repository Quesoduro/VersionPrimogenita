package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudServiceHistory
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OpenGreen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class DaySlot(
    val dayKey: String,
    val shortLabel: String,
    val aguaStatus: String?,
    val luzStatus: String?,
    val gasStatus: String?
)

/**
 * Compact 7-day stacked bar chart showing recent Agua / Luz / Gas status for a Cumaná sector.
 */
@Composable
fun ServiceHistoryChart(
    sectorId: String,
    sectorName: String,
    history: List<CloudServiceHistory>,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val noDataColor = if (isDark) Color(0xFF283C54) else Color(0xFFE1E8F0)

    val days = remember(history, sectorId, sectorName) {
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val lblFmt = SimpleDateFormat("EEE", Locale("es", "VE"))
        val relevant = history.filter {
            it.sectorId == sectorId || it.sectorName.equals(sectorName, ignoreCase = true)
        }
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        List(7) {
            val dk = keyFmt.format(cal.time)
            val lbl = lblFmt.format(cal.time).take(2).replaceFirstChar { c -> c.uppercase() }
            val dayItems = relevant.filter { item ->
                item.dayKey == dk || item.createdAt?.toDate()?.let { d -> keyFmt.format(d) == dk } == true
            }
            val slot = DaySlot(
                dayKey = dk,
                shortLabel = lbl,
                aguaStatus = dayItems.lastOrNull { it.serviceType == "AGUA" }?.status,
                luzStatus = dayItems.lastOrNull { it.serviceType == "LUZ" }?.status,
                gasStatus = dayItems.lastOrNull { it.serviceType == "GAS" }?.status
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
            slot
        }
    }

    fun statusColor(status: String?): Color = when (status) {
        "ACTIVO" -> OpenGreen
        "PARCIAL" -> ChickYellow
        "CORTE" -> CoralSunset
        else -> noDataColor
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cs.surfaceVariant)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Últimos 7 días",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                LegendDot(OpenGreen, "Activo")
                LegendDot(ChickYellow, "Parcial")
                LegendDot(CoralSunset, "Corte")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("A", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                Text("L", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                Text("G", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    val gapX = 6.dp.toPx()
                    val gapY = 6.dp.toPx()
                    val colWidth = (size.width - gapX * 6f) / 7f
                    val rowHeight = (size.height - gapY * 2f) / 3f
                    val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                    days.forEachIndexed { idx, slot ->
                        val x = idx * (colWidth + gapX)
                        drawRoundRect(
                            color = statusColor(slot.aguaStatus),
                            topLeft = Offset(x, 0f),
                            size = Size(colWidth, rowHeight),
                            cornerRadius = radius
                        )
                        drawRoundRect(
                            color = statusColor(slot.luzStatus),
                            topLeft = Offset(x, rowHeight + gapY),
                            size = Size(colWidth, rowHeight),
                            cornerRadius = radius
                        )
                        drawRoundRect(
                            color = statusColor(slot.gasStatus),
                            topLeft = Offset(x, (rowHeight + gapY) * 2f),
                            size = Size(colWidth, rowHeight),
                            cornerRadius = radius
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    days.forEach { slot ->
                        Text(
                            text = slot.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
