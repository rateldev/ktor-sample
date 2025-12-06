package com.example.models.transmissionModels.community.interaction.input

import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class PartialUserComment(
    @Serializable(with = UUIDSerializer::class)
    val targetId: UUID, // 被评论的目标对象ID
    val content: String, // 评论内容
    @Serializable(with = UUIDSerializer::class)
    val parentId: UUID? = null // 父评论ID，用于支持评论的嵌套回复，顶级评论此字段为null
)