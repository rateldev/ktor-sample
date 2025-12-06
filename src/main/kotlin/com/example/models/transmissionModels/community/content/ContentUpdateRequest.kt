package com.example.models.transmissionModels.community.content

import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.util.*

@Serializable
data class ContentUpdateRequest(
    @Serializable(with = UUIDSerializer::class)
    val contentId: UUID,  // 用于标识需要更新的内容
    val order: Int?,      // 可选字段，更新内容的顺序
    val type: ContentType?, // 可选字段，更新内容的类型
    val text: String? = null, // 可选字段，用于更新文本内容
    val imageUrl: String? = null, // 可选字段，用于更新图片URL
    val videoUrl: String? = null  // 可选字段，用于更新视频URL
)