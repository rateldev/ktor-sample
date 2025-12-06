package com.example.models.transmissionModels.community.post

import com.example.models.transmissionModels.community.content.ContentUpdateRequest
import kotlinx.serialization.Serializable

@Serializable
data class UpdatePostRequest(
    val title: String?, // 可选字段，更新标题
    val description: String?,
    val contents: List<ContentUpdateRequest>?, // 可选字段，更新内容
    val categories: List<String>?, // 可选字段，更新分类
    val tags: List<String>? // 可选字段，更新标签
)
