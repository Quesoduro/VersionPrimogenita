package com.example.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.osmdroid.tileprovider.cachemanager.CacheManager
import org.osmdroid.util.BoundingBox
import org.osmdroid.views.MapView

data class SucreQuadrant(
    val id: String,
    val title: String,
    val subtitle: String,
    val north: Double,
    val south: Double,
    val east: Double,
    val west: Double,
    val minZoom: Int = 11,
    val maxZoom: Int = 15
)

val SUCRE_OFFLINE_QUADRANTS = listOf(
    SucreQuadrant(
        id = "cumana_centro",
        title = "Cumaná Centro y San Luis",
        subtitle = "Casco histórico, San Antonio, El Peñón y Terminal",
        north = 10.488,
        south = 10.415,
        east = -64.125,
        west = -64.225
    ),
    SucreQuadrant(
        id = "mochima_santa_fe",
        title = "Parque Nacional Mochima y Santa Fe",
        subtitle = "Embarcaderos, Playa Colorada, Arapito y Bahía de Mochima",
        north = 10.440,
        south = 10.230,
        east = -64.260,
        west = -64.480
    ),
    SucreQuadrant(
        id = "araya_peninsula",
        title = "Península de Araya",
        subtitle = "Castillo de Araya, Salinas, Manicuare y embarcadero",
        north = 10.650,
        south = 10.520,
        east = -64.180,
        west = -64.320
    ),
    SucreQuadrant(
        id = "carupano_paria",
        title = "Carúpano y Paria",
        subtitle = "Carúpano, Río Caribe, Playa Medina y Güiria",
        north = 10.750,
        south = 10.550,
        east = -62.950,
        west = -63.360,
        minZoom = 11,
        maxZoom = 14
    )
)

object MapOfflineCacheHelper {
    fun estimateTiles(quadrant: SucreQuadrant, mapView: MapView): Int {
        return runCatching {
            val cm = CacheManager(mapView)
            val box = BoundingBox(quadrant.north, quadrant.east, quadrant.south, quadrant.west)
            cm.possibleTilesInArea(box, quadrant.minZoom, quadrant.maxZoom)
        }.getOrDefault(120)
    }

    suspend fun downloadQuadrant(
        quadrant: SucreQuadrant,
        mapView: MapView,
        onProgress: (Int, Int) -> Unit
    ): Result<Int> = withContext(Dispatchers.Main) {
        runCatching {
            val cm = CacheManager(mapView)
            val box = BoundingBox(quadrant.north, quadrant.east, quadrant.south, quadrant.west)
            val total = cm.possibleTilesInArea(box, quadrant.minZoom, quadrant.maxZoom).coerceAtMost(800)
            var resultCount = total
            val callback = object : CacheManager.CacheManagerCallback {
                override fun onTaskComplete() {
                    onProgress(total, total)
                }

                override fun updateProgress(progress: Int, currentZoomLevel: Int, zoomMin: Int, zoomMax: Int) {
                    onProgress(progress.coerceAtMost(total), total)
                }

                override fun downloadStarted() {
                    onProgress(0, total)
                }

                override fun setPossibleTilesInArea(totalTiles: Int) {
                    resultCount = totalTiles
                }

                override fun onTaskFailed(errors: Int) {
                    // Partial cache still usable offline
                }
            }
            cm.downloadAreaAsync(mapView.context, box, quadrant.minZoom, quadrant.maxZoom, callback)
            resultCount
        }
    }
}
