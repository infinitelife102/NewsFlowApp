package app.newsflow.utils.serialize

import app.newsflow.domain.models.Source

actual class SourceSerializer:Serializer<Source>{

    actual override fun serialize(data: Source) = JsonSerializer.serialize(data)

    actual override fun deSerialize(data: String) = JsonSerializer.deserialize<Source>(data)
}