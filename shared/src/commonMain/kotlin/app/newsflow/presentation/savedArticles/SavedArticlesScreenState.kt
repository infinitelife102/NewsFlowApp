package app.newsflow.presentation.savedArticles

import app.newsflow.domain.models.Article

data class SavedArticlesScreenState(
    val articles: List<Article> = emptyList()
)
