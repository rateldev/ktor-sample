package com.example.models.transmissionModels.collection.review

import kotlinx.serialization.Serializable

@Serializable
data class  ReviewActionRequest(
    val action: String, // 审核操作：APPROVED 或 REJECTED
    val comments: String? = null // 审核评论，可选
)
