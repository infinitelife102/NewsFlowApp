package app.newsflow.di

import app.newsflow.data.local.ArticleLocalDataSource
import app.newsflow.data.local.DatabaseDriverFactory
import app.newsflow.data.local.SavedArticleDataSource
import app.newsflow.data.remote.dataSource.news.NewsRemoteDataSource
import app.newsflow.data.repo.NewsRepoImpl
import app.newsflow.data.repo.SavedNewsRepoImpl
import app.newsflow.database.NewsDatabase
import app.newsflow.domain.usecases.SaveArticleUseCase

object AppModule {

    private fun providesDatabase() = NewsDatabase(
        driver = DatabaseDriverFactory().createDriver(),
    )

    private fun providesSavedArticleDataSource() = SavedArticleDataSource(
        providesDatabase()
    )

    val articleRepo by lazy {
        NewsRepoImpl(
            dataSource = NewsRemoteDataSource(),
            localDataSource = ArticleLocalDataSource(providesDatabase()),
            savedArticleRepo = savedNewsRepo
        )
    }

    val savedNewsRepo by lazy {
        SavedNewsRepoImpl(providesSavedArticleDataSource())
    }

    val saveArticleUseCase by lazy {
        SaveArticleUseCase(savedNewsRepo)
    }
}