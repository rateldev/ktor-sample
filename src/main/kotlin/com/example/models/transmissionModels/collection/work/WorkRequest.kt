package com.example.models.transmissionModels.collection.work

import com.example.models.transmissionModels.collection.attachment.AttachmentInput
import kotlinx.serialization.Serializable

@Serializable
data class WorkRequest(
    val work: PartialWork,
    val attachments: List<AttachmentInput>,
)