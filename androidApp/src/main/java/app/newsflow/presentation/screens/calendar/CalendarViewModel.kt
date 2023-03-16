package app.newsflow.android.presentation.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import app.newsflow.domain.models.Article
import app.newsflow.domain.repo.NewsRepo
import app.newsflow.domain.usecases.SaveArticleUseCase
import app.newsflow.presentation.calendar.CommonCalendarViewModel
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    newsRepo: NewsRepo,
    saveArticleUseCase: SaveArticleUseCase
) : ViewModel() {

    private val viewModel = CommonCalendarViewModel(newsRepo, saveArticleUseCase, viewModelScope)

    val uiState = viewModel.uiState

    fun onDateSelected(date: String) = viewModel.onDateSelected(date)

    fun onSaveClick(article: Article) = viewModel.onSavePress(article)

    fun clearSelection() = viewModel.clearSelection()
}
