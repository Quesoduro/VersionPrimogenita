package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.BuildConfig
import com.example.data.cloud.CloudAppRelease

object AppUpdateHelper {
    val currentVersionName: String
        get() = BuildConfig.VERSION_NAME

    val currentVersionCode: Int
        get() = BuildConfig.VERSION_CODE

    fun displayCurrentVersion(): String = "v$currentVersionName Beta (Build $currentVersionCode)"

    /**
     * Compares version names (dot-separated numeric segments, e.g. "0.2" > "0.1", "0.10" > "0.2")
     * and version codes. Returns true if [remote] is strictly newer than the installed build.
     */
    fun isUpdateAvailable(
        remote: CloudAppRelease?,
        localVersionName: String = currentVersionName,
        localVersionCode: Int = currentVersionCode
    ): Boolean {
        if (remote == null) return false
        if (remote.latestVersionCode > localVersionCode) return true
        return compareVersionNames(remote.latestVersionName, localVersionName) > 0
    }

    fun isUpdateMandatory(
        remote: CloudAppRelease?,
        localVersionName: String = currentVersionName,
        localVersionCode: Int = currentVersionCode
    ): Boolean {
        if (remote == null) return false
        if (!isUpdateAvailable(remote, localVersionName, localVersionCode)) return false
        return remote.mandatory || localVersionCode < remote.minSupportedVersionCode
    }

    fun compareVersionNames(remoteName: String, localName: String): Int {
        val rParts = parseVersionSegments(remoteName)
        val lParts = parseVersionSegments(localName)
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r != l) return r.compareTo(l)
        }
        return 0
    }

    private fun parseVersionSegments(raw: String): List<Int> {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V").substringBefore("-").substringBefore(" ")
        if (cleaned.isBlank()) return listOf(0)
        return cleaned.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
    }

    fun isSafeHttpsUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.startsWith("https://") && trimmed.length > "https://".length
    }

    /**
     * Opens the verified HTTPS update download page in the system browser / app store.
     * Avoids dynamic code loading and broad package install permissions.
     */
    fun openUpdateLink(context: Context, url: String): Boolean {
        val clean = url.trim()
        if (!isSafeHttpsUrl(clean)) return false
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
