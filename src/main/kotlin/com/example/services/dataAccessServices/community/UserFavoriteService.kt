package com.example.services.dataAccessServices.community

import com.example.models.transmissionModels.community.interaction.output.UserFavorite
import com.example.repositories.community.interfaces.IUserFavoriteRepository
import com.example.services.dataAccessServices.community.interfaces.IUserFavoriteService
import java.util.UUID

class UserFavoriteService(private val userFavoriteRepository: IUserFavoriteRepository) : IUserFavoriteService {

    override fun addFavorite(userId: String, targetId: UUID): UserFavorite? {
        val existingFavorite = userFavoriteRepository.findFavorite(userId, targetId)
        return if (existingFavorite == null) {
            userFavoriteRepository.addFavorite(userId, targetId)
        } else {
            null  // 返回null表示已存在收藏记录
        }
    }

    override fun removeFavorite(userId: String, targetId: UUID): Boolean {
        return userFavoriteRepository.removeFavorite(userId, targetId)
    }

    override fun getFavoritesByUserId(userId: String): List<UserFavorite> {
        return userFavoriteRepository.findFavoritesByUserId(userId)
    }

    override fun countFavoritesByTargetId(targetId: UUID): Int {
        return userFavoriteRepository.findFavoritesByTargetId(targetId).size
    }

}
