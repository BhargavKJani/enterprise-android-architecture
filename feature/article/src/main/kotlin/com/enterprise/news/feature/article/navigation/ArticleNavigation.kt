package com.enterprise.news.feature.article.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.enterprise.news.feature.article.ArticleRoute

const val ARTICLE_ID_ARG = "articleId"
const val ARTICLE_ROUTE = "article/{$ARTICLE_ID_ARG}"

fun NavController.navigateToArticle(articleId: Long) {
    navigate("article/$articleId")
}

fun NavGraphBuilder.articleScreen(onBackClick: () -> Unit) {
    composable(
        route = ARTICLE_ROUTE,
        arguments = listOf(navArgument(ARTICLE_ID_ARG) { type = NavType.LongType }),
    ) {
        ArticleRoute(onBackClick = onBackClick)
    }
}
