package com.enterprise.news.core.domain.usecase

import com.enterprise.news.core.domain.repository.ArticleRepository
import com.enterprise.news.core.model.Article
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveArticlesUseCase @Inject constructor(
    private val repository: ArticleRepository,
) {
    operator fun invoke(): Flow<List<Article>> = repository.observeArticles()
}

class ObserveBookmarksUseCase @Inject constructor(
    private val repository: ArticleRepository,
) {
    operator fun invoke(): Flow<List<Article>> = repository.observeBookmarks()
}

class ObserveArticleUseCase @Inject constructor(
    private val repository: ArticleRepository,
) {
    operator fun invoke(id: Long): Flow<Article?> = repository.observeArticle(id)
}

class RefreshArticlesUseCase @Inject constructor(
    private val repository: ArticleRepository,
) {
    suspend operator fun invoke(): Result<Unit> = repository.refresh()
}

class ToggleBookmarkUseCase @Inject constructor(
    private val repository: ArticleRepository,
) {
    suspend operator fun invoke(article: Article) {
        repository.setBookmarked(article.id, bookmarked = !article.isBookmarked)
    }
}
