package com.example.models.transmissionModels.community.interaction.input

import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class UserCommentRequest(
    val content: String,
    @Serializable(with = UUIDSerializer::class)
    val parentId: UUID? = null
)
