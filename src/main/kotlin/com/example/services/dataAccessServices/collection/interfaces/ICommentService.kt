package com.example.services.dataAccessServices.collection.interfaces

import com.example.models.transmissionModels.collection.comment.Comment
import com.example.models.transmissionModels.collection.comment.CommentReply
import com.example.models.transmissionModels.collection.comment.PartialComment
import com.example.models.transmissionModels.collection.comment.PartialReply
import java.util.UUID

/**
 * 评论服务接口，定义了与评论相关的业务操作。
 */
interface ICommentService {

    /**
     * 添加评论
     * @param comment 评论对象，包含作品ID、用户ID、评论内容等信息
     * @return 创建的评论ID
     */
    fun addComment(comment: PartialComment, workId: UUID, userId: String): UUID


    /**
     * 删除回复
     * @param commentId 评论ID
     * @param workId 作品ID
     * @return 是否删除成功
     * */
    fun deleteComment(commentId: UUID): Boolean

    /**
     * 添加回复
     * @param reply 回复对象，包含评论ID、用户ID、回复内容等信息
     * @return 创建的回复ID
     */
    fun addReply(reply: PartialReply, commentId: UUID, userId: String): UUID

    /**
     * 删除回复
     * @param replyId 回复ID
     * @param workId 作品ID
     * @return 是否删除成功
     * */
    fun deleteReply(replyId: UUID): Boolean

    /**
     * 获取作品的评论列表
     * @param workId 作品ID
     * @return 评论列表
     */
    fun getCommentsByWork(workId: UUID): List<Comment>

    /**
     * 获取评论的回复列表
     * @param commentId 评论ID
     * @return 回复列表
     */
    fun getRepliesByComment(commentId: UUID): List<CommentReply>

    /**
     * 点赞评论
     * @param userId 用户ID
     * @param commentId 评论ID
     * @return 是否操作成功
     */
    fun likeComment(userId: String, commentId: UUID): Boolean

    /**
     * 取消点赞评论
     * @param userId 用户ID
     * @param commentId 评论ID
     * @return 是否操作成功
     */
    fun unlikeComment(userId: String, commentId: UUID): Boolean

    /**
     * 点赞回复
     * @param userId 用户ID
     * @param replyId 回复ID
     * @return 是否操作成功
     */
    fun likeReply(userId: String, replyId: UUID): Boolean

    /**
     * 取消点赞回复
     * @param userId 用户ID
     * @param replyId 回复ID
     * @return 是否操作成功
     */
    fun unlikeReply(userId: String, replyId: UUID): Boolean
}
