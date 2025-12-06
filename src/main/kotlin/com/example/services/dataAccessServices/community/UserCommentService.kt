package com.example.services.dataAccessServices.community

import com.example.models.transmissionModels.community.interaction.input.PartialUserComment
import com.example.repositories.community.interfaces.IUserCommentRepository
import com.example.models.transmissionModels.community.interaction.output.UserComment
import com.example.services.dataAccessServices.community.interfaces.IUserCommentService
import java.util.UUID

class UserCommentService(
    private val userCommentRepository: IUserCommentRepository
) : IUserCommentService {

    /**
     * 添加评论
     * @param comment 部分评论信息
     * @return 是否成功添加评论
     */
    override fun addComment(comment: PartialUserComment, userId: String): Boolean {
        return userCommentRepository.addComment(comment, userId)
    }

    /**
     * 获取目标对象的所有评论
     * @param targetId 目标对象ID
     * @return 评论列表
     */
    override fun getCommentsByTargetId(targetId: UUID): List<UserComment> {
        return userCommentRepository.findCommentsByTargetId(targetId)
    }

    /**
     * 获取评论的回复列表
     * @param commentId 评论ID
     * @return 回复列表
     */
    override fun getRepliesForComment(commentId: UUID): List<UserComment> {
        return userCommentRepository.findRepliesByCommentId(commentId)
    }

    /**
     * 删除评论
     * @param commentId 评论ID
     * @return 是否成功删除
     */
    override fun deleteComment(commentId: UUID): Boolean {
        return userCommentRepository.deleteCommentById(commentId)
    }

    /**
     * 根据评论ID查找评论
     * @param commentId 评论ID
     * @return 评论对象或 null
     */
    override fun findCommentById(commentId: UUID): UserComment? {
        return userCommentRepository.findCommentById(commentId)
    }

    override fun updateComment(comment: UserComment): UserComment {
        return userCommentRepository.updateComment(comment)
    }

    override fun getAllComments(): List<UserComment> {
        return userCommentRepository.findAllComments()
    }
}

