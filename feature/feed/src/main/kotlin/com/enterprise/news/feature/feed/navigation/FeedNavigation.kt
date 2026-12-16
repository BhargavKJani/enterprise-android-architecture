package com.enterprise.news.feature.feed.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.enterprise.news.feature.feed.FeedRoute

const val FEED_ROUTE = "feed"

fun NavGraphBuilder.feedScreen(onArticleClick: (Long) -> Unit) {
    composable(route = FEED_ROUTE) {
        FeedRoute(onArticleClick = onArticleClick)
    }
}
