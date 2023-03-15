package app.newsflow.domain.mappers

import database.ArticleEntity
import database.SavedArticle
import app.newsflow.data.models.remote.ArticleDto
import app.newsflow.data.models.remote.SourceDto
import app.newsflow.domain.models.Article
import app.newsflow.domain.models.Saved
import app.newsflow.domain.models.Source
import app.newsflow.domain.models.Topic
import app.newsflow.utils.DateTimeUtil
import app.newsflow.utils.serialize.SourceSerializer

val sourceSerializer = SourceSerializer()

fun SourceDto.toSource() = Source(
    id = id,
    name = name
)

fun ArticleDto.toArticle(): Article = toArticle(Topic.Headlines)

fun ArticleDto.toArticle(topic: Topic) = Article(
    author = author ?: "",
    content = content ?: "",
    description = description ?: "",
    timeStamp = DateTimeUtil.toLocalDateTime(publishedAt),
    source = source?.toSource(),
    title = title ?: "",
    url = url ?: "",
    urlToImage = urlToImage ?: "",
    topic = topic,
    saved = null
)

fun ArticleEntity.toArticle(saved: Saved? = null) = Article(
    author = author ?: "",
    content = content ?: "",
    description = description ?: "",
    timeStamp = DateTimeUtil.toLocalDateTime(published_at),
    source = source?.let(sourceSerializer::deSerialize),
    title = title ?: "",
    url = url,
    urlToImage = image_url ?: "",
    topic = Topic.fromTopic(topic),
    saved = saved
)

fun List<ArticleEntity>.toArticles(
    saved: Map<String, Saved>
) = map { it.toArticle(saved[it.url]) }

fun Article.toArticleEntity() = ArticleEntity(
    author = author,
    content = content,
    description = description,
    published_at = DateTimeUtil.toInstant(timeStamp),
    source = source?.let(sourceSerializer::serialize),
    title = title,
    url = url,
    image_url = urlToImage,
    topic = topic.topic,
)

fun SavedArticle.toArticle() = Article(
    author = author ?: "",
    content = content ?: "",
    description = description ?: "",
    timeStamp = DateTimeUtil.toLocalDateTime(published_at),
    source = source?.let(sourceSerializer::deSerialize),
    title = title ?: "",
    url = url,
    urlToImage = image_url ?: "",
    topic = Topic.fromTopic(topic),
    saved = Saved(true, DateTimeUtil.toLocalDateTimeFromMillis(savedTimestamp))
)
