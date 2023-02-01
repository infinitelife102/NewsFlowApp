package app.newsflow.presentation.articleDetail

import app.newsflow.domain.models.Article
import app.newsflow.domain.repo.SavedNewsRepo
import app.newsflow.domain.usecases.SaveArticleUseCase
import app.newsflow.utils.DateTimeUtil
import app.newsflow.utils.flows.toCommonStateFlow
import app.newsflow.utils.flows.toStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch

class CommonArticleDetailViewModel(
    article: Article,
    private val saveArticleUseCase: SaveArticleUseCase,
    savedNewsRepo: SavedNewsRepo,
    scope: CoroutineScope? = null
) {

    private val viewModelScope = scope ?: CoroutineScope(Dispatchers.Main)

    private val saved = savedNewsRepo.savedArticle.mapLatest { savedList ->
        savedList.find { it.url == article.url }?.saved
    }

    private val _article = saved.mapLatest {
        article.copy(saved = it)
    }.toStateFlow(viewModelScope, article)

    val uiState = _article
        .map {
            ArticleDetailScreenState(
                image = it.urlToImage,
                url = it.url,
                title = it.title,
                description = it.description,
                content = it.description,
                timeStamp = DateTimeUtil.formatDateTime(it.timeStamp),
                isSaved = it.saved?.isSaved == true
            )
        }
        .toStateFlow(viewModelScope, ArticleDetailScreenState())
        .toCommonStateFlow()

    fun toggleSave() = viewModelScope.launch {
        saveArticleUseCase(_article.value)
    }
}