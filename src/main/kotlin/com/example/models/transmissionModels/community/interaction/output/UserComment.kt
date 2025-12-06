package com.example.models.transmissionModels.community.interaction.output

import com.example.utils.serializer.LocalDateTimeSerializer
import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.util.UUID

@Serializable
data class UserComment(
    @Serializable(with = UUIDSerializer::class)
    val commentId: UUID,
    val userId: String, // 发表评论的用户ID
    val username: String,
    @Serializable(with = UUIDSerializer::class)
    val targetId: UUID, // 被评论的目标对象ID
    val content: String, // 评论内容
    @Serializable(with = LocalDateTimeSerializer::class)
    val createdAt: LocalDateTime, // 评论时间
    @Serializable(with = UUIDSerializer::class)
    val parentId: UUID? = null // 父评论ID，用于支持评论的嵌套回复，顶级评论此字段为null
)