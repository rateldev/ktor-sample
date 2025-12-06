package com.example.models.transmissionModels.community.post

import com.example.models.transmissionModels.community.content.Content
import com.example.models.transmissionModels.community.content.ContentCreateRequest
import kotlinx.serialization.Serializable

@Serializable
data class PartialPost(
    val title: String,
    val description: String,
    val contents: List<ContentCreateRequest>,
    val categories: List<String>, // 分类
    val tags: List<String> // 标签
)