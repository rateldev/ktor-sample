package com.example.models.transmissionModels.collection.attachment

import com.example.utils.serializer.AttachmentTypeSerializer
import com.example.utils.serializer.LocalDateTimeSerializer
import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.util.UUID

@Serializable
data class Attachment(
    val attachmentId: Int,
    @Serializable(with = UUIDSerializer::class)
    val workId: UUID,
    val attachmentUrl: String,
    val attachmentName: String,
    val attachmentSize: Long,
    @Serializable(with = AttachmentTypeSerializer::class)
    val attachmentType: AttachmentType,
    @Serializable(with = LocalDateTimeSerializer::class)
    val uploadAt: LocalDateTime,
)