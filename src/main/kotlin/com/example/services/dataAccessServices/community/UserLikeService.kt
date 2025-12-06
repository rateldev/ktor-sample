package com.example.services.dataAccessServices.community

import com.example.models.transmissionModels.community.interaction.output.UserLike
import com.example.repositories.community.interfaces.IUserLikeRepository
import com.example.services.dataAccessServices.community.interfaces.IUserLikeService
import java.util.UUID

class UserLikeService(private val userLikeRepository: IUserLikeRepository) : IUserLikeService {
    override fun addLike(userId: String, targetId: UUID): UserLike? {
        val existingLike = userLikeRepository.findLike(userId, targetId)
        return if (existingLike == null) {
            userLikeRepository.addLike(userId, targetId)
        } else {
            null  // 返回null表示已存在点赞记录
        }
    }

    override fun removeLike(userId: String, targetId: UUID): Boolean {
        return userLikeRepository.removeLike(userId, targetId)
    }

    override fun getLikesByUserId(userId: String): List<UserLike> {
        return userLikeRepository.findLikesByUserId(userId)
    }

    override fun countLikes(targetId: UUID): Int {
        return userLikeRepository.countLikes(targetId)
    }
}
