package com.example.services.dataAccessServices.collection

import com.example.repositories.auth.interfaces.IUserRepository
import com.example.models.transmissionModels.user.User
import com.example.models.transmissionModels.collection.attachment.Attachment
import com.example.models.transmissionModels.collection.attachment.AttachmentType
import com.example.models.transmissionModels.collection.review.ReviewActionRequest
import com.example.models.transmissionModels.collection.review.ReviewRecord
import com.example.models.transmissionModels.collection.work.input.InputWork
import com.example.models.transmissionModels.collection.work.WorkRequest
import com.example.models.transmissionModels.collection.work.WorkReviewStatus
import com.example.models.transmissionModels.collection.work.output.OutputMyWork
import com.example.models.transmissionModels.collection.work.output.OutputWork
import com.example.repositories.collection.interfaces.IWorkRepository
import com.example.services.dataAccessServices.collection.interfaces.IWorkService
import java.time.LocalDateTime
import java.util.UUID

class WorkService(
    private val workRepository: IWorkRepository,
    private val userRepository: IUserRepository,
) : IWorkService {

    override fun searchWorksByKeyword(keyword: String): List<OutputWork> {
        return workRepository.findWorksByKeyword(keyword)
    }

    override fun searchWorksByTag(tag: String): List<OutputWork> {
        return workRepository.findWorksByTag(tag)
    }

    override fun searchUsersByKeyword(keyword: String): List<User> {
        return userRepository.findUsersByKeyword(keyword)
    }

    override fun getPendingReviewWorks(): List<OutputWork> {
        return workRepository.findWorksByStatus(WorkReviewStatus.PENDING)
    }

    override fun getLikedWorksByUser(userId: String): List<OutputMyWork> {
        // 获取用户点赞的作品列表
        return workRepository.getLikedWorksByUser(userId)
    }

    override fun getFavoritedWorksByUser(userId: String): List<OutputMyWork> {
        return workRepository.findFavoritedWorksByUser(userId)
    }

    override fun getPublishedWorksByUser(userId: String): List<OutputMyWork> {
        return workRepository.findPublishedWorksByUser(userId)
    }

    override fun reviewWork(
        workId: UUID,
        reviewerId: String,
        actionRequest: ReviewActionRequest
    ): Boolean {
        // 校验并转换操作类型
        val reviewStatus = when (actionRequest.action) {
            "批准" -> WorkReviewStatus.APPROVED
            "拒绝" -> WorkReviewStatus.REJECTED
            else -> throw IllegalArgumentException("Invalid action: ${actionRequest.action}")
        }

        // 更新审核状态并添加审核记录
        val statusUpdated = workRepository.updateWorkStatus(workId, reviewStatus)

        val recordAdded = workRepository.addReviewRecord(
            ReviewRecord(
                workId = workId,
                reviewerId = reviewerId,
                reviewStatus = reviewStatus,
                comments = actionRequest.comments,
            )
        )

        return statusUpdated && recordAdded
    }

    override fun createWork(
        authorId: String,
        workRequest: WorkRequest
    ): UUID {
        // 生成新的 Work ID
        val newWorkId = UUID.randomUUID()

        // 构建附件列表
        val attachments = workRequest.attachments.map { input ->
            val attachmentType = AttachmentType.Companion.fromString(input.attachmentType.toString())
                ?: throw IllegalArgumentException("Invalid attachment type: ${input.attachmentType}")

            Attachment(
                attachmentId = 0,
                workId = newWorkId,
                attachmentUrl = input.attachmentUrl,
                attachmentName = input.attachmentName,
                attachmentSize = input.attachmentSize,
                attachmentType = attachmentType,
                uploadAt = LocalDateTime.now()
            )
        }

        // 构建完整的 Work 对象
        val partialWork = workRequest.work
        val completeWork = InputWork(
            workId = newWorkId,
            authorId = authorId,
            title = partialWork.title,
            description = partialWork.description,
            categories = partialWork.categories,
            tags = partialWork.tags,
            attachment = attachments,
            updateDate = LocalDateTime.now(),
            submitDate = LocalDateTime.now()
        )

        // 将完整 Work 对象和其关联数据保存到数据库
        return workRepository.createWork(
            categories = completeWork.categories,
            tags = completeWork.tags,
            work = completeWork,
            attachments = completeWork.attachment
        )
    }

    override fun getApprovedWorks(): List<OutputWork> {
        // 获取已审核通过的作品列表
        return workRepository.getApprovedWorks()
    }

    override fun getWorkById(workId: UUID): OutputWork? {
        // 根据作品ID获取作品详情
        return workRepository.getWorkById(workId)
    }

    override fun updateWork(
        authorId: String,
        workRequest: WorkRequest,
        workId: UUID
    ): Boolean {
        val partialWork = workRequest.work
        val attachments = workRequest.attachments

        // 首先验证该作品是否属于当前用户
        val work = workRepository.getWorkById(workId)
        if (work == null || work.authorId != authorId) {
            println("作品更新失败: 作品未找到或当前作品不属于该用户")
            return false // 如果作品不存在或作者不匹配，返回 false
        }

        // 调用数据访问层更新作品信息和附件
        return workRepository.updateWork(partialWork, attachments, workId)
    }

    override fun deleteWork(workId: UUID): Boolean {
        // 删除作品
        return workRepository.deleteWork(workId)
    }

    override fun likeWork(userId: String, workId: UUID): Boolean {
        return workRepository.likeWork(userId, workId)
    }

    override fun unlikeWork(userId: String, workId: UUID): Boolean {
        return workRepository.unlikeWork(userId, workId)
    }

    override fun favoriteWork(userId: String, workId: UUID): Boolean {
        return workRepository.favoriteWork(userId, workId)
    }

    override fun unfavoriteWork(userId: String, workId: UUID): Boolean {
        return workRepository.unfavoriteWork(userId, workId)
    }

    override fun shareWork(userId: String, workId: UUID, platform: String): Boolean {
        return workRepository.shareWork(userId, workId, platform)
    }

    override fun rateWork(userId: String, workId: UUID, ratingValue: Int): Boolean {
        return workRepository.rateWork(userId, workId, ratingValue)
    }

    override fun voteWork(userId: String, workId: UUID, voteType: String): Boolean {
        return workRepository.voteWork(userId, workId, voteType)
    }

    override fun getAttachmentsByWorkId(workId: UUID): List<Attachment> {
        return workRepository.getAttachmentsByWorkId(workId)
    }

    override fun getTagsByWorkId(workId: UUID): List<String> {
        return workRepository.getTagsByWorkId(workId)
    }

    override fun getCategoriesByWorkId(workId: UUID): List<String> {
        return workRepository.getCategoriesByWorkId(workId)
    }

}