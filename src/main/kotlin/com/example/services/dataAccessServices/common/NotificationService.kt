package com.example.services.dataAccessServices.common

import com.example.models.transmissionModels.notification.NotificationCreateRequest
import com.example.models.transmissionModels.notification.NotificationResponse
import com.example.repositories.notification.INotificationRepository
import java.util.*

class NotificationService(private val notificationRepository: INotificationRepository) : INotificationService {

    override fun getNotifications(
        userId: String,
        isRead: Boolean?,
        limit: Int,
        offset: Int
    ): List<NotificationResponse> {
        // 调用 Repository 获取通知数据
        return notificationRepository.getNotifications(userId, isRead, limit, offset)
    }

    override fun getNotificationById(id: UUID): NotificationResponse? {
        return notificationRepository.getNotificationById(id)
    }

    override fun createNotification(notification: NotificationCreateRequest): UUID {
        return notificationRepository.createNotification(notification)
    }

    override fun updateNotificationStatus(id: UUID, isRead: Boolean): Boolean {
        return notificationRepository.updateNotificationStatus(id, isRead)
    }

    override fun deleteNotification(id: UUID): Boolean {
        return notificationRepository.deleteNotification(id)
    }

    override fun clearUserNotifications(userId: String): Int {
        return notificationRepository.clearUserNotifications(userId)
    }

    override fun markAllNotificationsAsRead(userId: String): Int {
        return notificationRepository.markAllNotificationsAsRead(userId)
    }

    override fun getUnreadNotificationCount(userId: String): Int {
        return notificationRepository.getUnreadNotificationCount(userId)
    }

    override fun getNotificationsByContentId(contentId: UUID): List<NotificationResponse> {
        return notificationRepository.getNotificationsByContentId(contentId)
    }

    // ----- 登录认证通知 -----
    override fun notifyLoginSuccess(userId: String) {
        val request = NotificationCreateRequest(
            userId = userId,
            senderId = null,
            contentType = "AUTH",
            contentId = null,
            actionType = "LOGIN_SUCCESS",
            message = "登录成功",
            additionalData = null
        )
        notificationRepository.createNotification(request)
    }

    override fun notifyRegistrationSuccess(userId: String) {
        val request = NotificationCreateRequest(
            userId = userId,
            senderId = null,
            contentType = "AUTH",
            contentId = null,
            actionType = "REGISTRATION_SUCCESS",
            message = "注册成功",
            additionalData = null
        )
        notificationRepository.createNotification(request)
    }

    override fun notifyEmailBindingSuccess(userId: String) {
        val request = NotificationCreateRequest(
            userId = userId,
            senderId = null,
            contentType = "AUTH",
            contentId = null,
            actionType = "EMAIL_BINDING_SUCCESS",
            message = "邮箱绑定成功",
            additionalData = null
        )
        notificationRepository.createNotification(request)
    }

    override fun notifyPhoneBindingSuccess(userId: String) {
        val request = NotificationCreateRequest(
            userId = userId,
            senderId = null,
            contentType = "AUTH",
            contentId = null,
            actionType = "PHONE_BINDING_SUCCESS",
            message = "手机绑定成功",
            additionalData = null
        )
        notificationRepository.createNotification(request)
    }

    override fun notifyRealNameAuthSuccess(userId: String) {
        val request = NotificationCreateRequest(
            userId = userId,
            senderId = null,
            contentType = "AUTH",
            contentId = null,
            actionType = "REALNAME_AUTH_SUCCESS",
            message = "实名认证成功",
            additionalData = null
        )
        notificationRepository.createNotification(request)
    }

    // ----- 作品征集系统通知 -----
    override fun notifyWorkSubmitted(userId: String, workId: UUID) {
        val request = NotificationCreateRequest(
            userId = userId,
            senderId = null,
            contentType = "WORKS",
            contentId = workId.toString(),
            actionType = "WORK_SUBMITTED",
            message = "作品已成功提交审核",
            additionalData = null
        )
        notificationRepository.createNotification(request)
    }

    override fun notifyWorkReviewResult(userId: String, workId: UUID, approved: Boolean, remarks: String?) {
        val message = if (approved) "作品审核通过" else "作品审核不通过"
        val request = NotificationCreateRequest(
            userId = userId,
            senderId = null,
            contentType = "WORKS",
            contentId = workId.toString(),
            actionType = "WORK_REVIEW_RESULT",
            message = message,
            additionalData = remarks
        )
        notificationRepository.createNotification(request)
    }

    override fun notifyWorkLiked(targetUserId: String, likerUserId: String, workId: UUID) {
        val additionalData = "{\"likerId\":\"$likerUserId\"}"
        val request = NotificationCreateRequest(
            userId = targetUserId,
            senderId = likerUserId,
            contentType = "WORKS",
            contentId = workId.toString(),
            actionType = "LIKE",
            message = "您的作品收到点赞",
            additionalData = additionalData
        )
        notificationRepository.createNotification(request)
    }

