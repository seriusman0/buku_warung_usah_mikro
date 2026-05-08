package com.bukuwarung.app.util

import android.content.Context
import android.provider.Settings
import java.security.MessageDigest

// Offline license: SHA-256(deviceId + secret) must match stored license key.
// One-time purchase unlocks premium features (reports, auto-backup, PIN).
object LicenseManager {

    private const val PREF_LICENSE = "bw_license"
    private const val PREF_KEY = "license_key"
    // Salt mixed with device ID before hashing — change for each release
    private const val SALT = "BukuWarung2024"

    fun isLicenseValid(context: Context): Boolean {
        val stored = context.getSharedPreferences(PREF_LICENSE, Context.MODE_PRIVATE)
            .getString(PREF_KEY, null) ?: return false
        val expected = generateLicenseKey(context)
        return stored == expected
    }

    fun activateLicense(context: Context, licenseKey: String): Boolean {
        val expected = generateLicenseKey(context)
        return if (licenseKey == expected) {
            context.getSharedPreferences(PREF_LICENSE, Context.MODE_PRIVATE)
                .edit().putString(PREF_KEY, licenseKey).apply()
            true
        } else false
    }

    fun generateLicenseKey(context: Context): String {
        val deviceId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        val raw = "$deviceId$SALT"
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }.uppercase().chunked(4).take(8).joinToString("-")
    }
}
