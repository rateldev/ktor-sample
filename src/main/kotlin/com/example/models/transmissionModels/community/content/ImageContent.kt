package com.example.models.transmissionModels.community.content

import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.*


@Serializable
@SerialName("ImageContent")
data class ImageContent(
    @Serializable(with = UUIDSerializer::class)
    override val contentId: UUID,
    override val order: Int,
    override val type: ContentType = ContentType.ImageContent,
    val imageUrl: String
) : Content()