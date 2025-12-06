package com.example.services.dataAccessServices.common

import com.example.models.transmissionModels.notification.NotificationCreateRequest
import com.example.models.transmissionModels.notification.NotificationResponse
import java.util.UUID

interface INotificationService {
    /**
     * 获取用户的所有通知
     *
     * @param userId 用户ID
     * @param isRead 是否已读（可选）
     * @param limit 每次返回的最大数量
     * @param offset 偏移量
     * @return 用户的通知列表
     */
    fun getNotifications(
        userId: String,
        isRead: Boolean? = null,
        limit: Int = 20,
        offset: Int = 0
    ): List<NotificationResponse>

    /**
     * 获取单个通知详情
     *
     * @param id 通知ID
     * @return 通知的详细信息
     */
    fun getNotificationById(id: UUID): NotificationResponse?

    /**
     * 创建一个新的通知
     *
     * @param notification 通知请求数据
     * @return 创建的通知ID
     */
    fun createNotification(notification: NotificationCreateRequest): UUID

    /**
     * 更新通知状态
     *
     * @param id 通知ID
     * @param isRead 是否已读
     * @return 更新结果
     */
    fun updateNotificationStatus(id: UUID, isRead: Boolean): Boolean

    /**
     * 删除指定的通知
     *
     * @param id 通知ID
     * @return 删除是否成功
     */
    fun deleteNotification(id: UUID): Boolean

    /**
     * 清空用户的所有通知
     *
     * @param userId 用户ID
     * @return 清空的通知数量
     */
    fun clearUserNotifications(userId: String): Int

    /**
     * 批量标记用户的所有未读通知为已读
     *
     * @param userId 用户ID
     * @return 标记成功的通知数量
     */
    fun markAllNotificationsAsRead(userId: String): Int

    /**
     * 获取用户未读的通知数量
     *
     * @param userId 用户ID
     * @return 未读通知的数量
     */
    fun getUnreadNotificationCount(userId: String): Int

    /**
     * 根据内容ID获取相关的通知（例如：作品ID、评论ID等）
     *
     * @param contentId 关联内容的ID
     * @return 与内容相关的通知列表
     */
    fun getNotificationsByContentId(contentId: UUID): List<NotificationResponse>


    // 登录认证相关通知
    fun notifyLoginSuccess(userId: String)
    fun notifyRegistrationSuccess(userId: String)
    fun notifyEmailBindingSuccess(userId: String)
    fun notifyPhoneBindingSuccess(userId: String)
    fun notifyRealNameAuthSuccess(userId: String)

    // 作品征集系统相关通知
    fun notifyWorkSubmitted(userId: String, workId: UUID)
    fun notifyWorkReviewResult(userId: String, workId: UUID, approved: Boolean, remarks: String? = null)
    fun notifyWorkLiked(targetUserId: String, likerUserId: String, workId: UUID)
    fun notifyWorkFavorited(targetUserId: String, favoriterUserId: String, workId: UUID)
    fun notifyWorkCommented(targetUserId: String, commenterUserId: String, workId: UUID, commentId: UUID)
    fun notifyWorkScored(targetUserId: String, scorerUserId: String, workId: UUID, score: Double)
    fun notifyWorkVoted(targetUserId: String, voterUserId: String, workId: UUID)

    // 社区交互相关通知
    fun notifyCommunityLiked(targetUserId: String, likerUserId: String, contentId: UUID)
    fun notifyCommunityCommented(targetUserId: String, commenterUserId: String, contentId: UUID, commentId: UUID)
    fun notifyCommunityFavorited(targetUserId: String, favoriterUserId: String, contentId: UUID)
    fun notifyCommunityReplied(targetUserId: String, replierUserId: String, commentId: UUID, replyId: UUID)

    // 额外：系统公告通知（如系统更新、活动通知等）
    fun notifySystemAnnouncement(userId: String, message: String, additionalData: String? = null)
}
