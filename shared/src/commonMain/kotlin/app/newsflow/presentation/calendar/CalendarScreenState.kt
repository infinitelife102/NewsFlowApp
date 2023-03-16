package app.newsflow.presentation.calendar

import app.newsflow.domain.models.Article

data class CalendarScreenState(
    val selectedDate: String? = null,
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
