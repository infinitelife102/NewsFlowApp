package app.newsflow.android.presentation.screens.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import app.newsflow.domain.models.Article
import app.newsflow.domain.repo.SavedNewsRepo
import app.newsflow.domain.usecases.SaveArticleUseCase
import app.newsflow.presentation.savedArticles.CommonSavedArticlesViewModel
import javax.inject.Inject

@HiltViewModel
class SavedArticlesViewModel @Inject constructor(
    savedNewsRepo: SavedNewsRepo,
    saveArticleUseCase: SaveArticleUseCase,
) : ViewModel() {

    private val viewModel = CommonSavedArticlesViewModel(
        saveArticleUseCase = saveArticleUseCase,
        savedNewsRepo = savedNewsRepo,
        scope = viewModelScope
    )

    val uiState = viewModel.uiState

    fun onSaveToggled(article: Article) = viewModel.onSaveToggled(article)
}