package com.example.models.transmissionModels.collection.comment

import com.example.utils.serializer.LocalDateTimeSerializer
import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.util.UUID

@Serializable
data class CommentReply(
    @Serializable(with = UUIDSerializer::class)
    val replyId: UUID,
    @Serializable(with = UUIDSerializer::class)
    val commentId: UUID,
    val username: String,
    val userId: String,
    val content: String,
    @Serializable(with = LocalDateTimeSerializer::class)
    val replyDate: LocalDateTime
)
