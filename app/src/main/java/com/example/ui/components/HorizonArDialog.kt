package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.CumanaTourData
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.util.DeviceActions
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class HorizonTarget(
    val name: String,
    val subtitle: String,
    val lat: Double,
    val lng: Double
)

private val SUCRE_HORIZON_TARGETS = CumanaTourData.HISTORIC_STOPS.map {
    HorizonTarget(it.title, it.sector, it.lat, it.lng)
} + listOf(
    HorizonTarget("Isla Larga · Mochima", "Parque Nacional Mochima", 10.3710, -64.3950),
    HorizonTarget("Península de Araya", "Castillo Santiago de Arroyo", 10.5784, -64.2588),
    HorizonTarget("Golfo de Cariaco", "Costa Norte", 10.4950, -64.0800),
    HorizonTarget("Playa San Luis", "Paseo Marítimo", 10.4498, -64.2055)
)

// #38 Horizon AR Camera + Compass Monument Identifier
@Composable
fun HorizonArDialog(
    userLat: Double,
    userLng: Double,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPerm = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPerm) permLauncher.launch(Manifest.permission.CAMERA)
    }

    var headingDeg by remember { mutableFloatStateOf(0f) }

    DisposableEffect(context, view) {
        val sensorMgr = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val displayMgr = context.getSystemService(DisplayManager::class.java)
        val accel = sensorMgr.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sensorMgr.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rotMat = FloatArray(9)
        val remapped = FloatArray(9)
        val orient = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> System.arraycopy(event.values, 0, gravity, 0, 3)
                    Sensor.TYPE_MAGNETIC_FIELD -> System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                }
                if (SensorManager.getRotationMatrix(rotMat, null, gravity, geomagnetic)) {
                    val rot = view.display?.rotation
                        ?: displayMgr?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
                        ?: Surface.ROTATION_0
                    when (rot) {
                        Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(rotMat, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, remapped)
                        Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(rotMat, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, remapped)
                        Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(rotMat, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, remapped)
                        else -> System.arraycopy(rotMat, 0, remapped, 0, 9)
                    }
                    SensorManager.getOrientation(remapped, orient)
                    val deg = ((Math.toDegrees(orient[0].toDouble()) + 360.0) % 360.0).toFloat()
                    headingDeg = deg
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        accel?.let { sensorMgr.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        mag?.let { sensorMgr.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        onDispose { sensorMgr.unregisterListener(listener) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (hasCameraPerm) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                val provider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = surfaceProvider
                                }
                                runCatching {
                                    provider.unbindAll()
                                    provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview)
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = ChickYellow)
                    Text("Activa la cámara para ver monumentos e islas en el horizonte (brújula activa abajo).", color = PureWhite, style = MaterialTheme.typography.bodyMedium)
                    Button(
                        onClick = { permLauncher.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(containerColor = ChickYellow, contentColor = NavyDeep),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Permitir cámara")
                    }
                }
            }

            // AR Overlay Markers
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val widthPx = constraints.maxWidth.toFloat()
                val heightPx = constraints.maxHeight.toFloat()
                SUCRE_HORIZON_TARGETS.forEachIndexed { idx, t ->
                    val bearing = computeBearing(userLat, userLng, t.lat, t.lng)
                    val delta = normalizeDelta(bearing - headingDeg)
                    if (abs(delta) <= 45f) {
                        val xRatio = (delta + 45f) / 90f
                        val x = (xRatio * widthPx - 140f).roundToInt()
                        val y = (heightPx * (0.28f + (idx % 4) * 0.12f)).roundToInt()
                        val distKm = DeviceActions.distanceKm(userLat, userLng, t.lat, t.lng)
                        Column(
                            modifier = Modifier
                                .offset { IntOffset(x.coerceIn(16, (widthPx - 280).toInt().coerceAtLeast(16)), y) }
                                .clip(RoundedCornerShape(14.dp))
                                .background(NavyDeep.copy(alpha = 0.84f))
                                .border(1.dp, ChickYellow, RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(t.name, style = MaterialTheme.typography.labelLarge, color = ChickYellow, fontWeight = FontWeight.Bold)
                            Text("${t.subtitle} · ${DeviceActions.formatDistance(distKm)}", style = MaterialTheme.typography.labelSmall, color = PureWhite)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavyDeep.copy(alpha = 0.86f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Explore, contentDescription = null, tint = ChickYellow)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Brújula AR · ${headingDeg.roundToInt()}° ${cardinalLabel(headingDeg)}", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                        Text("Apunta hacia Mochima, Araya o el Centro", style = MaterialTheme.typography.labelSmall, color = ChickYellow)
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("ar_close_button")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar modo AR", tint = PureWhite)
                }
            }
        }
    }
}

private fun computeBearing(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
    val p1 = Math.toRadians(lat1)
    val p2 = Math.toRadians(lat2)
    val dl = Math.toRadians(lon2 - lon1)
    val y = sin(dl) * cos(p2)
    val x = cos(p1) * sin(p2) - sin(p1) * cos(p2) * cos(dl)
    return ((Math.toDegrees(atan2(y, x)) + 360.0) % 360.0).toFloat()
}

private fun normalizeDelta(angle: Float): Float {
    var d = (angle + 540f) % 360f - 180f
    if (d < -180f) d += 360f
    return d
}

private fun cardinalLabel(deg: Float): String = when {
    deg < 22.5f || deg >= 337.5f -> "N"
    deg < 67.5f -> "NE"
    deg < 112.5f -> "E"
    deg < 157.5f -> "SE"
    deg < 202.5f -> "S"
    deg < 247.5f -> "SO"
    deg < 292.5f -> "O"
    else -> "NO"
}
