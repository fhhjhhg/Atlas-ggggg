package com.example.data

import android.content.Context

/**
 * Biometric hardware and sensor availability states
 */
enum class BiometricHardwareStatus(val label: String, val isAvailable: Boolean) {
    READY("Biometrics Active (Fingerprint / Face ID)", true),
    NOT_ENROLLED("Biometrics Not Enrolled on Device", false),
    NO_HARDWARE("No Biometric Sensor Detected", false),
    HARDWARE_UNAVAILABLE("Sensor Temporarily Busy", false),
    SECURITY_UPDATE_REQUIRED("Security Update Required", false),
    SIMULATED_ACTIVE("Emulator Biometric Simulator Ready", true),
    UNKNOWN("Checking Sensor Status", false)
}

/**
 * High-level biometric session state
 */
enum class BiometricAuthState {
    LOCKED,
    PROMPTING,
    AUTHENTICATED,
    ERROR,
    FALLBACK_PIN_REQUIRED
}

/**
 * Biometric security configuration & live session telemetry
 */
data class BiometricSecurityConfig(
    val isBiometricSecurityEnabled: Boolean = true,
    val reLockOnBackground: Boolean = true,
    val hardwareStatus: BiometricHardwareStatus = BiometricHardwareStatus.READY,
    val authState: BiometricAuthState = BiometricAuthState.LOCKED,
    val lastUnlockedTimestamp: Long = 0L,
    val maskSensitiveFinancialsWhenLocked: Boolean = true,
    val failedAttemptsCount: Int = 0,
    val lastAuthErrorMessage: String? = null,
    val lastAuthMethod: String = "Pending Verification",
    val biometricTypeDetected: String = "Fingerprint / Facial Biometrics (Class 3 Strong)",
    val emergencyFallbackPin: String = "2026",
    val biometricAuditLog: List<BiometricAuditEntry> = listOf(
        BiometricAuditEntry(
            id = "BIO-INIT-01",
            timestamp = System.currentTimeMillis() - 120000L,
            eventType = "SECURITY_SYSTEM_BOOT",
            detail = "AndroidX BiometricPrompt gateway initialized with Keystore protection",
            success = true
        )
    )
)

data class BiometricAuditEntry(
    val id: String,
    val timestamp: Long,
    val eventType: String,
    val detail: String,
    val success: Boolean
)

/**
 * Persists user biometric launch-lock preferences across app restarts.
 */
object BiometricPreferencesStore {
    private const val PREFS_NAME = "nexus_biometric_security_prefs"
    private const val KEY_ENABLED = "biometric_enabled_on_launch"
    private const val KEY_MASK_FINANCIALS = "biometric_mask_financials"
    private const val KEY_RELOCK_ON_BACKGROUND = "biometric_relock_on_background"

    data class StoredPrefs(
        val isBiometricEnabled: Boolean,
        val maskSensitiveFinancials: Boolean,
        val reLockOnBackground: Boolean
    )

    fun load(context: Context): StoredPrefs {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return StoredPrefs(
            isBiometricEnabled = prefs.getBoolean(KEY_ENABLED, true),
            maskSensitiveFinancials = prefs.getBoolean(KEY_MASK_FINANCIALS, true),
            reLockOnBackground = prefs.getBoolean(KEY_RELOCK_ON_BACKGROUND, true)
        )
    }

    fun saveEnabled(context: Context, enabled: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun saveMaskFinancials(context: Context, mask: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_MASK_FINANCIALS, mask).apply()
    }

    fun saveReLockOnBackground(context: Context, reLock: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_RELOCK_ON_BACKGROUND, reLock).apply()
    }
}
