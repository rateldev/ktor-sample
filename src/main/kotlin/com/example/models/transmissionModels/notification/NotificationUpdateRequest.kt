package com.example.models.transmissionModels.notification

import kotlinx.serialization.Serializable

@Serializable
data class NotificationUpdateRequest(
    val isRead: Boolean  // 更新通知为已读或未读
)
