package com.enterprise.news.feature.feed

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.enterprise.news.core.designsystem.theme.NewsTheme
import com.enterprise.news.core.testing.testArticle
import com.enterprise.news.core.ui.OFFLINE_BANNER_TAG
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FeedScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val events = mutableListOf<FeedEvent>()
    private val clickedArticleIds = mutableListOf<Long>()

    private fun show(state: FeedUiState) {
        composeRule.setContent {
            NewsTheme(dynamicColor = false) {
                FeedScreen(
                    state = state,
                    snackbarHostState = SnackbarHostState(),
                    onEvent = { events += it },
                    onArticleClick = { clickedArticleIds += it },
                )
            }
        }
    }

    @Test
    fun `shows the article list`() {
        val articles = listOf(testArticle(1, "First story"), testArticle(2, "Second story"))
        show(FeedUiState(articles = articles, isLoading = false))

        composeRule.onNodeWithTag(FEED_LIST_TAG).assertIsDisplayed()
        composeRule.onNodeWithText("First story").assertIsDisplayed()
        composeRule.onNodeWithText("Second story").assertIsDisplayed()
    }

    @Test
    fun `shows the offline banner when offline`() {
        show(FeedUiState(articles = listOf(testArticle(1)), isLoading = false, isOffline = true))

        composeRule.onNodeWithTag(OFFLINE_BANNER_TAG).assertIsDisplayed()
    }

    @Test
    fun `tapping an article reports its id`() {
        show(FeedUiState(articles = listOf(testArticle(7, "Tap me")), isLoading = false))

        composeRule.onNodeWithText("Tap me").performClick()

        assertEquals(listOf(7L), clickedArticleIds)
    }

    @Test
    fun `tapping the bookmark button sends a toggle event`() {
        val article = testArticle(3, "Bookmark me")
        show(FeedUiState(articles = listOf(article), isLoading = false))

        composeRule.onAllNodesWithContentDescription("Add bookmark")[0].performClick()

        assertEquals(listOf<FeedEvent>(FeedEvent.ToggleBookmark(article)), events)
    }

    @Test
    fun `empty state offers a retry`() {
        show(FeedUiState(articles = emptyList(), isLoading = false))

        composeRule.onNodeWithText("No articles yet").assertIsDisplayed()
        composeRule.onNodeWithText("Try again").performClick()

        assertEquals(listOf<FeedEvent>(FeedEvent.Refresh), events)
    }
}
