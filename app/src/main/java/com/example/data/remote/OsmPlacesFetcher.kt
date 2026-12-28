package com.example.data.remote

import com.example.data.local.BusinessEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Free, API-key-free OpenStreetMap (Overpass) & Wikimedia Commons fetcher.
 * Strictly filters Wikimedia place photos to avoid filenames depicting people/portraits.
 */
object OsmPlacesFetcher {

    private val PEOPLE_TOKENS = listOf(
        "person", "people", "man", "woman", "boy", "girl", "child", "crowd",
        "selfie", "portrait", "grupo", "personas", "gente", "alcalde", "presidente",
        "turista", "tourist", "wedding", "boda", "marcha", "protest", "desfile"
    )

    suspend fun fetchLiveCumanaPois(limit: Int = 120): Result<List<BusinessEntity>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val query = """
                    [out:json][timeout:15];
                    (
                      node["amenity"~"restaurant|cafe|pharmacy|bank|hospital|clinic|school|marketplace|fuel"](10.41,-64.23,10.49,-64.11);
                      node["tourism"~"attraction|museum|hotel|viewpoint|beach"](10.34,-64.38,10.59,-64.11);
                      node["shop"~"supermarket|mall|bakery|hardware|car_parts"](10.41,-64.23,10.49,-64.11);
                    );
                    out body $limit;
                """.trimIndent()
                val encoded = URLEncoder.encode(query, "UTF-8")
                val conn = (URL("https://overpass-api.de/api/interpreter?data=$encoded").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 12_000
                    setRequestProperty("User-Agent", "PrimogenitaCumana/0.1 (android)")
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()
                val json = JSONObject(body)
                val elements = json.optJSONArray("elements") ?: return@runCatching emptyList()
                val out = mutableListOf<BusinessEntity>()
                for (i in 0 until elements.length()) {
                    val el = elements.optJSONObject(i) ?: continue
                    val tags = el.optJSONObject("tags") ?: continue
                    val name = tags.optString("name").trim()
                    if (name.length < 3) continue
                    val lat = el.optDouble("lat", Double.NaN)
                    val lng = el.optDouble("lon", Double.NaN)
                    if (lat.isNaN() || lng.isNaN()) continue
                    val cat = mapOsmCategory(tags)
                    val sector = tags.optString("addr:suburb").ifBlank {
                        tags.optString("addr:neighbourhood").ifBlank { "Cumaná" }
                    }
                    val addr = tags.optString("addr:street").ifBlank { "$sector, Cumaná" }
                    out += BusinessEntity(
                        id = "osm_live_${el.optLong("id")}",
                        name = name,
                        category = cat,
                        sector = sector,
                        address = addr,
                        lat = lat,
                        lng = lng,
                        hoursSummary = tags.optString("opening_hours").ifBlank { "Consultar horario local" },
                        weeklyHours = tags.optString("opening_hours").ifBlank { "Consultar horario." },
                        openNow = true,
                        onDuty = tags.optString("opening_hours").contains("24/7"),
                        whatsapp = "",
                        phone = tags.optString("phone").ifBlank { tags.optString("contact:phone") },
                        paymentMethods = "Pago Móvil,Punto,Efectivo",
                        pagoMovilData = "",
                        catalogPreview = tags.optString("cuisine").takeIf { it.isNotBlank() }?.let { "Especialidad::$it" } ?: "",
                        description = "Cumaná, Sucre.",
                        rating = 4.4f,
                        reviewCount = 0,
                        featured = false,
                        favorite = false,
                        imageKey = when (cat) {
                            "TURISMO" -> "historic"
                            "PLAYA" -> "beach"
                            else -> ""
                        }
                    )
                }
                out
            }
        }

    /**
     * Looks up a Wikimedia Commons place thumbnail strictly filtering out files
     * whose titles indicate people/portraits.
     */
    suspend fun fetchNonPeoplePlacePhoto(placeQuery: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode("$placeQuery Cumana Venezuela", "UTF-8")
            val apiUrl = "https://commons.wikimedia.org/w/api.php?action=query&format=json&generator=search" +
                "&gsrnamespace=6&gsrlimit=6&gsrsearch=$encoded&prop=imageinfo&iiprop=url&iiurlwidth=720"
            val conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("User-Agent", "PrimogenitaCumana/0.1 (android)")
            }
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val pages = JSONObject(text).optJSONObject("query")?.optJSONObject("pages") ?: return@runCatching null
            val keys = pages.keys()
            while (keys.hasNext()) {
                val p = pages.optJSONObject(keys.next()) ?: continue
                val title = p.optString("title").lowercase()
                if (PEOPLE_TOKENS.any { title.contains(it) }) continue
                if (!title.endsWith(".jpg") && !title.endsWith(".jpeg") && !title.endsWith(".png")) continue
                val info = p.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
                val thumb = info.optString("thumburl").ifBlank { info.optString("url") }
                if (thumb.startsWith("https://")) return@runCatching thumb
            }
            null
        }.getOrNull()
    }

    private fun mapOsmCategory(tags: JSONObject): String {
        val amenity = tags.optString("amenity")
        val tourism = tags.optString("tourism")
        val shop = tags.optString("shop")
        return when {
            amenity in listOf("restaurant", "cafe", "fast_food", "marketplace") -> "COMIDA"
            amenity == "pharmacy" -> "FARMACIA"
            amenity == "bank" -> "BANCO"
            amenity in listOf("hospital", "clinic", "school", "fuel") -> "SERVICIOS"
            tourism == "beach" -> "PLAYA"
            tourism in listOf("attraction", "museum", "hotel", "viewpoint") -> "TURISMO"
            shop == "car_parts" -> "REPUESTOS"
            shop.isNotBlank() -> "TIENDA"
            else -> "SERVICIOS"
        }
    }
}
