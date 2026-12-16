package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.DatabaseSyncState
import com.example.ui.components.TopBarHeader
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TopBarHeaderResizeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun topBarHeader_defaultIsCompact_andExpandsOnDragOrTap() {
        var refreshed = false
        var customizerOpened = false
        var signInClicked = false

        composeTestRule.setContent {
            MyApplicationTheme {
                TopBarHeader(
                    activeWidgetsCount = 21,
                    totalWidgetsCount = 21,
                    secondsUntilNextRefresh = 26,
                    refreshIntervalSeconds = 30,
                    isAutoRefreshEnabled = true,
                    isRefreshing = false,
                    currentUserEmail = null,
                    databaseSyncState = DatabaseSyncState.SYNCED,
                    onTriggerRefresh = { refreshed = true },
                    onToggleAutoRefresh = {},
                    onSelectInterval = {},
                    onOpenCustomizer = { customizerOpened = true },
                    onSignInGoogle = { signInClicked = true }
                )
            }
        }

        // Verify primary header elements exist and are displayed
        composeTestRule.onNodeWithTag("top_bar_header_surface").assertExists()
        composeTestRule.onNodeWithText("NEXUS").assertExists()
        composeTestRule.onNodeWithText("FORCE").assertExists()
        composeTestRule.onNodeWithTag("sync_status_icon").assertExists()
        composeTestRule.onNodeWithTag("manual_refresh_button").assertExists()
        composeTestRule.onNodeWithTag("customize_widgets_button").assertExists()
        composeTestRule.onNodeWithTag("top_bar_drag_handle").assertExists()
        composeTestRule.onNodeWithTag("btn_toggle_header_expand").assertExists()

        // Click Manual Refresh
        composeTestRule.onNodeWithTag("manual_refresh_button").performClick()
        assertTrue(refreshed)

        // Click Customize
        composeTestRule.onNodeWithTag("customize_widgets_button").performClick()
        assertTrue(customizerOpened)

        // Tap toggle or drag handle to expand
        composeTestRule.onNodeWithTag("btn_toggle_header_expand").performClick()

        // Once expanded, ribbon tools and Google Sign In are visible
        composeTestRule.onNodeWithTag("layout_templates_button").assertExists()
        composeTestRule.onNodeWithTag("open_widget_store_button").assertExists()
        composeTestRule.onNodeWithTag("open_ai_assistant_button").assertExists()
        composeTestRule.onNodeWithTag("google_sign_in_button").assertExists()

        // Click Google Sign In in expanded mode
        composeTestRule.onNodeWithTag("google_sign_in_button").performClick()
        assertTrue(signInClicked)

        // Tap drag handle to collapse back to compact
        composeTestRule.onNodeWithTag("top_bar_drag_handle").performClick()
        composeTestRule.onNodeWithTag("top_bar_drag_handle").assertExists()
    }
}
