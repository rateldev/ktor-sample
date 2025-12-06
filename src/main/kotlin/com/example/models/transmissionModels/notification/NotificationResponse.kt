package com.example.models.transmissionModels.notification

import com.example.utils.serializer.LocalDateTimeSerializer
import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.util.UUID

@Serializable
data class NotificationResponse(
    @Serializable(with = UUIDSerializer::class)
    val id: UUID,                 // 通知的ID
    val userId: String,             // 接收通知的用户ID
    val senderId: String?,          // 发送者的用户ID（可能为空）
    val contentType: String?,     // 通知类型
    val contentId: String?,         // 关联的内容ID
    val actionType: String,       // 动作类型（点赞、评论等）
    val message: String,          // 通知消息内容
    val isRead: Boolean,          // 是否已读
    @Serializable(with = LocalDateTimeSerializer::class)
    val notificationDate: LocalDateTime, // 通知的创建时间
    val additionalData: String?   // 可选：其他动态信息
)