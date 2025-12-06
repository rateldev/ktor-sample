package com.example.services.dataAccessServices.community.interfaces

import com.example.models.transmissionModels.community.interaction.input.PartialUserComment
import com.example.models.transmissionModels.community.interaction.output.UserComment
import java.util.UUID

interface IUserCommentService {
    /**
     * 在特定推送下添加评论
     *
     * @param comment 部分评论内容
     * @return 添加的评论对象
     */
    fun addComment(comment: PartialUserComment, userId: String): Boolean

    /**
     * 获取目标对象的所有评论
     *
     * @param targetId 目标对象ID
     * @return 评论列表
     */
    fun getCommentsByTargetId(targetId: UUID): List<UserComment>

    /**
     * 获取特定评论的所有回复
     *
     * @param commentId 评论ID
     * @return 回复列表
     */
    fun getRepliesForComment(commentId: UUID): List<UserComment>

    /**
     * 删除特定评论
     *
     * @param commentId 评论ID
     * @return 是否成功删除
     */
    fun deleteComment(commentId: UUID): Boolean

    /**
     * 根据ID查找评论
     *
     * @param commentId 评论ID
     * @return 找到的评论对象，未找到则为 null
     */
    fun findCommentById(commentId: UUID): UserComment?

    /**
     * 更新特定评论
     *
     * @param comment 评论对象，包含更新后的内容
     * @return 更新后的评论对象
     */
    fun updateComment(comment: UserComment): UserComment

    /**
     * 获取所有评论
     *
     * @return 所有评论列表
     */
    fun getAllComments(): List<UserComment>
}


