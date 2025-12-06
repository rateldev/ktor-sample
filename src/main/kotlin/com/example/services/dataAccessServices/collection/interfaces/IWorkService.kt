package com.example.services.dataAccessServices.collection.interfaces

import com.example.models.transmissionModels.user.User
import com.example.models.transmissionModels.collection.attachment.Attachment
import com.example.models.transmissionModels.collection.review.ReviewActionRequest
import com.example.models.transmissionModels.collection.work.WorkRequest
import com.example.models.transmissionModels.collection.work.output.OutputMyWork
import com.example.models.transmissionModels.collection.work.output.OutputWork
import java.util.UUID


/**
 * 作品服务接口，定义了与作品相关的业务操作。
 */
interface IWorkService {
    fun reviewWork(
        workId: UUID,
        reviewerId: String,
        actionRequest: ReviewActionRequest
    ): Boolean

    fun searchWorksByKeyword(keyword: String): List<OutputWork>
    fun searchWorksByTag(tag: String): List<OutputWork>
    fun searchUsersByKeyword(keyword: String): List<User>
    fun getPendingReviewWorks(): List<OutputWork>

    fun getFavoritedWorksByUser(userId: String): List<OutputMyWork>
    fun getPublishedWorksByUser(userId: String): List<OutputMyWork>

    /**
     * 创建新作品

     * @return 创建的作品ID
     */
    fun createWork(
        authorId: String,
        workRequest: WorkRequest
    ): UUID

    /**
     * 获取已审核通过的作品列表
     * @return 审核通过的作品列表
     */
    fun getApprovedWorks(): List<OutputWork>

    /**
     * 根据作品ID获取作品详情
     * @param workId 作品ID
     * @return 作品对象，若未找到则返回 null
     */
    fun getWorkById(workId: UUID): OutputWork?

    /**
     * 更新作品信息
     * @return 是否更新成功
     */
    fun updateWork(
        authorId: String,
        workRequest: WorkRequest,
        workId: UUID
    ): Boolean

    /**
     * 删除作品
     * @param workId 作品ID
     * @return 是否删除成功
     */
    fun deleteWork(workId: UUID): Boolean

    /**
     * 获取用户点赞的作品列表
     * @param userId 用户ID
     * @return 用户点赞的作品列表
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
     * @param platform 分享的平台名称
     * @return 是否操作成功
     */
    fun shareWork(userId: String, workId: UUID, platform: String): Boolean

    /**
     * 对作品进行评分
     * @param userId 用户ID
     * @param workId 作品ID
     * @param ratingValue 评分值（1-5）
     * @return 是否操作成功
     */
    fun rateWork(userId: String, workId: UUID, ratingValue: Int): Boolean

    /**
     * 对作品进行投票
     * @param userId 用户ID
     * @param workId 作品ID
     * @param voteType 投票类型（支持或反对）
     * @return 是否操作成功
     */
    fun voteWork(userId: String, workId: UUID, voteType: String): Boolean

    /**
     * 获取作品的附件列表
     * @param workId 作品ID
     * @return 附件URL列表
     */
    fun getAttachmentsByWorkId(workId: UUID): List<Attachment>

    /**
     * 获取作品的标签列表
     * @param workId 作品ID
     * @return 标签列表
     */
    fun getTagsByWorkId(workId: UUID): List<String>

    /**
     * 获取作品的类别列表
     * @param workId 作品ID
     * @return 类别列表
     */
    fun getCategoriesByWorkId(workId: UUID): List<String>
}

