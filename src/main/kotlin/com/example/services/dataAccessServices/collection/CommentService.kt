package com.example.services.dataAccessServices.collection

import com.example.models.transmissionModels.collection.comment.Comment
import com.example.models.transmissionModels.collection.comment.CommentReply
import com.example.models.transmissionModels.collection.comment.PartialComment
import com.example.models.transmissionModels.collection.comment.PartialReply
import com.example.repositories.collection.interfaces.ICommentRepository
import com.example.services.dataAccessServices.collection.interfaces.ICommentService
import java.util.UUID

class CommentService(
    private val commentRepository: ICommentRepository
) : ICommentService {

    override fun addComment(comment: PartialComment, workId: UUID, userId: String): UUID {
        return commentRepository.addComment(comment, workId, userId)
    }

    override fun deleteComment(commentId: UUID): Boolean {
        return commentRepository.deleteComment(commentId)
    }

    override fun addReply(reply: PartialReply, commentId: UUID, userId: String): UUID {
        return commentRepository.addReply(reply, commentId, userId)
    }

    override fun deleteReply(replyId: UUID): Boolean {
        return commentRepository.deleteReply(replyId)
    }

    override fun getCommentsByWork(workId: UUID): List<Comment> {
        return commentRepository.getCommentsByWork(workId)
    }

    override fun getRepliesByComment(commentId: UUID): List<CommentReply> {
        return commentRepository.getRepliesByComment(commentId)
    }

    override fun likeComment(userId: String, commentId: UUID): Boolean {
        return commentRepository.likeComment(userId, commentId)
    }

    override fun unlikeComment(userId: String, commentId: UUID): Boolean {
        return commentRepository.unlikeComment(userId, commentId)
    }

    override fun likeReply(userId: String, replyId: UUID): Boolean {
        return commentRepository.likeReply(userId, replyId)
    }

    override fun unlikeReply(userId: String, replyId: UUID): Boolean {
        return commentRepository.unlikeReply(userId, replyId)
    }
}
