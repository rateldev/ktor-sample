package com.example.repositories.community

import com.example.models.transmissionModels.community.interaction.output.UserFavorite
import com.example.models.databaseTableModels.community.interaction.favorite.UserFavorites
import com.example.repositories.community.interfaces.IUserFavoriteRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.util.*

class UserFavoriteRepository : IUserFavoriteRepository {
    override fun addFavorite(userId: String, targetId: UUID): UserFavorite? = transaction {
        val favoriteId = UUID.randomUUID().toString()
        UserFavorites.insert {
            it[this.favoriteId] = favoriteId
            it[this.userId] = userId
            it[this.targetId] = targetId
            it[createdAt] = LocalDateTime.now()
        }

        UserFavorite(favoriteId, userId, targetId, LocalDateTime.now())
    }

    override fun findFavorite(userId: String, targetId: UUID): UserFavorite? = transaction {
        UserFavorites.selectAll().where {
            (UserFavorites.userId eq userId) and
                    (UserFavorites.targetId eq targetId)
        }.mapNotNull { it.toUserFavorite() }
            .singleOrNull()
    }

    override fun removeFavorite(userId: String, targetId: UUID): Boolean = transaction {
        val deleted = UserFavorites.deleteWhere {
            (UserFavorites.userId eq userId) and
                    (UserFavorites.targetId eq targetId)
        } > 0

        deleted
    }

    override fun findFavoritesByUserId(userId: String): List<UserFavorite> = transaction {
        UserFavorites.selectAll().where { UserFavorites.userId eq userId }
            .map { it.toUserFavorite() }
    }

    override fun findFavoritesByTargetId(targetId: UUID): List<UserFavorite> {
        return transaction {
            UserFavorites.selectAll().where {
                (UserFavorites.targetId eq targetId)
            }.map { rowToUserFavorite(it) }
        }
    }

    private fun rowToUserFavorite(row: ResultRow): UserFavorite {
        return UserFavorite(
            favoriteId = row[UserFavorites.favoriteId],
            userId = row[UserFavorites.userId],
            targetId = row[UserFavorites.targetId],
            createdAt = row[UserFavorites.createdAt]
        )
    }

    private fun ResultRow.toUserFavorite(): UserFavorite =
        UserFavorite(
            favoriteId = this[UserFavorites.favoriteId],
            userId = this[UserFavorites.userId],
            targetId = this[UserFavorites.targetId],
            createdAt = this[UserFavorites.createdAt]
        )
}
