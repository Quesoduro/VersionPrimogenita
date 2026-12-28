package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class BcvRatesSnapshot(
    val usdRate: Double,
    val eurRate: Double,
    val updatedIso: String,
    val sourceLabel: String = "BCV Oficial · ve.dolarapi.com"
)

object BcvRateApi {
    private const val USD_OFFICIAL_URL = "https://ve.dolarapi.com/v1/dolares/oficial"
    private const val EUR_OFFICIAL_URL = "https://ve.dolarapi.com/v1/euros/oficial"
    private const val TIMEOUT_MS = 9000

    suspend fun fetchOfficialRates(): Result<BcvRatesSnapshot> = withContext(Dispatchers.IO) {
        try {
            val usdJson = getJsonObject(USD_OFFICIAL_URL)
            val usdRate = usdJson.optDouble("promedio", 0.0)
            val updatedIso = usdJson.optString("fechaActualizacion", "")
            val eurRate = runCatching {
                val eurJson = getJsonObject(EUR_OFFICIAL_URL)
                eurJson.optDouble("promedio", 0.0)
            }.getOrDefault(0.0)

            if (usdRate <= 0.0) {
                return@withContext Result.failure(IllegalStateException("Tasa BCV inválida"))
            }
            val safeEur = if (eurRate > 0.0) eurRate else usdRate * 1.08
            Result.success(
                BcvRatesSnapshot(
                    usdRate = usdRate,
                    eurRate = safeEur,
                    updatedIso = updatedIso
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getJsonObject(urlString: String): JSONObject {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "PrimogenitaCumanaApp/1.4")
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code al consultar BCV")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            JSONObject(body)
        } finally {
            conn.disconnect()
        }
    }
}
