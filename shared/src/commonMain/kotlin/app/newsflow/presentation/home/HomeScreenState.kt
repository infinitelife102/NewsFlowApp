package app.newsflow.presentation.home

import app.newsflow.domain.models.Article
import app.newsflow.domain.models.Topic
import app.newsflow.domain.models.allTopics

data class HomeScreenState(
    val articles: List<Article> = emptyList(),
    val topic: Topic = Topic.Headlines,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isRefreshing: Boolean = false
) {
    val topics = allTopics
}