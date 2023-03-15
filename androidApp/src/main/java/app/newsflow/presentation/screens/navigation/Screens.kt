package app.newsflow.android.presentation.screens.navigation

import android.net.Uri
import app.newsflow.android.util.fromHtml
import app.newsflow.domain.models.Article
import app.newsflow.utils.serialize.JsonSerializer

sealed class Screens(val route: String) {
    object Home : Screens("homeScreen")

    object ArticleDetail : Screens("articleDetail/{article}") {
        const val articleArg = "article"

        fun createRoute(article: Article): String {
            return article.copy(
                content = article.content.fromHtml(),
                description = article.content.fromHtml()
            ).let {
                route.replace("{$articleArg}", Uri.encode(JsonSerializer.serialize(it)))
            }
        }
    }

    object SavedArticles : Screens("savedArticles")

    object Search : Screens("searchScreen")

    object Calendar : Screens("calendarScreen")
}
