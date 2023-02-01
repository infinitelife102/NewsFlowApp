package app.newsflow.android.presentation.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import app.newsflow.android.presentation.screens.navigation.Screens
import app.newsflow.domain.models.Article
import app.newsflow.domain.repo.SavedNewsRepo
import app.newsflow.domain.usecases.SaveArticleUseCase
import app.newsflow.presentation.articleDetail.CommonArticleDetailViewModel
import app.newsflow.utils.serialize.JsonSerializer
import javax.inject.Inject

@HiltViewModel
class ArticleDetailViewModel @Inject constructor(
    savedNewsRepo: SavedNewsRepo,
    savedArticleUseCase: SaveArticleUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val article: Article? = savedStateHandle.get<String>(Screens.ArticleDetail.articleArg)
        ?.let(JsonSerializer::deserialize)

    private val viewModel = CommonArticleDetailViewModel(
        article = article!!,
        scope = viewModelScope,
        savedNewsRepo = savedNewsRepo,
        saveArticleUseCase = savedArticleUseCase
    )

    val uiState = viewModel.uiState

    fun toggleSave() = viewModel.toggleSave()
}