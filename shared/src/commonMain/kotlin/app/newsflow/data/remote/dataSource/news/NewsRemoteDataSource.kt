package app.newsflow.data.remote.dataSource.news

import app.newsflow.data.models.remote.ArticleDto
import app.newsflow.data.models.remote.NewsResponse
import app.newsflow.data.remote.dataSource.RemoteDataSource
import app.newsflow.domain.models.Topic

class NewsRemoteDataSource : RemoteDataSource() {

    companion object {
        private const val TOP_HEADLINE = "top-headlines"
        private const val EVERYTHING = "everything"
    }

    suspend fun getTopHeadlines(
        country: String,
        category:String,
    ) = get<NewsResponse>(TOP_HEADLINE) {
        url {
            parameters.append("country", country)
            if(category != Topic.Headlines.topic)
                parameters.append("category", category)
        }
    }.articles

    suspend fun getNewsByQuery(
        query: String
    ) = get<NewsResponse>(EVERYTHING) {
        url { parameters.append("q", query) }
    }.articles

    /**
     * Fetches news for a given date using the Everything endpoint.
     * @param date ISO date string "yyyy-MM-dd"
     */
    suspend fun getNewsByDate(date: String): List<ArticleDto> =
        get<NewsResponse>(EVERYTHING) {
            url {
                parameters.append("q", "news")
                parameters.append("from", date)
                parameters.append("to", date)
                parameters.append("sortBy", "publishedAt")
                parameters.append("language", "en")
            }
        }.articles

    /**
     * Fetches news for a given date and topic (for Home screen: Headlines, Sports, Business, etc.).
     */
    suspend fun getNewsByDateForTopic(date: String, topic: Topic): List<ArticleDto> =
        get<NewsResponse>(EVERYTHING) {
            url {
                val query = when (topic.topic) {
                    Topic.Headlines.topic -> "news"
                    else -> topic.topic.lowercase()
                }
                parameters.append("q", query)
                parameters.append("from", date)
                parameters.append("to", date)
                parameters.append("sortBy", "publishedAt")
                parameters.append("language", "en")
            }
        }.articles
}