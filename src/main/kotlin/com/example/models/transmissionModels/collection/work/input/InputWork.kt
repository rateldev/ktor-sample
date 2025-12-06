package com.example.models.transmissionModels.collection.work.input

import com.example.models.transmissionModels.collection.attachment.Attachment
import com.example.utils.serializer.LocalDateTimeSerializer
import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.util.UUID

@Serializable
data class InputWork(
    @Serializable(with = UUIDSerializer::class)
    val workId: UUID,
    val authorId: String,
    val title: String,
    val description: String,
    val categories: List<String>,
    val tags: List<String>,
    val attachment: List<Attachment>,
    @Serializable(with = LocalDateTimeSerializer::class)
    val updateDate: LocalDateTime,
    @Serializable(with = LocalDateTimeSerializer::class)
    val submitDate: LocalDateTime,
)