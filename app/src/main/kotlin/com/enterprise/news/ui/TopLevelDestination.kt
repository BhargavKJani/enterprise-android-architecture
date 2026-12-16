package com.enterprise.news.ui

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.enterprise.news.R
import com.enterprise.news.core.designsystem.icon.NewsIcons
import com.enterprise.news.feature.bookmarks.navigation.BOOKMARKS_ROUTE
import com.enterprise.news.feature.feed.navigation.FEED_ROUTE

/** Destinations shown in the bottom navigation bar. */
enum class TopLevelDestination(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    @StringRes val labelRes: Int,
) {
    FEED(
        route = FEED_ROUTE,
        selectedIcon = NewsIcons.Feed,
        unselectedIcon = NewsIcons.FeedOutlined,
        labelRes = R.string.nav_feed,
    ),
    BOOKMARKS(
        route = BOOKMARKS_ROUTE,
        selectedIcon = NewsIcons.Bookmark,
        unselectedIcon = NewsIcons.BookmarkBorder,
        labelRes = R.string.nav_bookmarks,
    ),
}
