package com.example.repositories.collection.interfaces

import com.example.models.transmissionModels.collection.attachment.Attachment
import com.example.models.transmissionModels.collection.attachment.AttachmentInput
import com.example.models.transmissionModels.collection.review.ReviewRecord
import com.example.models.transmissionModels.collection.work.input.InputWork
import com.example.models.transmissionModels.collection.work.PartialWork
import com.example.models.transmissionModels.collection.work.WorkReviewStatus
import com.example.models.transmissionModels.collection.work.output.OutputMyWork
import com.example.models.transmissionModels.collection.work.output.OutputWork
import java.util.UUID

interface IWorkRepository {
    fun addReviewRecord(
        record: ReviewRecord
    ): Boolean

    fun findWorksByKeyword(keyword: String): List<OutputWork>
    fun findWorksByTag(tag: String): List<OutputWork>

    fun findWorksByStatus(status: WorkReviewStatus): List<OutputWork>
    fun updateWorkStatus(workId: UUID, status: WorkReviewStatus): Boolean

    fun findLikedWorksByUser(userId: String): List<OutputMyWork>
    fun findFavoritedWorksByUser(userId: String): List<OutputMyWork>
    fun findPublishedWorksByUser(userId: String): List<OutputMyWork>

    /**
     * 创建作品
     * @param work 作品对象
     * @param attachments 附件文件列表
     * @param categories 种类
     * @param tags 作品标签
     * @return 创建的作品ID
     */
    fun createWork(
        categories: List<String>,
        tags: List<String>,
        work: InputWork,
        attachments: List<Attachment>,
    ): UUID

    /**
     * 获取已提交并通过审核的作品列表
     * @return 作品列表
     */
    fun getApprovedWorks(): List<OutputWork>

    /**
     * 根据作品ID获取作品详情
     * @param workId 作品ID
     * @return 作品对象，若未找到则返回 null
     */
    fun getWorkById(workId: UUID): OutputWork?

    /**
     * 更新作品
     * @param work 更新后的作品对象
     * @param attachments 新的附件文件列表
     * @return 是否更新成功
     */
    fun updateWork(work: PartialWork, attachments: List<AttachmentInput>, workId: UUID): Boolean

    /**
     * 删除作品
     * @param workId 作品ID
     * @return 是否删除成功
     */
    fun deleteWork(workId: UUID): Boolean

    /**
     * 获取用户点赞的作品列表
     * @param userId 用户ID
     * @return 作品列表
     */
    fun getLikedWorksByUser(userId: String): List<OutputMyWork>

    /**
     * 点赞作品
     * @param userId 用户ID
     * @param workId 作品ID
     * @return 是否操作成功
     */
    fun likeWork(userId: String, workId: UUID): Boolean

    /**
     * 取消点赞作品
     * @param userId 用户ID
     * @param workId 作品ID
     * @return 是否操作成功
     */
    fun unlikeWork(userId: String, workId: UUID): Boolean

    /**
     * 收藏作品
     * @param userId 用户ID
     * @param workId 作品ID
     * @return 是否操作成功
     */
    fun favoriteWork(userId: String, workId: UUID): Boolean

    /**
     * 取消收藏作品
     * @param userId 用户ID
     * @param workId 作品ID
     * @return 是否操作成功
     */
    fun unfavoriteWork(userId: String, workId: UUID): Boolean

    /**
     * 分享作品
     * @param userId 用户ID
     * @param workId 作品ID
     * @param platform 分享的平台
     * @return 是否操作成功
     */
    fun shareWork(userId: String, workId: UUID, platform: String): Boolean

    /**
     * 评分作品
     * @param userId 用户ID
     * @param workId 作品ID
     * @param ratingValue 评分值（1-5）
     * @return 是否操作成功
     */
    fun rateWork(userId: String, workId: UUID, ratingValue: Int): Boolean

    /**
     * 投票作品
     * @param userId 用户ID
     * @param workId 作品ID
     * @param voteType 投票类型（支持/反对）
     * @return 是否操作成功
     */
    fun voteWork(userId: String, workId: UUID, voteType: String): Boolean

    fun getAttachmentsByWorkId(workId: UUID): List<Attachment>
    fun getTagsByWorkId(workId: UUID): List<String>
    fun getCategoriesByWorkId(workId: UUID): List<String>
}
