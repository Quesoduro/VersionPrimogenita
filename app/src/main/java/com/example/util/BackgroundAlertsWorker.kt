package com.example.util

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

/**
 * Periodic background worker (every 15 minutes, minimum allowed by Android WorkManager)
 * so users receive unread chat messages, active SOS panic alerts, and critical sector
 * updates even when Primogénita is closed.
 */
class BackgroundAlertsWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val ctx = applicationContext
        if (!AlertNotificationHelper.hasNotificationPermission(ctx)) {
            return Result.success()
        }
        val uid = Firebase.auth.currentUser?.uid ?: return Result.success()
        val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastCheckMs = prefs.getLong(KEY_LAST_CHECK_MS, System.currentTimeMillis() - 30 * 60_000L)
        val dbId = ctx.getString(R.string.firestore_database_id)
        val db = runCatching { FirebaseFirestore.getInstance(dbId) }.getOrNull()
            ?: return Result.retry()

        var maxSeenMs = lastCheckMs
        val seenIds = prefs.getStringSet(KEY_SEEN_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()

        // 1. Check unread direct/market/job chats addressed to this user
        runCatching {
            val chatSnap = db.collection("chats")
                .whereArrayContains("participants", uid)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .await()

            for (doc in chatSnap.documents) {
                val updatedMs = doc.getTimestamp("updatedAt")?.toDate()?.time ?: continue
                val lastSender = doc.getString("lastSenderId").orEmpty()
                if (lastSender == uid || updatedMs <= lastCheckMs) continue
                val key = "chat_${doc.id}_$updatedMs"
                if (seenIds.contains(key)) continue
                val title = doc.getString("contextTitle")?.ifBlank { "Nuevo mensaje" } ?: "Nuevo mensaje"
                val body = doc.getString("lastMessage")?.ifBlank { "Tienes un mensaje sin leer" } ?: "Tienes un mensaje sin leer"
                AlertNotificationHelper.showSectorAlert(
                    context = ctx,
                    notificationId = key.hashCode(),
                    title = title,
                    body = body
                )
                seenIds.add(key)
                if (updatedMs > maxSeenMs) maxSeenMs = updatedMs
            }
        }

        // 2. Check active neighborhood SOS panic alerts
        runCatching {
            val panicSnap = db.collection("panic_alerts")
                .whereEqualTo("status", "ACTIVE")
                .limit(5)
                .get()
                .await()

            for (doc in panicSnap.documents) {
                val createdMs = doc.getTimestamp("createdAt")?.toDate()?.time ?: continue
                val authorUid = doc.getString("authorUid").orEmpty()
                if (authorUid == uid || createdMs <= lastCheckMs) continue
                val key = "panic_${doc.id}"
                if (seenIds.contains(key)) continue
                val sector = doc.getString("sector").orEmpty().ifBlank { "Cumaná" }
                val note = doc.getString("note").orEmpty().ifBlank { "Emergencia vecinal reportada" }
                AlertNotificationHelper.showSectorAlert(
                    context = ctx,
                    notificationId = key.hashCode(),
                    title = "SOS Vecinal · $sector",
                    body = note
                )
                seenIds.add(key)
                if (createdMs > maxSeenMs) maxSeenMs = createdMs
            }
        }

        // 3. Check app update releases even when app is closed
        runCatching {
            val relDoc = db.collection("app_releases").document("latest").get().await()
            val latestCode = relDoc.getLong("latestVersionCode")?.toInt() ?: 0
            val latestName = relDoc.getString("latestVersionName").orEmpty()
            val key = "release_${latestName}_$latestCode"
            if (latestCode > AppUpdateHelper.currentVersionCode && latestName.isNotBlank() && !seenIds.contains(key)) {
                AlertNotificationHelper.showSectorAlert(
                    context = ctx,
                    notificationId = key.hashCode(),
                    title = "Nueva versión disponible: v$latestName",
                    body = relDoc.getString("releaseNotes").orEmpty().ifBlank {
                        "Abre Primogénita para instalar la última actualización."
                    }
                )
                seenIds.add(key)
            }
        }

        // Keep seen ID set bounded
        val trimmedSeen = if (seenIds.size > 100) seenIds.toList().takeLast(60).toSet() else seenIds
        prefs.edit()
            .putLong(KEY_LAST_CHECK_MS, maxSeenMs)
            .putStringSet(KEY_SEEN_IDS, trimmedSeen)
            .apply()

        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "primogenita_background_alerts_15m"
        private const val PREFS_NAME = "primogenita_bg_alerts"
        private const val KEY_LAST_CHECK_MS = "last_check_ms"
        private const val KEY_SEEN_IDS = "seen_notification_ids"

        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<BackgroundAlertsWorker>(
                15,
                TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
