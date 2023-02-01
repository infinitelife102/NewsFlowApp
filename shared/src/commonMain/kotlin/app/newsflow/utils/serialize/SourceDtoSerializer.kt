package app.newsflow.utils.serialize

import app.newsflow.data.models.remote.SourceDto

expect class SourceDtoSerializer() : Serializer<SourceDto> {

    override fun serialize(data: SourceDto): String

    override fun deSerialize(data: String): SourceDto
}