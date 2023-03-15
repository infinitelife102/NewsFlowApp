package app.newsflow.presentation.home

import app.newsflow.domain.models.Article
import app.newsflow.domain.models.Topic
import app.newsflow.domain.models.allTopics
import app.newsflow.domain.repo.NewsRepo
import app.newsflow.domain.usecases.SaveArticleUseCase
import app.newsflow.utils.flows.enableLoading
import app.newsflow.utils.flows.toCommonStateFlow
import app.newsflow.utils.flows.toStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

class CommonHomeViewModel(
    private val newsRepo: NewsRepo,
    private val saveArticleUseCase: SaveArticleUseCase,
    scope: CoroutineScope?
) {
    private val viewModelScope = scope ?: CoroutineScope(Dispatchers.Main)

    private val topic = MutableStateFlow<Topic>(Topic.Headlines)

    private val isLoading = MutableStateFlow(false)
    private val isRefreshing = MutableStateFlow(false)
    private val isLoadingDate = MutableStateFlow(false)

    private val error = MutableStateFlow<String?>(null)
    private val selectedDate = MutableStateFlow<String?>(null)
    private val dateArticles = MutableStateFlow<Map<Topic, List<Article>>>(emptyMap())

    private val news = topic.flatMapLatest { topic ->
        newsRepo.articles.map { it.filter { it.topic == topic } }
    }

    val baseState = combine(
        topic,
        isLoading,
        news,
        error,
        isRefreshing
    ) { t, loading, articles, err, refreshing ->
        HomeScreenState(
            articles = articles,
            topic = t,
            isLoading = loading,
            error = err,
            isRefreshing = refreshing
        )
    }

    val uiState = combine(
        baseState,
        selectedDate,
        dateArticles,
        isLoadingDate
    ) { base, date, byTopic, loadingDate ->
        val displayArticles = date?.let { byTopic[base.topic].orEmpty() } ?: base.articles
        base.copy(
            articles = displayArticles,
            selectedDate = date,
            dateArticles = byTopic,
            isLoadingDate = loadingDate
        )
    }
        .toStateFlow(viewModelScope, HomeScreenState())
        .toCommonStateFlow()

    init {
        fetchAllArticles()
    }

    private fun fetchAllArticles() = flow { emit(newsRepo.fetchAllArticles()) }
        .enableLoading(isLoading)
        .launchIn(viewModelScope)

    fun onTopicChange(topic: Topic) {
        this.topic.update { topic }
    }

    fun onSavePress(article: Article) = viewModelScope.launch {
        saveArticleUseCase(article)
    }

    fun onRefresh() {
        if (selectedDate.value != null) {
            loadNewsForDate(selectedDate.value!!)
        } else {
            flow { emit(newsRepo.fetchTopHeadlines(topic = topic.value)) }
                .enableLoading(isRefreshing)
                .launchIn(viewModelScope)
        }
    }

    fun onDateSelected(date: String) {
        error.update { null }
        selectedDate.update { date }
        loadNewsForDate(date)
    }

    fun clearDateSelection() {
        selectedDate.update { null }
        dateArticles.update { emptyMap() }
    }

    private fun loadNewsForDate(date: String) {
        viewModelScope.launch {
            isLoadingDate.value = true
            try {
                supervisorScope {
                    val map = allTopics.associateWith { topic ->
                        async { newsRepo.getNewsByDateByTopic(date, topic) }
                    }.mapValues { it.value.await() }
                    dateArticles.value = map
                }
            } catch (e: Exception) {
                error.value = e.message ?: "Failed to load news for this date"
                dateArticles.value = emptyMap()
            } finally {
                isLoadingDate.value = false
            }
        }
    }
}