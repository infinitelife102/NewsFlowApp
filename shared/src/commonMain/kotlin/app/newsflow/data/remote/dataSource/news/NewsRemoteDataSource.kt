package app.newsflow.data.remote.dataSource.news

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
}