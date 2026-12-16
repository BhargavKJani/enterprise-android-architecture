package com.enterprise.news.feature.bookmarks.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.enterprise.news.feature.bookmarks.BookmarksRoute

const val BOOKMARKS_ROUTE = "bookmarks"

fun NavGraphBuilder.bookmarksScreen(onArticleClick: (Long) -> Unit) {
    composable(route = BOOKMARKS_ROUTE) {
        BookmarksRoute(onArticleClick = onArticleClick)
    }
}
