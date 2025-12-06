package com.example.repositories.notification

import com.example.models.databaseTableModels.common.Notifications
import com.example.models.transmissionModels.notification.NotificationCreateRequest
import com.example.models.transmissionModels.notification.NotificationResponse
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

class NotificationRepository : INotificationRepository {
    override fun getNotifications(
        userId: String,
        isRead: Boolean?,
        limit: Int,
        offset: Int
    ): List<NotificationResponse> {
        return transaction {
            Notifications
                .selectAll().where { Notifications.userId eq userId }
                .apply {
                    if (isRead != null) {
                        this.andWhere { Notifications.isRead eq isRead }
                    }
                }
                .limit(limit).offset(offset.toLong())
                .map { it.toNotificationResponse() }
        }
    }

    override fun getNotificationById(id: UUID): NotificationResponse? {
        return transaction {
            Notifications
                .selectAll().where { Notifications.id eq id }
                .firstOrNull()
                ?.toNotificationResponse()
        }
    }

    override fun createNotification(notification: NotificationCreateRequest): UUID {
        return transaction {
            val notificationId = UUID.randomUUID()
            Notifications
                .insertAndGetId {
                    it[userId] = notification.userId
                    it[senderId] = notification.senderId
                    it[contentType] = notification.contentType
                    it[contentId] = UUID.fromString(notification.contentId)
                    it[actionType] = notification.actionType
                    it[message] = notification.message
                    it[additionalData] = notification.additionalData
                }
            notificationId
        }
    }

    override fun updateNotificationStatus(id: UUID, isRead: Boolean): Boolean {
        return transaction {
            Notifications
                .update({ Notifications.id eq id }) {
                    it[this.isRead] = isRead
                } > 0
        }
    }

    override fun deleteNotification(id: UUID): Boolean {
        return transaction {
            val rowsDeleted = Notifications
                .deleteWhere { Notifications.id eq id }
            rowsDeleted > 0
        }
    }

    override fun clearUserNotifications(userId: String): Int {
        return transaction {
            Notifications
                .deleteWhere { Notifications.userId eq userId }
        }
    }

    override fun markAllNotificationsAsRead(userId: String): Int {
        return transaction {
            Notifications
                .update({ Notifications.userId eq userId and (Notifications.isRead eq false) }) {
                    it[isRead] = true
                }
        }
    }

    override fun getUnreadNotificationCount(userId: String): Int {
        return transaction {
            Notifications
                .selectAll().where { Notifications.userId eq userId and (Notifications.isRead eq false) }
                .count().toInt()
        }
    }

    override fun getNotificationsByContentId(contentId: UUID): List<NotificationResponse> {
        return transaction {
            Notifications
                .selectAll().where { Notifications.contentId eq contentId }
                .map { it.toNotificationResponse() }
        }
    }

    private fun ResultRow.toNotificationResponse(): NotificationResponse {
        return NotificationResponse(
            id = this[Notifications.id].value,
            userId = this[Notifications.userId],
            contentType = this[Notifications.contentType],
            senderId = this[Notifications.senderId],
            contentId = this[Notifications.contentId].toString(),
            actionType = this[Notifications.actionType],
            message = this[Notifications.message],
            additionalData = this[Notifications.additionalData],
            isRead = this[Notifications.isRead],
            notificationDate = this[Notifications.notificationDate]
        )
    }
}
