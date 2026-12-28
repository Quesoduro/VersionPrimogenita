package com.example.util

import android.content.Context

/**
 * FCM-ready notification helper scaffold.
 *
 * Background notifications currently run via [BackgroundAlertsWorker] (every 15 minutes).
 * When Firebase Cloud Messaging (FCM) + a Cloud Function / backend sender are enabled,
 * register the device token here under `users/{uid}/fcm_tokens` and route incoming
 * remote payloads through [dispatchPushPayload].
 */
object FcmNotificationHelper {
    const val TOPIC_CUMANA_ALERTS = "cumana_alerts"
    const val TOPIC_APP_RELEASES = "app_releases"

    fun topicForSector(sector: String): String {
        val slug = sector.trim().lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "centro" }
        return "sector_$slug"
    }

    fun dispatchPushPayload(
        context: Context,
        title: String?,
        body: String?,
        eventId: String? = null
    ) {
        val safeTitle = title?.trim()?.ifBlank { null } ?: "Primogénita Cumaná"
        val safeBody = body?.trim()?.ifBlank { null } ?: return
        val notificationId = eventId?.hashCode() ?: AlertNotificationHelper.nextNotificationId()
        AlertNotificationHelper.showSectorAlert(
            context = context,
            notificationId = notificationId,
            title = safeTitle,
            body = safeBody
        )
    }
}
