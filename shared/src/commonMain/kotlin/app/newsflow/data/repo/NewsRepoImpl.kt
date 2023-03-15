package app.newsflow.data.repo

import app.newsflow.data.local.ArticleLocalDataSource
import app.newsflow.data.models.mapper.toArticlesEntities
import app.newsflow.data.models.remote.ArticleDto
import app.newsflow.data.remote.dataSource.location.LocationDataSource
import app.newsflow.data.remote.dataSource.news.NewsRemoteDataSource
import app.newsflow.domain.mappers.toArticle
import app.newsflow.domain.mappers.toArticles
import app.newsflow.domain.models.Article
import app.newsflow.domain.models.Topic
import app.newsflow.domain.models.allTopics
import app.newsflow.domain.repo.NewsRepo
import app.newsflow.domain.repo.SavedNewsRepo
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.supervisorScope

class NewsRepoImpl(
    private val dataSource: NewsRemoteDataSource,
    private val localDataSource: ArticleLocalDataSource,
    private val savedArticleRepo: SavedNewsRepo
) : NewsRepo {

    override val articles = combine(
        localDataSource.articles,
        savedArticleRepo.savedArticle
    ) { articles, saved ->
        val savedMap = saved.associate { it.url to it.saved!! }
        articles.toArticles(savedMap)
    }

    override suspend fun fetchAllArticles() {
        supervisorScope {
            allTopics
                .map { async { fetchTopHeadlines(it as Topic) } }
                .awaitAll()
        }
    }

    override suspend fun fetchTopHeadlines(topic: Topic) {
        dataSource.getTopHeadlines(getCountry(), topic.topic).also { reSaveArticles(it, topic) }
    }

    private suspend fun reSaveArticles(articles: List<ArticleDto>, topic: Topic) {
        localDataSource.deleteArticleByTopic(topic.topic)
        localDataSource.insertArticles(articles.toArticlesEntities(topic))
    }

    override suspend fun getArticleByUrl(url: String): Article {
        return localDataSource.getArticleByUrl(url).let {
            it.toArticle(saved = savedArticleRepo.getSaved(it))
        }
    }

    override suspend fun searchNews(query: String): List<Article> {
        return dataSource.getNewsByQuery(query).map { it.toArticle() }
    }

    override suspend fun getNewsByDate(date: String): List<Article> {
        return dataSource.getNewsByDate(date).map { it.toArticle() }
    }

    override suspend fun getNewsByDateByTopic(date: String, topic: Topic): List<Article> {
        return dataSource.getNewsByDateForTopic(date, topic).map { it.toArticle(topic) }
    }

    private suspend fun getCountry() = LocationDataSource.fetchLocation()?.countryCode?.lowercase() ?: "in"
}
