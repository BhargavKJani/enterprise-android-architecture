package com.enterprise.news

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** End-to-end smoke test: real Compose UI, real ViewModels, real Room, fake network. */
@HiltAndroidTest
class AppSmokeTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    private fun waitForFeed() {
        composeRule.waitUntil(timeoutMillis = FEED_TIMEOUT_MILLIS) {
            composeRule.onAllNodesWithText("Rocket test flight").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun feedShowsArticlesFromTheNetwork() {
        waitForFeed()

        composeRule.onNodeWithText("Rocket test flight").assertIsDisplayed()
        composeRule.onNodeWithText("Lunar lander update").assertIsDisplayed()
    }

    @Test
    fun bookmarkedArticleAppearsInBookmarksTab() {
        waitForFeed()

        composeRule.onAllNodesWithContentDescription("Add bookmark")[0].performClick()
        composeRule.onNodeWithText("Bookmarks").performClick()

        composeRule.onNodeWithText("Rocket test flight").assertIsDisplayed()
    }

    private companion object {
        const val FEED_TIMEOUT_MILLIS = 10_000L
    }
}
