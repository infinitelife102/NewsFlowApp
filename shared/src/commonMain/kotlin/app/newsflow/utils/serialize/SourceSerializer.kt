package app.newsflow.utils.serialize

import app.newsflow.domain.models.Source

expect class SourceSerializer() : Serializer<Source> {
    override fun serialize(data: Source): String
    override fun deSerialize(data: String): Source
}