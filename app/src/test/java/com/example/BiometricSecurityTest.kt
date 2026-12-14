package com.example

import android.content.Context
import android.view.WindowManager
import androidx.biometric.BiometricPrompt
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.BiometricAuthState
import com.example.data.BiometricPreferencesStore
import com.example.data.BiometricSecurityConfig
import com.example.ui.NexusDashboardViewModel
import com.example.ui.components.BiometricSecurityGateway
import com.example.ui.components.BiometricSettingsDialog
import com.example.ui.theme.MyApplicationTheme
import com.example.util.BiometricAuthHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BiometricSecurityTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun biometricPreferencesAndBackgroundRelock_workAcrossLaunchLifecycle() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Reset prefs to defaults
        BiometricPreferencesStore.saveEnabled(context, true)
        BiometricPreferencesStore.saveMaskFinancials(context, true)
        BiometricPreferencesStore.saveReLockOnBackground(context, true)

        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        vm.loadBiometricPreferences(context)
        assertTrue(vm.uiState.value.biometricSecurity.isBiometricSecurityEnabled)
        assertTrue(vm.uiState.value.biometricSecurity.reLockOnBackground)
        assertTrue(vm.uiState.value.isLockedByBiometrics)

        // Prompting state protects against premature background lock
        vm.onBiometricPromptOpened()
        assertEquals(BiometricAuthState.PROMPTING, vm.uiState.value.biometricSecurity.authState)
        vm.onAppBackgrounded()
        assertEquals(BiometricAuthState.PROMPTING, vm.uiState.value.biometricSecurity.authState)

        // User dismissal reverts cleanly to LOCKED without incrementing failed attempt counter
        val initialFailures = vm.uiState.value.biometricSecurity.failedAttemptsCount
        vm.onBiometricAuthError(BiometricPrompt.ERROR_NEGATIVE_BUTTON, "Use PIN")
        assertEquals(BiometricAuthState.LOCKED, vm.uiState.value.biometricSecurity.authState)
        assertEquals(initialFailures, vm.uiState.value.biometricSecurity.failedAttemptsCount)

        // Hardware error increments failed attempt counter
        vm.onBiometricAuthError(BiometricPrompt.ERROR_LOCKOUT, "Too many attempts")
        assertEquals(BiometricAuthState.ERROR, vm.uiState.value.biometricSecurity.authState)
        assertEquals(initialFailures + 1, vm.uiState.value.biometricSecurity.failedAttemptsCount)

        // Successful biometric auth unlocks dashboard and records verification method
        vm.onBiometricAuthSuccess("Class 3 Strong Keystore CryptoObject Verified")
        assertFalse(vm.uiState.value.isLockedByBiometrics)
        assertEquals(BiometricAuthState.AUTHENTICATED, vm.uiState.value.biometricSecurity.authState)
        assertEquals("Class 3 Strong Keystore CryptoObject Verified", vm.uiState.value.biometricSecurity.lastAuthMethod)

        // Backgrounding re-locks automatically when reLockOnBackground is enabled
        vm.onAppBackgrounded()
        assertTrue(vm.uiState.value.isLockedByBiometrics)
        assertEquals(BiometricAuthState.LOCKED, vm.uiState.value.biometricSecurity.authState)

        // Turning off reLockOnBackground persists and skips background re-lock
        vm.onBiometricAuthSuccess()
        vm.toggleReLockOnBackground(false, context)
        vm.onAppBackgrounded()
        assertFalse(vm.uiState.value.isLockedByBiometrics)

        // Disabling biometric protection on launch persists for fresh ViewModels
        vm.toggleBiometricSecurityEnabled(false, context)
        val freshVm = NexusDashboardViewModel()
        freshVm.stopTimersForTesting()
        freshVm.loadBiometricPreferences(context)
        assertFalse(freshVm.uiState.value.biometricSecurity.isBiometricSecurityEnabled)
        assertFalse(freshVm.uiState.value.isLockedByBiometrics)

        // Restore clean defaults
        BiometricPreferencesStore.saveEnabled(context, true)
        BiometricPreferencesStore.saveMaskFinancials(context, true)
        BiometricPreferencesStore.saveReLockOnBackground(context, true)
    }

    @Test
    fun biometricAuthHelper_identifiesCancellationErrorCodes() {
        assertTrue(BiometricAuthHelper.isCancellationErrorCode(BiometricPrompt.ERROR_NEGATIVE_BUTTON))
        assertTrue(BiometricAuthHelper.isCancellationErrorCode(BiometricPrompt.ERROR_USER_CANCELED))
        assertTrue(BiometricAuthHelper.isCancellationErrorCode(BiometricPrompt.ERROR_CANCELED))
        assertFalse(BiometricAuthHelper.isCancellationErrorCode(BiometricPrompt.ERROR_HW_UNAVAILABLE))
    }

    @Test
    fun biometricSecurityGateway_triggersBiometricPromptAndPinUnlock() {
        var biometricTriggered = false
        var unlockedPin = ""

        composeTestRule.setContent {
            MyApplicationTheme {
                BiometricSecurityGateway(
                    config = BiometricSecurityConfig(),
                    onTriggerBiometricPrompt = { biometricTriggered = true },
                    onUnlockWithPin = { pin ->
                        unlockedPin = pin
                        pin == "2026"
                    }
                )
            }
        }

        composeTestRule.onNodeWithTag("biometric_security_gateway").assertIsDisplayed()
        composeTestRule.onNodeWithText("ANDROIDX BIOMETRIC GATEWAY").assertIsDisplayed()
        composeTestRule.onNodeWithTag("biometric_unlock_button").performScrollTo().performClick()
        assertTrue("Expected biometric prompt trigger", biometricTriggered)

        composeTestRule.onNodeWithTag("biometric_fallback_pin_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("workstation_pin_input").performScrollTo().performTextInput("2026")
        assertEquals("2026", unlockedPin)
    }

    @Test
    fun biometricSettingsDialog_displaysTogglesAndTriggersLockNow() {
        var lockNowClicked = false
        var relockToggledTo: Boolean? = null

        composeTestRule.setContent {
            MyApplicationTheme {
                BiometricSettingsDialog(
                    config = BiometricSecurityConfig(
                        authState = BiometricAuthState.AUTHENTICATED,
                        lastAuthMethod = "Class 3 Strong Keystore CryptoObject Verified"
                    ),
                    onDismiss = {},
                    onToggleBiometricSecurity = {},
                    onToggleMaskFinancials = {},
                    onToggleReLockOnBackground = { relockToggledTo = it },
                    onLockNow = { lockNowClicked = true },
                    onTriggerVerifyPrompt = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("biometric_settings_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_relock_background_switch").performScrollTo().performClick()
        assertEquals(false, relockToggledTo)

        composeTestRule.onNodeWithTag("lock_dashboard_now_button").performScrollTo().performClick()
        assertTrue("Expected lock now button to invoke callback", lockNowClicked)
    }

    @Test
    fun mainActivity_launchesWithoutFlagSecureBlackout() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        val hasFlagSecure = (activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE) != 0
        assertFalse("Window must not set FLAG_SECURE so Streaming Emulator renders visibly", hasFlagSecure)
        controller.pause().stop().destroy()
    }
}
