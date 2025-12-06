package com.example.services.dataAccessServices.community

import com.example.models.databaseTableModels.community.interaction.communication.FriendRequestStatus
import com.example.models.transmissionModels.community.communication.FriendRequest
import com.example.repositories.community.interfaces.IFriendshipRepository
import com.example.services.dataAccessServices.community.interfaces.IFriendshipService

class FriendshipService(private val repository: IFriendshipRepository) : IFriendshipService {
    override fun getFriendRequests(userId: String): List<FriendRequest> {
        if (userId.isBlank()) {
            throw IllegalArgumentException("用户ID不能为空")
        }
        return repository.findFriendRequests(userId)
    }

    override fun sendFriendRequest(senderId: String, receiverId: String): Boolean {
        if (senderId.isBlank() || receiverId.isBlank()) {
            throw IllegalArgumentException("用户ID不能为空")
        }
        if (senderId == receiverId) {
            throw IllegalArgumentException("不能向自己发送好友请求")
        }
        val result = repository.createFriendRequest(senderId, receiverId)
        if (!result) {
            throw IllegalArgumentException("好友请求发送失败，可能已存在或其他错误")
        }
        return result
    }

    override fun acceptFriendRequest(userId: String, friendId: String): Boolean {
        if (userId.isBlank() || friendId.isBlank()) {
            throw IllegalArgumentException("用户ID不能为空")
        }
        // 假设 userId 为接收者，friendId 为请求者
        val result = repository.updateFriendRequestStatus(userId, friendId, FriendRequestStatus.ACCEPTED)
        if (!result) {
            throw IllegalArgumentException("好友请求不存在或接受失败")
        }
        return result
    }

    override fun rejectFriendRequest(userId: String, friendId: String): Boolean {
        if (userId.isBlank() || friendId.isBlank()) {
            throw IllegalArgumentException("用户ID不能为空")
        }
        val result = repository.updateFriendRequestStatus(userId, friendId, FriendRequestStatus.DECLINED)
        if (!result) {
            throw IllegalArgumentException("好友请求不存在或拒绝失败")
        }
        return result
    }

    override fun terminateFriendship(userId: String, friendId: String): Boolean {
        if (userId.isBlank() || friendId.isBlank()) {
            throw IllegalArgumentException("用户ID不能为空")
        }
        // 为了保持数据一致，确保在 Friendships 表中，userId1 小于 userId2
        val (userId1, userId2) = if (userId < friendId) Pair(userId, friendId) else Pair(friendId, userId)
        val result = repository.terminateFriendship(userId1, userId2, terminatedBy = userId)
        if (!result) {
            throw IllegalArgumentException("解除好友关系失败，可能关系不存在或已解除")
        }
        return result
    }

    override fun getFriends(userId: String): List<String> {
        if (userId.isBlank()) {
            throw IllegalArgumentException("用户ID不能为空")
        }
        return repository.findFriends(userId)
    }
}
