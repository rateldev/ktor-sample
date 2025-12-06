package com.example.models.transmissionModels.collection.attachment

import com.example.utils.serializer.AttachmentTypeSerializer
import kotlinx.serialization.Serializable

@Serializable
data class AttachmentInput(
    val attachmentUrl: String,
    val attachmentName: String,
    val attachmentSize: Long,
    @Serializable(with = AttachmentTypeSerializer::class) val attachmentType: AttachmentType
)
