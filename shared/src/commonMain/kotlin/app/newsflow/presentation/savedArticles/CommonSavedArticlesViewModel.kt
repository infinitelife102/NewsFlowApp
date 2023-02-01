package app.newsflow.presentation.savedArticles

import app.newsflow.domain.models.Article
import app.newsflow.domain.repo.SavedNewsRepo
import app.newsflow.domain.usecases.SaveArticleUseCase
import app.newsflow.utils.flows.toCommonStateFlow
import app.newsflow.utils.flows.toStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch

class CommonSavedArticlesViewModel(
    private val savedNewsRepo: SavedNewsRepo,
    private val saveArticleUseCase: SaveArticleUseCase,
    scope: CoroutineScope? = null
) {

    private val viewModelScope = scope ?: CoroutineScope(Dispatchers.Main)

    private val savedArticles = savedNewsRepo.savedArticle

    val uiState = savedArticles.mapLatest {
        SavedArticlesScreenState(articles = it)
    }
        .toStateFlow(viewModelScope, SavedArticlesScreenState())
        .toCommonStateFlow()

    fun onSaveToggled(article: Article) = viewModelScope.launch {
        saveArticleUseCase(article)
    }
}