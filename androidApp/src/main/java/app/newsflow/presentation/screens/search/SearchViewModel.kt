package app.newsflow.android.presentation.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import app.newsflow.domain.models.Article
import app.newsflow.domain.repo.NewsRepo
import app.newsflow.domain.repo.SavedNewsRepo
import app.newsflow.domain.usecases.SaveArticleUseCase
import app.newsflow.presentation.search.CommonSearchViewModel
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    newsRepo: NewsRepo,
    savedNewsRepo: SavedNewsRepo,
    saveArticleUseCase: SaveArticleUseCase
) : ViewModel() {

    private val viewModel = CommonSearchViewModel(
        newsRepo = newsRepo,
        savedNewsRepo = savedNewsRepo,
        saveArticleUseCase = saveArticleUseCase,
        scope = viewModelScope
    )

    val uiState = viewModel.uiState

    fun onSearchQueryChange(query: String) = viewModel.onSearchQueryChanged(query)

    fun onSaveToggled(article: Article) = viewModel.onSaveToggled(article)
}