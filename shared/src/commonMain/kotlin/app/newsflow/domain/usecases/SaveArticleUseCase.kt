package app.newsflow.domain.usecases

import app.newsflow.domain.models.Article
import app.newsflow.domain.repo.SavedNewsRepo

class SaveArticleUseCase(private val savedNewsRepo: SavedNewsRepo) {

    suspend operator fun invoke(article: Article){
        if(article.saved?.isSaved == true)
            savedNewsRepo.unSaveArticle(article)
        else savedNewsRepo.saveArticle(article)
    }
}