package app.newsflow.data.models.mapper

import database.ArticleEntity
import app.newsflow.data.models.remote.ArticleDto
import app.newsflow.domain.models.Topic
import app.newsflow.utils.serialize.SourceDtoSerializer

val sourceDtoSerializer = SourceDtoSerializer()
fun ArticleDto.toArticleEntity(topic: Topic) = ArticleEntity(
    author = author ?: "",
    content = content ?: "",
    description = description ?: "",
    published_at = publishedAt,
    source = source?.let(sourceDtoSerializer::serialize),
    title = title ?: "",
    url = url ?: "",
    image_url = urlToImage ?: "",
    topic = topic.topic
)

fun List<ArticleDto>.toArticlesEntities(topic: Topic) = map { it.toArticleEntity(topic) }