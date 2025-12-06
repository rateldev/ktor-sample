package com.example.repositories.collection

import com.example.models.databaseTableModels.collection.interaction.CommentLikes
import com.example.models.databaseTableModels.collection.interaction.CommentReplies
import com.example.models.databaseTableModels.collection.interaction.Comments
import com.example.models.databaseTableModels.collection.interaction.ReplyLikes
import com.example.models.databaseTableModels.common.Users
import com.example.models.transmissionModels.collection.comment.Comment
import com.example.models.transmissionModels.collection.comment.CommentReply
import com.example.models.transmissionModels.collection.comment.PartialComment
import com.example.models.transmissionModels.collection.comment.PartialReply
import com.example.repositories.collection.interfaces.ICommentRepository
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insertIgnore
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.util.UUID

class CommentRepository : ICommentRepository {
    override fun addComment(comment: PartialComment, workId: UUID, userId: String): UUID {
        return transaction {
            Comments.insertAndGetId {
                it[Comments.workId] = workId
                it[Comments.userId] = userId
                it[content] = comment.content
                it[commentDate] = LocalDateTime.now()
            }.value
        }
    }

    override fun deleteComment(commentId: UUID): Boolean {
        return transaction {
            Comments.deleteWhere { (id eq commentId) } > 0
        }
    }

    override fun addReply(reply: PartialReply, commentId: UUID, userId: String): UUID {
        return transaction {
            CommentReplies.insertAndGetId {
                it[CommentReplies.commentId] = commentId
                it[CommentReplies.userId] = userId
                it[content] = reply.content
                it[replyDate] = LocalDateTime.now()
            }.value
        }
    }

    override fun deleteReply(replyId: UUID): Boolean {
        return transaction {
            CommentReplies.deleteWhere { (id eq replyId) } > 0
        }
    }

    override fun getCommentsByWork(workId: UUID): List<Comment> {
        return transaction {
            Comments.selectAll().where { Comments.workId eq workId }
                .map {
                    Comment(
                        commentId = it[Comments.id].value,
                        username = getUsernameByUserId(it[Comments.userId]),
                        workId = workId,
                        userId = it[Comments.userId],
                        content = it[Comments.content],
                        commentDate = it[Comments.commentDate]
                    )
                }
        }
    }

    private fun getUsernameByUserId(userId: String): String {
        return transaction {
            Users
                .selectAll().where { Users.userId eq userId }
                .map { it[Users.username] }
                .single()
        }
    }

    override fun getRepliesByComment(commentId: UUID): List<CommentReply> {
        return transaction {
            CommentReplies.selectAll().where { CommentReplies.commentId eq commentId }
                .map {
                    CommentReply(
                        replyId = it[CommentReplies.id].value,
                        commentId = it[CommentReplies.commentId].value,
                        username = getUsernameByUserId(it[CommentReplies.userId]),
                        userId = it[CommentReplies.userId],
                        content = it[CommentReplies.content],
                        replyDate = it[CommentReplies.replyDate]
                    )
                }
        }
    }

    override fun likeComment(userId: String, commentId: UUID): Boolean {
        return transaction {
            try {
                CommentLikes.insertIgnore {
                    it[CommentLikes.userId] = userId
                    it[CommentLikes.commentId] = commentId
                    it[likeDate] = LocalDateTime.now()
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    override fun unlikeComment(userId: String, commentId: UUID): Boolean {
        return transaction {
            CommentLikes.deleteWhere {
                (CommentLikes.userId eq userId) and (CommentLikes.commentId eq commentId)
            } > 0
        }
    }

    override fun likeReply(userId: String, replyId: UUID): Boolean {
        return transaction {
            try {
                ReplyLikes.insertIgnore {
                    it[ReplyLikes.userId] = userId
                    it[ReplyLikes.replyId] = replyId
                    it[likeDate] = LocalDateTime.now()
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    override fun unlikeReply(userId: String, replyId: UUID): Boolean {
        return transaction {
            ReplyLikes.deleteWhere {
                (ReplyLikes.userId eq userId) and (ReplyLikes.replyId eq replyId)
            } > 0
        }
    }
}
