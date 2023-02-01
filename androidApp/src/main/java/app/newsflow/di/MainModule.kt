package app.newsflow.android.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import app.newsflow.data.local.ArticleLocalDataSource
import app.newsflow.data.local.DatabaseDriverFactory
import app.newsflow.data.local.SavedArticleDataSource
import app.newsflow.data.remote.dataSource.news.NewsRemoteDataSource
import app.newsflow.data.repo.NewsRepoImpl
import app.newsflow.data.repo.SavedNewsRepoImpl
import app.newsflow.database.NewsDatabase
import app.newsflow.domain.repo.NewsRepo
import app.newsflow.domain.repo.SavedNewsRepo
import app.newsflow.domain.usecases.SaveArticleUseCase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MainModule {

    @Provides
    fun providesNewsDataSource(): NewsRemoteDataSource = NewsRemoteDataSource()


    @Provides
    @Singleton
    fun providesDatabaseFactory(
        @ApplicationContext context: Context
    ): DatabaseDriverFactory = DatabaseDriverFactory(context)

    @Provides
    @Singleton
    fun providesNewsDatabase(
        factory: DatabaseDriverFactory
    ): NewsDatabase = NewsDatabase(
        driver = factory.createDriver()
    )

    @Provides
    @Singleton
    fun providesLocalArticleDataSource(
        database: NewsDatabase
    ): ArticleLocalDataSource = ArticleLocalDataSource(database)

    @Provides
    @Singleton
    fun providesSavedArticleDataSource(
        database: NewsDatabase
    ): SavedArticleDataSource = SavedArticleDataSource(database)

    @Provides
    @Singleton
    fun providesSavedNewsRepo(
        dataSource: SavedArticleDataSource
    ): SavedNewsRepo = SavedNewsRepoImpl(dataSource)

    @Provides
    @Singleton
    fun providesNewsRepo(
        dataSource: NewsRemoteDataSource,
        localDataSource: ArticleLocalDataSource,
        savedNewsRepo: SavedNewsRepo
    ): NewsRepo = NewsRepoImpl(dataSource, localDataSource, savedNewsRepo)

    @Provides
    fun providesSaveArticleUseCase(
        savedNewsRepo: SavedNewsRepo
    ): SaveArticleUseCase = SaveArticleUseCase(savedNewsRepo)
}