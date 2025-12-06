package com.example.models.transmissionModels.notification

import kotlinx.serialization.Serializable

@Serializable
data class NotificationCreateRequest(
    val userId: String,             // 接收通知的用户ID
    val senderId: String?,          // 可选：发送者ID
    val contentType: String?,     // 可选：通知类型，如评论、点赞等
    val contentId: String?,         // 可选：关联内容ID，代表被点赞的作品ID、评论ID等
    val actionType: String,       // 动作类型，如：LIKE, COMMENT, COLLECT
    val message: String,          // 通知消息内容
    val additionalData: String?   // 可选：其他动态信息，例如JSON格式数据
)