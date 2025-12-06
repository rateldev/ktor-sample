package com.example.models.transmissionModels.community.post.output

import com.example.utils.serializer.LocalDateTimeSerializer
import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.util.UUID

@Serializable
data class OutputMyPost(
    @Serializable(with = UUIDSerializer::class)
    val postId: UUID, // 推送ID
    val userId: String, // 作者ID
    val userName: String, // 作者用户名
    val title: String, // 标题
    val description: String, // 描述
    val tags: List<String>, // 标签
    @Serializable(with = LocalDateTimeSerializer::class)
    val createdAt: LocalDateTime, // 创建时间
    @Serializable(with = LocalDateTimeSerializer::class)
    val updatedAt: LocalDateTime, // 更新时间
    @Serializable(with = LocalDateTimeSerializer::class)
    val likedAt: LocalDateTime? = null, // 点赞时间（仅用于我点赞的推送）
    @Serializable(with = LocalDateTimeSerializer::class)
    val favoritedAt: LocalDateTime? = null // 收藏时间（仅用于我收藏的推送）
)