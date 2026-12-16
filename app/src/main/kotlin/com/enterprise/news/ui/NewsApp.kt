package com.enterprise.news.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.enterprise.news.feature.article.navigation.articleScreen
import com.enterprise.news.feature.article.navigation.navigateToArticle
import com.enterprise.news.feature.bookmarks.navigation.bookmarksScreen
import com.enterprise.news.feature.feed.navigation.FEED_ROUTE
import com.enterprise.news.feature.feed.navigation.feedScreen

/**
 * App shell: owns the NavController and the bottom bar. Features know nothing about each other;
 * this is the only place where they are wired together.
 */
@Composable
fun NewsApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = TopLevelDestination.entries.any { it.route == currentRoute }

    Scaffold(
        modifier = modifier,
        // Insets are handled by each feature's own Scaffold and by the NavigationBar.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NewsBottomBar(
                    currentRoute = currentRoute,
                    onDestinationClick = { destination -> navController.navigateToTopLevel(destination) },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = FEED_ROUTE,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
            feedScreen(onArticleClick = { id -> navController.navigateToArticle(id) })
            bookmarksScreen(onArticleClick = { id -> navController.navigateToArticle(id) })
            articleScreen(onBackClick = { navController.popBackStack() })
        }
    }
}

@Composable
private fun NewsBottomBar(
    currentRoute: String?,
    onDestinationClick: (TopLevelDestination) -> Unit,
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { destination ->
            val selected = currentRoute == destination.route
            NavigationBarItem(
                selected = selected,
                onClick = { onDestinationClick(destination) },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = null,
                    )
                },
                label = { Text(stringResource(destination.labelRes)) },
            )
        }
    }
}

private fun NavController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
