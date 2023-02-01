package app.newsflow.utils.serialize

import app.newsflow.data.models.remote.SourceDto
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

actual class SourceDtoSerializer : Serializer<SourceDto> {
    actual override fun serialize(data: SourceDto) = json.encodeToString(data)

    actual override fun deSerialize(data: String) = json.decodeFromString<SourceDto>(data)

}