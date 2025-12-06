package com.example.repositories.notification

import com.example.models.transmissionModels.notification.NotificationCreateRequest
import com.example.models.transmissionModels.notification.NotificationResponse
import java.util.UUID

interface INotificationRepository {
    fun getNotifications(userId: String, isRead: Boolean?, limit: Int, offset: Int): List<NotificationResponse>
    fun getNotificationById(id: UUID): NotificationResponse?
    fun createNotification(notification: NotificationCreateRequest): UUID
    fun updateNotificationStatus(id: UUID, isRead: Boolean): Boolean
    fun deleteNotification(id: UUID): Boolean
    fun clearUserNotifications(userId: String): Int
    fun markAllNotificationsAsRead(userId: String): Int
    fun getUnreadNotificationCount(userId: String): Int
    fun getNotificationsByContentId(contentId: UUID): List<NotificationResponse>
}
