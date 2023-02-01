package app.newsflow.utils.serialize

import app.newsflow.domain.models.Source
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

actual class SourceSerializer : Serializer<Source> {

    actual override fun serialize(data: Source) = json.encodeToString(data)

    actual override fun deSerialize(data: String) = json.decodeFromString<Source>(data)
}