    override fun notifyWorkFavorited(targetUserId: String, favoriterUserId: String, workId: UUID) {
        val additionalData = "{\"favoriterId\":\"$favoriterUserId\"}"
        val request = NotificationCreateRequest(
            userId = targetUserId,
            senderId = favoriterUserId,
            contentType = "WORKS",
            contentId = workId.toString(),
            actionType = "COLLECT",
            message = "您的作品收到收藏",
            additionalData = additionalData
        )
        notificationRepository.createNotification(request)
    }

    override fun notifyWorkCommented(targetUserId: String, commenterUserId: String, workId: UUID, commentId: UUID) {
        val additionalData = "{\"commenterId\":\"$commenterUserId\", \"commentId\":\"$commentId\"}"
        val request = NotificationCreateRequest(
            userId = targetUserId,
            senderId = commenterUserId,
            contentType = "WORKS",
            contentId = workId.toString(),
            actionType = "COMMENT",
            message = "您的作品收到评论",
            additionalData = additionalData
        )
        notificationRepository.createNotification(request)
    }

    override fun notifyWorkScored(targetUserId: String, scorerUserId: String, workId: UUID, score: Double) {
        val additionalData = "{\"scorerId\":\"$scorerUserId\", \"score\":$score}"
        val request = NotificationCreateRequest(
            userId = targetUserId,
            senderId = scorerUserId,
            contentType = "WORKS",
            contentId = workId.toString(),
            actionType = "SCORE",
            message = "您的作品获得评分",
            additionalData = additionalData
        )
        notificationRepository.createNotification(request)
    }

    override fun notifyWorkVoted(targetUserId: String, voterUserId: String, workId: UUID) {
        val additionalData = "{\"voterId\":\"$voterUserId\"}"
        val request = NotificationCreateRequest(
            userId = targetUserId,
            senderId = voterUserId,
            contentType = "WORKS",
            contentId = workId.toString(),
            actionType = "VOTE",
            message = "您的作品收到投票",
            additionalData = additionalData
        )
        notificationRepository.createNotification(request)
    }

    // ----- 社区交互通知 -----
    override fun notifyCommunityLiked(targetUserId: String, likerUserId: String, contentId: UUID) {
        val additionalData = "{\"likerId\":\"$likerUserId\"}"
        val request = NotificationCreateRequest(
            userId = targetUserId,
            senderId = likerUserId,
            contentType = "COMMUNITY",
            contentId = contentId.toString(),
            actionType = "LIKE",
            message = "您在社区的内容收到点赞",
            additionalData = additionalData
        )
        notificationRepository.createNotification(request)
    }

    override fun notifyCommunityCommented(targetUserId: String, commenterUserId: String, contentId: UUID, commentId: UUID) {
        val additionalData = "{\"commenterId\":\"$commenterUserId\", \"commentId\":\"$commentId\"}"
        val request = NotificationCreateRequest(
            userId = targetUserId,
            senderId = commenterUserId,
            contentType = "COMMUNITY",
            contentId = contentId.toString(),
            actionType = "COMMENT",
            message = "您在社区的内容收到评论",
            additionalData = additionalData
        )
        notificationRepository.createNotification(request)
    }

    override fun notifyCommunityFavorited(targetUserId: String, favoriterUserId: String, contentId: UUID) {
        val additionalData = "{\"favoriterId\":\"$favoriterUserId\"}"
        val request = NotificationCreateRequest(
            userId = targetUserId,
            senderId = favoriterUserId,
            contentType = "COMMUNITY",
            contentId = contentId.toString(),
            actionType = "COLLECT",
            message = "您在社区的内容收到收藏",
            additionalData = additionalData
        )
        notificationRepository.createNotification(request)
    }

    override fun notifyCommunityReplied(targetUserId: String, replierUserId: String, commentId: UUID, replyId: UUID) {
        val additionalData = "{\"replierId\":\"$replierUserId\", \"replyId\":\"$replyId\"}"
        // 这里以 commentId 作为关联内容 ID，因为回复是针对评论的
        val request = NotificationCreateRequest(
            userId = targetUserId,
            senderId = replierUserId,
            contentType = "COMMUNITY",
            contentId = commentId.toString(),
            actionType = "REPLY",
            message = "您的评论收到回复",
            additionalData = additionalData
        )
        notificationRepository.createNotification(request)
    }

    // ----- 系统公告通知 -----
    override fun notifySystemAnnouncement(userId: String, message: String, additionalData: String?) {
        val request = NotificationCreateRequest(
            userId = userId,
            senderId = null,
            contentType = "SYSTEM",
            contentId = null,
            actionType = "ANNOUNCEMENT",
            message = message,
            additionalData = additionalData
        )
        notificationRepository.createNotification(request)
    }
}

