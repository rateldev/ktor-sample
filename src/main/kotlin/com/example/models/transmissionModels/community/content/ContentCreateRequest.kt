package com.example.models.transmissionModels.community.content

import kotlinx.serialization.Serializable

@Serializable
data class ContentCreateRequest(
    val order: Int,
    val type: ContentType,
    val text: String? = null,
    val imageUrl: String? = null,
    val videoUrl: String? = null
)