package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import java.util.Locale

/**
 * #48 Home screen widget displaying today's BCV rate, Cumaná weather, and favorite sector status.
 */
class PrimogenitaWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { widgetId ->
            updateSingleWidget(context, appWidgetManager, widgetId)
        }
    }

    companion object {
        private const val PREFS_NAME = "primogenita_ui_prefs"
        private const val KEY_USD = "widget_bcv_usd"
        private const val KEY_TEMP = "widget_temp_c"
        private const val KEY_SECTOR = "widget_favorite_sector"
        private const val KEY_WATER = "widget_water_status"
        private const val KEY_POWER = "widget_power_status"

        fun updateAllWidgets(
            context: Context,
            usdRate: Double,
            tempC: Double,
            sectorName: String,
            waterStatus: String,
            powerStatus: String
        ) {
            val appCtx = context.applicationContext
            appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putFloat(KEY_USD, usdRate.toFloat())
                .putFloat(KEY_TEMP, tempC.toFloat())
                .putString(KEY_SECTOR, sectorName.ifBlank { "Centro" })
                .putString(KEY_WATER, waterStatus.ifBlank { "SIN_REPORTE" })
                .putString(KEY_POWER, powerStatus.ifBlank { "SIN_REPORTE" })
                .apply()

            val manager = AppWidgetManager.getInstance(appCtx)
            val ids = manager.getAppWidgetIds(ComponentName(appCtx, PrimogenitaWidgetProvider::class.java))
            ids.forEach { id -> updateSingleWidget(appCtx, manager, id) }
        }

        private fun updateSingleWidget(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val usd = prefs.getFloat(KEY_USD, 54.80f).toDouble()
            val temp = prefs.getFloat(KEY_TEMP, 31f).toInt()
            val sector = prefs.getString(KEY_SECTOR, "Centro") ?: "Centro"
            val water = prefs.getString(KEY_WATER, "ACTIVO") ?: "ACTIVO"
            val power = prefs.getString(KEY_POWER, "ACTIVO") ?: "ACTIVO"

            val views = RemoteViews(context.packageName, R.layout.widget_primogenita).apply {
                setTextViewText(R.id.widget_title, "Primogénita · Cumaná")
                setTextViewText(R.id.widget_weather, "${temp}°C")
                setTextViewText(R.id.widget_bcv, "BCV: Bs ${String.format(Locale.US, "%.2f", usd)} / USD")
                setTextViewText(R.id.widget_sector, "$sector · Agua: $water · Luz: $power")

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pending = PendingIntent.getActivity(
                    context,
                    0,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_root, pending)
            }
            manager.updateAppWidget(appWidgetId, views)
        }
    }
}
