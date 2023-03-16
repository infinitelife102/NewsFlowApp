package app.newsflow.presentation.calendar

import app.newsflow.domain.models.Article
import app.newsflow.domain.repo.NewsRepo
import app.newsflow.domain.usecases.SaveArticleUseCase
import app.newsflow.utils.flows.toCommonStateFlow
import app.newsflow.utils.flows.toStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CommonCalendarViewModel(
    private val newsRepo: NewsRepo,
    private val saveArticleUseCase: SaveArticleUseCase,
    scope: CoroutineScope?
) {
    private val viewModelScope = scope ?: CoroutineScope(Dispatchers.Main)

    private val selectedDate = MutableStateFlow<String?>(null)
    private val articles = MutableStateFlow<List<Article>>(emptyList())
    private val isLoading = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    val uiState = combine(
        selectedDate,
        articles,
        isLoading,
        error
    ) { date, list, loading, err ->
        CalendarScreenState(
            selectedDate = date,
            articles = list,
            isLoading = loading,
            error = err
        )
    }
        .toStateFlow(viewModelScope, CalendarScreenState())
        .toCommonStateFlow()

    fun onDateSelected(date: String) {
        selectedDate.update { date }
        error.update { null }
        loadNewsForDate(date)
    }

    fun onSavePress(article: Article) = viewModelScope.launch {
        saveArticleUseCase(article)
    }

    fun clearSelection() {
        selectedDate.update { null }
        articles.update { emptyList() }
        error.update { null }
    }

    private fun loadNewsForDate(date: String) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val result = newsRepo.getNewsByDate(date)
                articles.value = result
            } catch (e: Exception) {
                val msg = e.message?.lowercase() ?: ""
                error.value = when {
                    msg.contains("illegal") || msg.contains("parameter") || msg.contains("invalid") ->
                        "This date may not be supported. Try a recent date (e.g. within the last month)."
                    msg.contains("rate") || msg.contains("limit") -> "Too many requests. Please try again later."
                    else -> "Could not load news for this date. Try another date."
                }
                articles.value = emptyList()
            } finally {
                isLoading.value = false
            }
        }
    }
}
