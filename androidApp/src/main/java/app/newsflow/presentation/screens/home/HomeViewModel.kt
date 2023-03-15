package app.newsflow.android.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import app.newsflow.domain.models.Article
import app.newsflow.domain.models.Topic
import app.newsflow.domain.repo.NewsRepo
import app.newsflow.domain.usecases.SaveArticleUseCase
import app.newsflow.presentation.home.CommonHomeViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    newsRepo: NewsRepo,
    savedArticleUseCase: SaveArticleUseCase
) : ViewModel() {

    private val viewModel = CommonHomeViewModel(newsRepo, savedArticleUseCase, viewModelScope)

    val uiState = viewModel.uiState
    fun onTopicChange(topic: Topic) = viewModel.onTopicChange(topic)

    fun onSaveClick(article: Article) = viewModel.onSavePress(article)

    fun onRefresh() = viewModel.onRefresh()

    fun onDateSelected(date: String) = viewModel.onDateSelected(date)

    fun clearDateSelection() = viewModel.clearDateSelection()
}