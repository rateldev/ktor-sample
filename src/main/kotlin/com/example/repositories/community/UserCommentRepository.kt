package com.example.repositories.community

import com.example.models.databaseTableModels.common.Users
import com.example.models.databaseTableModels.community.post.mPost.Posts.updatedAt
import com.example.models.transmissionModels.community.interaction.output.UserComment
import com.example.models.databaseTableModels.community.interaction.comment.UserComments
import com.example.models.transmissionModels.community.interaction.input.PartialUserComment
import com.example.repositories.community.interfaces.IUserCommentRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.util.*

class UserCommentRepository : IUserCommentRepository {

    override fun addComment(comment: PartialUserComment, userId: String): Boolean = transaction {
        UserComments.insert {
            it[this.userId] = userId
            it[targetId] = comment.targetId
            it[content] = comment.content
            it[createdAt] = LocalDateTime.now()
            it[parentId] = comment.parentId
        }
        true
    }

    override fun findCommentById(commentId: UUID): UserComment? = transaction {
        UserComments.selectAll().where { UserComments.id eq commentId }
            .mapNotNull { it.toUserComment() }
            .singleOrNull()
    }

    override fun updateComment(comment: UserComment): UserComment = transaction {
        UserComments.update({ UserComments.id eq comment.commentId }) {
            it[content] = comment.content
            it[updatedAt] = LocalDateTime.now()
        }
        findCommentById(comment.commentId) ?: throw IllegalStateException("Comment with ID ${comment.commentId} not found")
    }

    override fun deleteCommentById(commentId: UUID): Boolean = transaction {
        UserComments.deleteWhere { id eq commentId } > 0
    }

    override fun findAllComments(): List<UserComment> = transaction {
        UserComments.selectAll().map { it.toUserComment() }
    }

    override fun findCommentsByTargetId(targetId: UUID): List<UserComment> = transaction {
        UserComments.selectAll().where { UserComments.targetId eq targetId }
            .map { it.toUserComment() }
    }

    override fun findRepliesByCommentId(commentId: UUID): List<UserComment> = transaction {
        UserComments.selectAll().where { UserComments.parentId eq commentId }
            .map { it.toUserComment() }
    }

    private fun getUsernameByUserId(userId: String): String {
        return transaction {
            Users
                .selectAll().where { Users.userId eq userId }
                .map { it[Users.username] }
                .single()
        }
    }

    private fun ResultRow.toUserComment(): UserComment = UserComment(
        commentId = this[UserComments.id].value,
        userId = this[UserComments.userId],
        username = getUsernameByUserId(this[UserComments.userId]),
        targetId = this[UserComments.targetId],
        content = this[UserComments.content],
        createdAt = this[UserComments.createdAt],
        parentId = this[UserComments.parentId]?.value
    )
}
