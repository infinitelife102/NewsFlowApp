package app.newsflow.domain.repo

import app.newsflow.domain.models.Article
import app.newsflow.domain.models.Topic
import kotlinx.coroutines.flow.Flow

interface NewsRepo {

    val articles: Flow<List<Article>>

    suspend fun fetchAllArticles()

    suspend fun fetchTopHeadlines(topic: Topic)

    suspend fun getArticleByUrl(url: String): Article

    suspend fun searchNews(query: String): List<Article>

    suspend fun getNewsByDate(date: String): List<Article>

    suspend fun getNewsByDateByTopic(date: String, topic: Topic): List<Article>
}