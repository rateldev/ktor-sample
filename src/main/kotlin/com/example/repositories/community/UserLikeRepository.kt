package com.example.repositories.community

import com.example.models.databaseTableModels.community.post.PostStats
import com.example.models.transmissionModels.community.interaction.output.UserLike
import com.example.models.databaseTableModels.community.interaction.like.UserLikes
import com.example.repositories.community.interfaces.IUserLikeRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.util.*

class UserLikeRepository : IUserLikeRepository {
    override fun addLike(userId: String, targetId: UUID): UserLike? = transaction {
        val existingLike = findLike(userId, targetId)
        if (existingLike == null) {
            val likeId = UUID.randomUUID().toString()
            UserLikes.insert {
                it[this.likeId] = likeId
                it[this.userId] = userId
                it[this.targetId] = targetId
                it[createdAt] = LocalDateTime.now()
            }

            PostStats.update({ PostStats.postId eq targetId }) {
                with(SqlExpressionBuilder) {
                    it.update(likesCount, likesCount + 1)
                }
            }

            UserLike(likeId, userId, targetId, LocalDateTime.now())
        } else {
            null
        }
    }

    override fun findLike(userId: String, targetId: UUID): UserLike? = transaction {
        UserLikes.selectAll().where {
            (UserLikes.userId eq userId) and
                    (UserLikes.targetId eq targetId)
        }.mapNotNull { it.toUserLike() }
            .singleOrNull()
    }

    override fun removeLike(userId: String, targetId: UUID): Boolean = transaction {
        val deleted = UserLikes.deleteWhere {
            (UserLikes.userId eq userId) and
                    (UserLikes.targetId eq targetId)
        } > 0

        PostStats.update({ PostStats.postId eq targetId }) {
            with(SqlExpressionBuilder) {
                it.update(likesCount, likesCount - 1)
            }
        }

        deleted
    }

    override fun findLikesByUserId(userId: String): List<UserLike> = transaction {
        UserLikes.selectAll().where { UserLikes.userId eq userId }
            .map { it.toUserLike() }
    }

    override fun countLikes(targetId: UUID): Int = transaction {
        UserLikes.selectAll().where {
            (UserLikes.targetId eq targetId)
        }.count().toInt()  // 计算并返回总数
    }

    private fun ResultRow.toUserLike(): UserLike =
        UserLike(
            likeId = this[UserLikes.likeId],
            userId = this[UserLikes.userId],
            targetId = this[UserLikes.targetId],
            createdAt = this[UserLikes.createdAt]
        )
}
