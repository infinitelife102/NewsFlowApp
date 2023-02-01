package app.newsflow.presentation.search

import app.newsflow.domain.models.Article

data class SearchScreenState(
    val searchQuery:String = "",
    val articles:List<Article> = emptyList(),
    val error:String? = null,
    val isLoading:Boolean = false
)
