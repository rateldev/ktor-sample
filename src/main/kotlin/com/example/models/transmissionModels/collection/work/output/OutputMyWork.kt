package com.example.models.transmissionModels.collection.work.output

import com.example.models.transmissionModels.collection.work.WorkReviewStatus
import com.example.utils.serializer.LocalDateTimeSerializer
import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.util.UUID

@Serializable
data class OutputMyWork(
    @Serializable(with = UUIDSerializer::class)
    val workId: UUID,
    val authorId: String,
    val username: String,
    val title: String,
    val description: String,
    val tags: List<String>,
    @Serializable(with = LocalDateTimeSerializer::class)
    val submitDate: LocalDateTime, // 提交日期
    @Serializable(with = LocalDateTimeSerializer::class)
    val updateDate: LocalDateTime, // 更新日期
    val reviewStatus: WorkReviewStatus, // 审核状态
    val isLiked: Boolean, // 是否被当前用户点赞
    val isFavorited: Boolean // 是否被当前用户收藏
)