package com.example.util

import java.util.Locale

data class LanguageCurrency(
    val code: String,
    val symbol: String,
    val label: String,
    /** Approximate reference units per 1 USD (used alongside live BCV VES rate). */
    val unitsPerUsd: Double
)

/**
 * Maps every one of the 20 supported languages to its corresponding visitor currency
 * so prices automatically display the user's currency alongside USD (and Bs).
 */
object CurrencyHelper {
    private val map = mapOf(
        AudioGuideLanguage.ES to LanguageCurrency("VES", "Bs", "Bolívar (BCV)", 0.0), // uses live BCV
        AudioGuideLanguage.EN to LanguageCurrency("USD", "$", "Dólar USD", 1.0),
        AudioGuideLanguage.PT to LanguageCurrency("BRL", "R$", "Real brasileño", 5.80),
        AudioGuideLanguage.FR to LanguageCurrency("EUR", "€", "Euro", 0.92),
        AudioGuideLanguage.IT to LanguageCurrency("EUR", "€", "Euro", 0.92),
        AudioGuideLanguage.DE to LanguageCurrency("EUR", "€", "Euro", 0.92),
        AudioGuideLanguage.NL to LanguageCurrency("EUR", "€", "Euro", 0.92),
        AudioGuideLanguage.EL to LanguageCurrency("EUR", "€", "Euro", 0.92),
        AudioGuideLanguage.RU to LanguageCurrency("RUB", "₽", "Rublo ruso", 92.0),
        AudioGuideLanguage.ZH to LanguageCurrency("CNY", "¥", "Yuan chino", 7.25),
        AudioGuideLanguage.AR to LanguageCurrency("SAR", "ر.س", "Riyal saudí", 3.75),
        AudioGuideLanguage.PL to LanguageCurrency("PLN", "zł", "Złoty polaco", 4.02),
        AudioGuideLanguage.TR to LanguageCurrency("TRY", "₺", "Lira turca", 34.5),
        AudioGuideLanguage.JA to LanguageCurrency("JPY", "¥", "Yen japonés", 152.0),
        AudioGuideLanguage.KO to LanguageCurrency("KRW", "₩", "Won coreano", 1390.0),
        AudioGuideLanguage.SV to LanguageCurrency("SEK", "kr", "Corona sueca", 10.65),
        AudioGuideLanguage.RO to LanguageCurrency("RON", "lei", "Leu rumano", 4.58),
        AudioGuideLanguage.CS to LanguageCurrency("CZK", "Kč", "Corona checa", 23.3),
        AudioGuideLanguage.HE to LanguageCurrency("ILS", "₪", "Séquel israelí", 3.72),
        AudioGuideLanguage.UK to LanguageCurrency("UAH", "₴", "Grivna ucraniana", 41.3)
    )

    fun currencyFor(language: AudioGuideLanguage): LanguageCurrency =
        map[language] ?: LanguageCurrency("USD", "$", "Dólar USD", 1.0)

    fun convertFromUsd(usdAmount: Double, language: AudioGuideLanguage, bcvUsdRate: Double): Double {
        if (usdAmount <= 0.0) return 0.0
        val currency = currencyFor(language)
        return if (language == AudioGuideLanguage.ES) {
            usdAmount * bcvUsdRate.coerceAtLeast(1.0)
        } else {
            usdAmount * currency.unitsPerUsd
        }
    }

    fun formatLocalAmount(amount: Double, language: AudioGuideLanguage): String {
        val currency = currencyFor(language)
        val formatted = if (currency.code in listOf("JPY", "KRW", "RUB", "VES")) {
            String.format(Locale.US, "%,.0f", amount)
        } else {
            String.format(Locale.US, "%,.2f", amount)
        }
        return "${currency.symbol} $formatted ${currency.code}"
    }

    /**
     * Returns e.g.:
     * - ES: "$10.00 · Bs 365 VES"
     * - FR: "$10.00 · € 9.20 EUR"
     * - HE: "$10.00 · ₪ 37.20 ILS"
     * - EN: "$10.00 USD"
     */
    fun formatUsdWithLanguageCurrency(
        usdAmount: Double,
        language: AudioGuideLanguage,
        bcvUsdRate: Double
    ): String {
        val usdText = String.format(Locale.US, "$%.2f", usdAmount)
        if (language == AudioGuideLanguage.EN) return "$usdText USD"
        val converted = convertFromUsd(usdAmount, language, bcvUsdRate)
        return "$usdText · ${formatLocalAmount(converted, language)}"
    }
}
