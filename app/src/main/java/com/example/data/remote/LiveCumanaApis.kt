package com.example.data.remote

import android.text.Html
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class OsmPlaceResult(
    val osmId: String,
    val name: String,
    val displayAddress: String,
    val category: String,
    val lat: Double,
    val lng: Double
)

data class RssNewsResult(
    val id: String,
    val title: String,
    val summary: String,
    val source: String,
    val linkUrl: String,
    val publishedLabel: String,
    val category: String,
    val urgent: Boolean,
    val videoUrl: String = "",
    val imageUrl: String = ""
)

data class WebJobResult(
    val id: String,
    val title: String,
    val company: String,
    val sourcePortal: String,
    val applyUrl: String,
    val description: String,
    val publishedLabel: String,
    val sector: String
)

data class LiveWeatherResult(
    val tempC: Double,
    val feelsLikeC: Double,
    val humidityPct: Int,
    val windKmh: Double,
    val uvIndex: Double,
    val rainChancePct: Int,
    val maxTempC: Double,
    val minTempC: Double,
    val conditionLabel: String,
    val waveHeightM: Double,
    val seaTempC: Double,
    val seaConditionLabel: String,
    val updatedAtMillis: Long
)

object LiveCumanaApis {

    const val WIKIMEDIA_USER_AGENT = "PrimogenitaCumanaApp/1.3 (Android; https://commons.wikimedia.org; contacto@primogenita.app)"
    private const val USER_AGENT = WIKIMEDIA_USER_AGENT

