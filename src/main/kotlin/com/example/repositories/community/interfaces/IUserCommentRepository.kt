package com.example.repositories.community.interfaces

import com.example.models.transmissionModels.community.interaction.input.PartialUserComment
import com.example.models.transmissionModels.community.interaction.output.UserComment
import java.util.UUID

interface IUserCommentRepository {

    /**
     * 添加评论
     *
     * @param comment 评论对象
     * @return 添加的评论对象
     */
    fun addComment(comment: PartialUserComment, userId: String): Boolean

    /**
     * 根据评论ID查找评论
     *
     * @param commentId 评论ID
     * @return 找到的评论对象，未找到则返回 null
     */
    fun findCommentById(commentId: UUID): UserComment?

    /**
     * 获取所有评论
     *
     * @return 评论列表
     */
    fun findAllComments(): List<UserComment>

    /**
     * 更新评论
     *
     * @param comment 更新后的评论对象
     * @return 更新后的评论对象
     */
    fun updateComment(comment: UserComment): UserComment

    /**
     * 根据评论ID删除评论
     *
     * @param commentId 评论ID
     * @return 删除是否成功
     */
    fun deleteCommentById(commentId: UUID): Boolean

    /**
     * 根据目标ID查找评论
     *
     * @param targetId 目标ID
     * @return 评论列表
     */
    fun findCommentsByTargetId(targetId: UUID): List<UserComment>

    /**
     * 查找特定评论的所有回复
     *
     * @param commentId 评论ID
     * @return 回复列表
     */
    fun findRepliesByCommentId(commentId: UUID): List<UserComment>
}



