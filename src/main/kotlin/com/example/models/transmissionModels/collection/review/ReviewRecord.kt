package com.example.models.transmissionModels.collection.review

import com.example.models.transmissionModels.collection.work.WorkReviewStatus
import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class ReviewRecord(
    @Serializable(with = UUIDSerializer::class)
    val workId: UUID,
    val reviewerId: String,
    val reviewStatus: WorkReviewStatus,
    val comments: String?
)