    private fun httpGet(urlString: String, timeoutMs: Int = 9500): String {
        val url = URL(urlString)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept-Language", "es-VE,es;q=0.9")
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Extracts a YouTube 11-char video ID from watch, shorts, youtu.be, or embed URLs.
     */
    fun extractYoutubeVideoId(url: String): String? {
        if (url.isBlank()) return null
        val patterns = listOf(
            Regex("""(?:youtube\.com/watch\?v=|youtube\.com/watch\?.*?&v=)([A-Za-z0-9_\-]{11})"""),
            Regex("""youtu\.be/([A-Za-z0-9_\-]{11})"""),
            Regex("""youtube\.com/shorts/([A-Za-z0-9_\-]{11})"""),
            Regex("""youtube(?:-nocookie)?\.com/embed/([A-Za-z0-9_\-]{11})""")
        )
        for (p in patterns) {
            val m = p.find(url)
            if (m != null) return m.groupValues[1]
        }
        return null
    }

    /**
     * Real OpenStreetMap Nominatim place search strictly bounded to Estado Sucre, Venezuela.
     */
    suspend fun searchOsmPlaces(query: String): Result<List<OsmPlaceResult>> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(query.trim(), "UTF-8")
            val url = "https://nominatim.openstreetmap.org/search?q=$encoded" +
                "&viewbox=-64.58,10.82,-61.80,10.00&bounded=1&format=json&addressdetails=1&limit=15"
            val body = httpGet(url)
            val arr = JSONArray(body)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val lat = obj.optString("lat").toDoubleOrNull() ?: continue
                    val lng = obj.optString("lon").toDoubleOrNull() ?: continue
                    if (!com.example.util.CumanaGeo.isInsideSucre(lat, lng)) continue
                    val displayName = obj.optString("display_name")
                    val shortName = obj.optString("name").ifBlank {
                        displayName.substringBefore(",").trim()
                    }
                    if (shortName.isBlank()) continue
                    val rawType = obj.optString("type").lowercase()
                    val rawClass = obj.optString("class").lowercase()
                    val mappedCategory = when {
                        rawType.contains("pharmacy") || shortName.contains("farmacia", true) -> "FARMACIA"
                        rawType.contains("restaurant") || rawType.contains("cafe") || rawType.contains("bakery") || rawType.contains("fast_food") -> "COMIDA"
                        rawType.contains("bank") || rawType.contains("atm") || shortName.contains("banco", true) -> "BANCO"
                        rawType.contains("beach") || shortName.contains("playa", true) -> "PLAYA"
                        rawClass == "tourism" || rawClass == "historic" -> "TURISMO"
                        rawType.contains("car_repair") || rawType.contains("car_parts") -> "REPUESTOS"
                        rawClass == "shop" -> "TIENDA"
                        else -> "SERVICIOS"
                    }
                    val addressObj = obj.optJSONObject("address")
                    val road = addressObj?.optString("road").orEmpty()
                    val town = addressObj?.optString("city").orEmpty()
                        .ifBlank { addressObj?.optString("town").orEmpty() }
                        .ifBlank { addressObj?.optString("village").orEmpty() }
                    val suburb = addressObj?.optString("suburb").orEmpty()
                        .ifBlank { addressObj?.optString("neighbourhood").orEmpty() }
                    val cleanAddress = listOf(road, suburb, town.ifBlank { "Estado Sucre" })
                        .filter { it.isNotBlank() }
                        .joinToString(", ")
                        .ifBlank { displayName.split(",").take(3).joinToString(",").trim() }

                    add(
                        OsmPlaceResult(
                            osmId = "osm_${obj.optString("place_id", "$i")}",
                            name = shortName,
                            displayAddress = cleanAddress,
                            category = mappedCategory,
                            lat = lat,
                            lng = lng
                        )
                    )
                }
            }
        }
    }

    /**
     * Real Google News RSS fetcher in Spanish for Cumaná / Estado Sucre, Venezuela.
     * Detects embedded media thumbnails, MP4 enclosures, and YouTube video links.
     */
    suspend fun fetchCumanaNewsRss(customQuery: String = ""): Result<List<RssNewsResult>> = withContext(Dispatchers.IO) {
        runCatching {
            val q = if (customQuery.isBlank()) {
                "Cumaná OR \"Estado Sucre\""
            } else {
                "Cumaná ${customQuery.trim()}"
            }
            val encoded = URLEncoder.encode(q, "UTF-8")
            val url = "https://news.google.com/rss/search?q=$encoded&hl=es&gl=VE&ceid=VE:es"
            val xml = httpGet(url, timeoutMs = 11000)
            val generalNews = parseGoogleNewsRss(xml, forceVideo = false)

            val videoNews = if (customQuery.isBlank()) {
                runCatching {
                    val vQuery = URLEncoder.encode("site:youtube.com Cumaná noticias", "UTF-8")
                    val vUrl = "https://news.google.com/rss/search?q=$vQuery&hl=es&gl=VE&ceid=VE:es"
                    parseGoogleNewsRss(httpGet(vUrl, timeoutMs = 9000), forceVideo = true).take(5)
                }.getOrDefault(emptyList())
            } else {
                emptyList()
            }

            (videoNews + generalNews).distinctBy { it.id }.take(20)
        }
    }

    /**
     * Real job listings aggregator via public RSS search across Computrabajo, Opciónempleo,
     * Bumeran, Buscojobs, Indeed, and LinkedIn for Cumaná / Estado Sucre.
     */
    suspend fun fetchRealJobsRss(customQuery: String = ""): Result<List<WebJobResult>> = withContext(Dispatchers.IO) {
        runCatching {
            val role = customQuery.trim()
            val portalSites = "(site:computrabajo.com OR site:opcionempleo.com.ve OR site:bumeran.com.ve OR site:buscojobs.com OR site:indeed.com OR site:linkedin.com/jobs)"
            val fullQuery = if (role.isBlank()) {
                "$portalSites (Cumaná OR Sucre)"
            } else {
                "$portalSites (Cumaná OR Sucre) $role"
            }
            val encoded = URLEncoder.encode(fullQuery, "UTF-8")
            val url = "https://news.google.com/rss/search?q=$encoded&hl=es&gl=VE&ceid=VE:es"
            val xml = httpGet(url, timeoutMs = 11000)
            parseWebJobsRss(xml)
        }
    }

    private fun parseGoogleNewsRss(xml: String, forceVideo: Boolean): List<RssNewsResult> {
        val results = mutableListOf<RssNewsResult>()
        val parser = Xml.newPullParser()
        parser.setInput(StringReader(xml))
        var eventType = parser.eventType
        var insideItem = false
        var title = ""
        var link = ""
        var description = ""
        var pubDate = ""
        var source = if (forceVideo) "YouTube" else "Noticias Sucre"
        var detectedVideo = ""
        var detectedImage = ""

        while (eventType != XmlPullParser.END_DOCUMENT && results.size < 18) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tagName = parser.name
                    when (tagName) {
                        "item" -> {
                            insideItem = true
                            title = ""
                            link = ""
                            description = ""
                            pubDate = ""
                            source = if (forceVideo) "YouTube" else "Noticias Sucre"
                            detectedVideo = ""
                            detectedImage = ""
                        }
                        "title" -> if (insideItem) title = parser.nextText().trim()
                        "link" -> if (insideItem) link = parser.nextText().trim()
                        "description" -> if (insideItem) description = parser.nextText().trim()
                        "pubDate" -> if (insideItem) pubDate = parser.nextText().trim()
                        "source" -> if (insideItem) source = parser.nextText().trim().ifBlank { "Noticias Sucre" }
                        "enclosure" -> if (insideItem) {
                            val encUrl = parser.getAttributeValue(null, "url").orEmpty()
                            val encType = parser.getAttributeValue(null, "type").orEmpty().lowercase()
                            if (encUrl.startsWith("http")) {
                                if (encType.startsWith("video/") || encUrl.endsWith(".mp4", true)) {
                                    detectedVideo = encUrl
                                } else if (encType.startsWith("image/") && detectedImage.isBlank()) {
                                    detectedImage = encUrl
                                }
                            }
                        }
                        "content", "media:content" -> if (insideItem) {
                            val mUrl = parser.getAttributeValue(null, "url").orEmpty()
                            val mType = parser.getAttributeValue(null, "type").orEmpty().lowercase()
                            val mMedium = parser.getAttributeValue(null, "medium").orEmpty().lowercase()
                            if (mUrl.startsWith("http")) {
                                if (mMedium == "video" || mType.startsWith("video/") || mUrl.contains("youtube", true)) {
                                    detectedVideo = mUrl
                                } else if ((mMedium == "image" || mType.startsWith("image/")) && detectedImage.isBlank()) {
                                    detectedImage = mUrl
                                }
                            }
                        }
                        "thumbnail", "media:thumbnail" -> if (insideItem && detectedImage.isBlank()) {
                            val tUrl = parser.getAttributeValue(null, "url").orEmpty()
                            if (tUrl.startsWith("https://")) detectedImage = tUrl
                        }
                    }
                }
                XmlPullParser.END_TAG -> if (parser.name == "item" && insideItem) {
                    insideItem = false
                    if (title.isNotBlank()) {
                        val cleanTitle = title.substringBeforeLast(" - ").trim().ifBlank { title }
                        val strippedDesc = Html.fromHtml(description, Html.FROM_HTML_MODE_COMPACT)
                            .toString()
                            .replace(Regex("\\s+"), " ")
                            .trim()
                        val cleanSummary = if (strippedDesc.length > 18 && strippedDesc != title) {
                            strippedDesc.take(220)
                        } else {
                            "Reporte publicado por $source sobre actualidad de Cumaná y el estado Sucre."
                        }

                        // Detect YouTube or direct MP4 URL in description/link
                        val rawCombined = "$link $description"
                        if (detectedVideo.isBlank()) {
                            val ytMatch = Regex("""https?://(?:www\.|m\.)?(?:youtube\.com/watch\?v=|youtu\.be/|youtube\.com/shorts/)[A-Za-z0-9_\-]{11}""")
                                .find(rawCombined)?.value
                            val mp4Match = Regex("""https?://[^\s"'<>]+\.mp4(?:\?[^\s"'<>]*)?""", RegexOption.IGNORE_CASE)
                                .find(rawCombined)?.value
                            detectedVideo = ytMatch ?: mp4Match ?: if (forceVideo && link.startsWith("http")) link else ""
                        }

                        val ytId = extractYoutubeVideoId(detectedVideo)
                        if (ytId != null && detectedImage.isBlank()) {
                            detectedImage = "https://img.youtube.com/vi/$ytId/hqdefault.jpg"
                        }

                        val lower = (cleanTitle + " " + cleanSummary).lowercase()
                        val category = when {
                            lower.contains("luz") || lower.contains("eléctric") || lower.contains("agua") || lower.contains("corpoelec") || lower.contains("gas") || lower.contains("hidro") -> "SERVICIOS"
                            lower.contains("vía") || lower.contains("tráfico") || lower.contains("accidente") || lower.contains("troncal") || lower.contains("puente") -> "TRAFICO"
                            lower.contains("cultura") || lower.contains("carnaval") || lower.contains("música") || lower.contains("turism") || lower.contains("mochima") -> "CULTURA"
                            lower.contains("fútbol") || lower.contains("béisbol") || lower.contains("deport") || lower.contains("voleibol") -> "DEPORTES"
                            else -> "COMUNIDAD"
                        }
                        val urgent = lower.contains("corte") || lower.contains("emergencia") || lower.contains("alerta") || lower.contains("suspenden") || lower.contains("falla")
                        val shortDate = pubDate.split(" ").take(4).joinToString(" ").ifBlank { "Reciente" }
                        val safeId = "rss_${(link + cleanTitle).hashCode().toUInt()}"
                        results.add(
                            RssNewsResult(
                                id = safeId,
                                title = cleanTitle,
                                summary = cleanSummary,
                                source = source,
                                linkUrl = link,
                                publishedLabel = shortDate,
                                category = category,
                                urgent = urgent,
                                videoUrl = detectedVideo,
                                imageUrl = detectedImage
                            )
                        )
                    }
                }
            }
            eventType = parser.next()
        }
        return results
    }

    private fun parseWebJobsRss(xml: String): List<WebJobResult> {
        val results = mutableListOf<WebJobResult>()
        val parser = Xml.newPullParser()
        parser.setInput(StringReader(xml))
        var eventType = parser.eventType
        var insideItem = false
        var title = ""
        var link = ""
        var description = ""
        var pubDate = ""
        var source = "Portal de Empleo"

        while (eventType != XmlPullParser.END_DOCUMENT && results.size < 16) {
            when (eventType) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "item" -> {
                        insideItem = true
                        title = ""
                        link = ""
                        description = ""
                        pubDate = ""
                        source = "Portal de Empleo"
                    }
                    "title" -> if (insideItem) title = parser.nextText().trim()
                    "link" -> if (insideItem) link = parser.nextText().trim()
                    "description" -> if (insideItem) description = parser.nextText().trim()
                    "pubDate" -> if (insideItem) pubDate = parser.nextText().trim()
                    "source" -> if (insideItem) source = parser.nextText().trim().ifBlank { "Portal de Empleo" }
                }
                XmlPullParser.END_TAG -> if (parser.name == "item" && insideItem) {
                    insideItem = false
                    if (title.isNotBlank() && link.startsWith("http")) {
                        val cleanTitle = title.substringBeforeLast(" - ").trim().ifBlank { title }
                        val lower = (cleanTitle + " " + source).lowercase()
                        val portalName = when {
                            lower.contains("computrabajo") || link.contains("computrabajo", true) -> "Computrabajo"
                            lower.contains("bumeran") || link.contains("bumeran", true) -> "Bumeran"
                            lower.contains("opcionempleo") || link.contains("opcionempleo", true) -> "Opciónempleo"
                            lower.contains("buscojobs") || link.contains("buscojobs", true) -> "Buscojobs"
                            lower.contains("indeed") || link.contains("indeed", true) -> "Indeed"
                            lower.contains("linkedin") || link.contains("linkedin", true) -> "LinkedIn"
                            else -> source
                        }
                        val sector = when {
                            lower.contains("salud") || lower.contains("enferm") || lower.contains("médic") || lower.contains("farmac") -> "Salud"
                            lower.contains("sistema") || lower.contains("web") || lower.contains("it") || lower.contains("soport") || lower.contains("datos") -> "Tecnología"
                            lower.contains("técnic") || lower.contains("chofer") || lower.contains("mecánic") || lower.contains("electr") || lower.contains("manten") -> "Oficios"
                            lower.contains("turis") || lower.contains("hotel") || lower.contains("cocin") || lower.contains("meser") -> "Turismo"
                            else -> "Comercio"
                        }
                        val stripped = Html.fromHtml(description, Html.FROM_HTML_MODE_COMPACT)
                            .toString()
                            .replace(Regex("\\s+"), " ")
                            .trim()
                        val desc = if (stripped.length > 20 && stripped != title) stripped.take(220)
                        else "Oferta publicada en $portalName para Cumaná / Estado Sucre."
                        val shortDate = pubDate.split(" ").take(4).joinToString(" ").ifBlank { "Reciente" }
                        results.add(
                            WebJobResult(
                                id = "webjob_${link.hashCode().toUInt()}",
                                title = cleanTitle,
                                company = portalName,
                                sourcePortal = portalName,
                                applyUrl = link,
                                description = desc,
                                publishedLabel = shortDate,
                                sector = sector
                            )
                        )
                    }
                }
            }
            eventType = parser.next()
        }
        return results
    }

    /**
     * Real Open-Meteo Weather & Marine forecast for Cumaná and Golfo de Cariaco (no API key).
     */
    suspend fun fetchWeatherAndSea(): Result<LiveWeatherResult> = withContext(Dispatchers.IO) {
        runCatching {
            val weatherUrl = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=10.454&longitude=-64.183" +
                "&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m,uv_index" +
                "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max" +
                "&timezone=America%2FCaracas"
            val wJson = JSONObject(httpGet(weatherUrl))
            val current = wJson.getJSONObject("current")
            val daily = wJson.getJSONObject("daily")
            val code = current.optInt("weather_code", 0)
            val temp = current.optDouble("temperature_2m", 30.0)
            val feels = current.optDouble("apparent_temperature", temp + 2.0)
            val humidity = current.optInt("relative_humidity_2m", 70)
            val wind = current.optDouble("wind_speed_10m", 14.0)
            val uv = current.optDouble("uv_index", 6.0)
            val maxT = daily.optJSONArray("temperature_2m_max")?.optDouble(0, temp + 2.0) ?: (temp + 2.0)
            val minT = daily.optJSONArray("temperature_2m_min")?.optDouble(0, temp - 4.0) ?: (temp - 4.0)
            val rainPct = daily.optJSONArray("precipitation_probability_max")?.optInt(0, 15) ?: 15

            var waveHeight = 0.4
            var seaTemp = 27.5
            runCatching {
                val marineUrl = "https://marine-api.open-meteo.com/v1/marine" +
                    "?latitude=10.500&longitude=-64.180" +
                    "&current=wave_height,sea_surface_temperature"
                val mJson = JSONObject(httpGet(marineUrl, timeoutMs = 7000))
                val mc = mJson.optJSONObject("current")
                if (mc != null) {
                    waveHeight = mc.optDouble("wave_height", 0.4)
                    seaTemp = mc.optDouble("sea_surface_temperature", 27.5)
                }
            }

            val condition = when (code) {
                0 -> "Cielo despejado"
                1, 2 -> "Parcialmente soleado"
                3 -> "Nublado"
                in 51..67 -> "Llovizna / lluvia ligera"
                in 80..82 -> "Chubascos costeros"
                in 95..99 -> "Tormenta eléctrica"
                else -> "Brisa tropical"
            }

            val seaLabel = when {
                waveHeight < 0.5 -> "Golfo en calma · Ideal para playa"
                waveHeight < 1.1 -> "Oleaje suave · Navegable"
                else -> "Oleaje moderado · Precaución"
            }

            LiveWeatherResult(
                tempC = temp,
                feelsLikeC = feels,
                humidityPct = humidity,
                windKmh = wind,
                uvIndex = uv,
                rainChancePct = rainPct,
                maxTempC = maxT,
                minTempC = minT,
                conditionLabel = condition,
                waveHeightM = waveHeight,
                seaTempC = seaTemp,
                seaConditionLabel = seaLabel,
                updatedAtMillis = System.currentTimeMillis()
            )
        }
    }

    /**
     * Fetches verified real Creative Commons photo URLs from Wikimedia Commons.
     * Supports exact "File:..." titles first, then falls back to scenic JPEG search.
     */
    suspend fun fetchWikimediaPhotoUrl(queryOrFileTitle: String): String? = withContext(Dispatchers.IO) {
        if (queryOrFileTitle.startsWith("File:", ignoreCase = true)) {
            val exact = fetchWikimediaByTitle(queryOrFileTitle)
            if (!exact.isNullOrBlank()) return@withContext exact
        }
        val cleanSearch = queryOrFileTitle.removePrefix("File:").substringBeforeLast(".")
        runCatching {
            val encoded = URLEncoder.encode(cleanSearch, "UTF-8")
            val url = "https://commons.wikimedia.org/w/api.php?action=query&generator=search" +
                "&gsrsearch=$encoded&gsrnamespace=6&gsrlimit=6&prop=imageinfo&iiprop=url|mime|size&iiurlwidth=960&format=json"
            val json = JSONObject(httpGet(url, timeoutMs = 8500))
            val pages = json.optJSONObject("query")?.optJSONObject("pages") ?: return@runCatching null
            val keys = pages.keys()
            var fallbackPng: String? = null
            while (keys.hasNext()) {
                val page = pages.optJSONObject(keys.next()) ?: continue
                val pageTitle = page.optString("title").lowercase()
                if (pageTitle.contains("map") || pageTitle.contains("mapa") || pageTitle.contains("escudo") || pageTitle.contains("bandera") || pageTitle.contains("logo")) continue
                val infoArr = page.optJSONArray("imageinfo") ?: continue
                val info = infoArr.optJSONObject(0) ?: continue
                val mime = info.optString("mime")
                val width = info.optInt("width", 0)
                if (width in 1..250) continue
                val bestUrl = info.optString("thumburl").takeIf { it.startsWith("https://") }
                    ?: info.optString("url").takeIf { it.startsWith("https://") }
                    ?: continue
                if (mime == "image/jpeg") return@runCatching bestUrl
                if (mime == "image/png" && fallbackPng == null) fallbackPng = bestUrl
            }
            fallbackPng
        }.getOrNull()
    }

    private fun fetchWikimediaByTitle(fileTitle: String): String? = runCatching {
        val encoded = URLEncoder.encode(fileTitle, "UTF-8")
        val url = "https://commons.wikimedia.org/w/api.php?action=query&titles=$encoded" +
            "&prop=imageinfo&iiprop=url|mime&iiurlwidth=960&format=json"
        val json = JSONObject(httpGet(url, timeoutMs = 8500))
        val pages = json.optJSONObject("query")?.optJSONObject("pages") ?: return@runCatching null
        val keys = pages.keys()
        while (keys.hasNext()) {
            val page = pages.optJSONObject(keys.next()) ?: continue
            val infoArr = page.optJSONArray("imageinfo") ?: continue
            val info = infoArr.optJSONObject(0) ?: continue
            val thumb = info.optString("thumburl")
            if (thumb.startsWith("https://")) return@runCatching thumb
            val full = info.optString("url")
            if (full.startsWith("https://")) return@runCatching full
        }
        null
    }.getOrNull()
}
