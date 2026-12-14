package com.example.util

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.data.BiometricHardwareStatus
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * Helper utility encapsulating the official AndroidX BiometricPrompt API,
 * Keystore CryptoObject hardware binding, capability probing, and callbacks.
 */
object BiometricAuthHelper {

    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val BIOMETRIC_KEY_ALIAS = "nexusforce_launch_biometric_aes_key"

    /**
     * Probes device biometric hardware availability and enrollment status
     * using BiometricManager.
     */
    fun checkHardwareStatus(context: Context): BiometricHardwareStatus {
        return try {
            val biometricManager = BiometricManager.from(context)
            val authenticators = Authenticators.BIOMETRIC_STRONG or Authenticators.BIOMETRIC_WEAK
            when (biometricManager.canAuthenticate(authenticators)) {
                BiometricManager.BIOMETRIC_SUCCESS -> BiometricHardwareStatus.READY
                BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> BiometricHardwareStatus.NO_HARDWARE
                BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BiometricHardwareStatus.HARDWARE_UNAVAILABLE
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricHardwareStatus.NOT_ENROLLED
                BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> BiometricHardwareStatus.SECURITY_UPDATE_REQUIRED
                else -> BiometricHardwareStatus.UNKNOWN
            }
        } catch (_: Throwable) {
            BiometricHardwareStatus.UNKNOWN
        }
    }

    /**
     * Returns true when Class 3 Strong biometrics are enrolled and ready for CryptoObject binding.
     */
    fun isStrongBiometricAvailable(context: Context): Boolean {
        return try {
            BiometricManager.from(context).canAuthenticate(Authenticators.BIOMETRIC_STRONG) ==
                BiometricManager.BIOMETRIC_SUCCESS
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Returns true when OS device credential (PIN/Pattern/Password) is available on API 30+.
     */
    fun isDeviceCredentialAvailable(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false
        return try {
            BiometricManager.from(context).canAuthenticate(Authenticators.DEVICE_CREDENTIAL) ==
                BiometricManager.BIOMETRIC_SUCCESS
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Prepares an AndroidKeyStore AES-256-GCM Cipher wrapped in a BiometricPrompt.CryptoObject
     * for Class 3 Strong biometric verification. Returns null safely if Keystore or Strong
     * biometrics are unavailable on the current device/emulator.
     */
    fun createCryptoObject(): BiometricPrompt.CryptoObject? {
        return try {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            if (!keyStore.containsAlias(BIOMETRIC_KEY_ALIAS)) {
                val keyGenerator = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES,
                    KEYSTORE_PROVIDER
                )
                val specBuilder = KeyGenParameterSpec.Builder(
                    BIOMETRIC_KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .setUserAuthenticationRequired(true)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    specBuilder.setUserAuthenticationParameters(
                        0,
                        KeyProperties.AUTH_BIOMETRIC_STRONG
                    )
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    specBuilder.setInvalidatedByBiometricEnrollment(true)
                }
                keyGenerator.init(specBuilder.build())
                keyGenerator.generateKey()
            }
            val secretKey = keyStore.getKey(BIOMETRIC_KEY_ALIAS, null) as? SecretKey ?: return null
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            BiometricPrompt.CryptoObject(cipher)
        } catch (_: Throwable) {
            // Key invalidated by new biometric enrollment or unsupported keystore; delete & skip cleanly
            try {
                val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
                if (ks.containsAlias(BIOMETRIC_KEY_ALIAS)) {
                    ks.deleteEntry(BIOMETRIC_KEY_ALIAS)
                }
            } catch (_: Throwable) {}
            null
        }
    }

    /**
     * Launches the system BiometricPrompt modal over the current FragmentActivity.
     * Supports Class 3 CryptoObject authentication when available, Class 2 Weak fallback,
     * and OS DEVICE_CREDENTIAL fallback when allowed on Android 11+.
     */
    fun promptBiometrics(
        activity: FragmentActivity,
        title: String = "NexusForce Security Gateway",
        subtitle: String = "Verify Identity to Access Performance Metrics",
        description: String = "Scan fingerprint or verify facial recognition to unlock sensitive financial metrics and live telemetry.",
        negativeButtonText: String = "Use Workstation PIN",
        allowDeviceCredentialFallback: Boolean = false,
        onPromptStarted: () -> Unit = {},
        onSuccess: (BiometricPrompt.AuthenticationResult) -> Unit,
        onError: (errorCode: Int, errString: CharSequence) -> Unit,
        onFailed: () -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess(result)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                onError(errorCode, errString)
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                onFailed()
            }
        }

        val useDeviceCredential = allowDeviceCredentialFallback &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            isDeviceCredentialAvailable(activity)

        val promptInfoBuilder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setDescription(description)
            .setConfirmationRequired(true)

        val biometricPrompt = BiometricPrompt(activity, executor, callback)
        onPromptStarted()

        try {
            if (useDeviceCredential) {
                // Note: AndroidX BiometricPrompt forbids calling setNegativeButtonText when DEVICE_CREDENTIAL is included.
                promptInfoBuilder.setAllowedAuthenticators(
                    Authenticators.BIOMETRIC_STRONG or Authenticators.BIOMETRIC_WEAK or Authenticators.DEVICE_CREDENTIAL
                )
                biometricPrompt.authenticate(promptInfoBuilder.build())
            } else {
                val strongReady = isStrongBiometricAvailable(activity)
                val cryptoObject = if (strongReady) createCryptoObject() else null
                if (cryptoObject != null) {
                    promptInfoBuilder
                        .setAllowedAuthenticators(Authenticators.BIOMETRIC_STRONG)
                        .setNegativeButtonText(negativeButtonText)
                    biometricPrompt.authenticate(promptInfoBuilder.build(), cryptoObject)
                } else {
                    promptInfoBuilder
                        .setAllowedAuthenticators(Authenticators.BIOMETRIC_STRONG or Authenticators.BIOMETRIC_WEAK)
                        .setNegativeButtonText(negativeButtonText)
                    biometricPrompt.authenticate(promptInfoBuilder.build())
                }
            }
        } catch (t: Throwable) {
            onError(-1, t.localizedMessage ?: "Biometric prompt unavailable; use Workstation PIN.")
        }
    }

    fun isCancellationErrorCode(errorCode: Int): Boolean {
        return errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
            errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
            errorCode == BiometricPrompt.ERROR_CANCELED
    }
}
