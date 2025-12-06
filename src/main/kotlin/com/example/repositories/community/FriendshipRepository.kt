package com.example.repositories.community

import com.example.models.databaseTableModels.community.interaction.communication.FriendRequestStatus
import com.example.models.databaseTableModels.community.interaction.communication.FriendRequests
import com.example.models.databaseTableModels.community.interaction.communication.Friendships
import com.example.models.transmissionModels.community.communication.FriendRequest
import com.example.repositories.community.interfaces.IFriendshipRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime

class FriendshipRepository : IFriendshipRepository {

    override fun findFriendRequests(userId: String): List<FriendRequest> {
        return transaction {
            FriendRequests.selectAll().where {
                (FriendRequests.receiverId eq userId) and (FriendRequests.status eq FriendRequestStatus.PENDING)
            }.map { row ->
                FriendRequest(
                    id = row[FriendRequests.id],
                    requesterId = row[FriendRequests.requesterId],
                    receiverId = row[FriendRequests.receiverId],
                    // 由于数据库中使用的是枚举映射，Exposed 会自动转换为枚举值；
                    // 如果你使用 enumerationByName，通常 row[FriendRequests.status] 会返回枚举的值，
                    // 否则需要使用 .name 来匹配字符串。
                    status = row[FriendRequests.status],
                    requestedAt = row[FriendRequests.requestedAt],
                    respondedAt = row[FriendRequests.respondedAt]
                )
            }
        }
    }

    override fun createFriendRequest(senderId: String, receiverId: String): Boolean {
        return transaction {
            // 检查是否已有好友请求或关系
            val existing = FriendRequests.selectAll().where {
                (FriendRequests.receiverId eq senderId and (FriendRequests.receiverId eq receiverId)) or
                        (FriendRequests.status eq FriendRequestStatus.PENDING)
            }.singleOrNull()

            if (existing != null) {
                false
            } else {
                FriendRequests.insert {
                    it[requesterId] = senderId
                    it[FriendRequests.receiverId] = receiverId
                    it[status] = FriendRequestStatus.PENDING
                    it[requestedAt] = LocalDateTime.now()
                }
                true
            }
        }
    }

    override fun updateFriendRequestStatus(userId: String, friendId: String, status: FriendRequestStatus): Boolean {
        return transaction {
            // 假设 userId 为接收者，friendId 为请求者
            val updatedRows = FriendRequests.update({
                (FriendRequests.requesterId eq friendId) and (FriendRequests.receiverId eq userId) and (FriendRequests.status eq FriendRequestStatus.PENDING)
            }) {
                it[FriendRequests.status] = status
                it[respondedAt] = LocalDateTime.now()
            }
            if (updatedRows > 0) {
                if (status.equals(FriendRequestStatus.ACCEPTED)) {
                    // 在 Friendships 表中插入好友关系记录
                    // 为避免重复，确保按照字典序存储 userId1 和 userId2
                    val (userId1, userId2) = if (userId < friendId) Pair(userId, friendId) else Pair(friendId, userId)
                    // 检查是否已存在未解除的好友关系
                    val exists = Friendships.selectAll().where {
                        (Friendships.userId1 eq userId1) and (Friendships.userId2 eq userId2) and (Friendships.terminatedAt.isNull())
                    }.singleOrNull()
                    if (exists == null) {
                        Friendships.insert {
                            it[this.userId1] = userId1
                            it[this.userId2] = userId2
                            it[this.createdAt] = LocalDateTime.now()
                        }
                    }
                }
                true
            } else {
                false
            }
        }
    }

    override fun findFriends(userId: String): List<String> {
        return transaction {
            Friendships.selectAll().where {
                ((Friendships.userId1 eq userId) or (Friendships.userId2 eq userId)) and (Friendships.terminatedAt.isNull())
            }.map { row ->
                if (row[Friendships.userId1] == userId) row[Friendships.userId2] else row[Friendships.userId1]
            }
        }
    }

    override fun terminateFriendship(userId1: String, userId2: String, terminatedBy: String): Boolean {
        return transaction {
            // 仅更新未解除（terminatedAt 为 NULL）的好友关系记录
            val updatedRows = Friendships.update({
                (Friendships.userId1 eq userId1) and
                        (Friendships.userId2 eq userId2) and
                        (Friendships.terminatedAt.isNull())
            }) {
                it[terminatedAt] = LocalDateTime.now()
                it[Friendships.terminatedBy] = terminatedBy
            }
            updatedRows > 0
        }
    }
}
