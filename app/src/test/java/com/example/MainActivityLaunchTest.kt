package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityLaunchTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunchesAndNavigatesAllTabs() {
        composeTestRule.onNodeWithTag("splash_screen").assertExists().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_home").assertExists()
        composeTestRule.onNodeWithTag("nav_events").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_ranks").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_wallet").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_profile").performClick()
        composeTestRule.waitForIdle()
    }
}
