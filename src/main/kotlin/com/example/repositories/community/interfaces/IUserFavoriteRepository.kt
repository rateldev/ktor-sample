package com.example.repositories.community.interfaces

import com.example.models.transmissionModels.community.interaction.output.UserFavorite
import java.util.UUID

// 用户收藏操作的基础接口
interface IUserFavoriteRepository {
    /**
     * 用户收藏帖子或商品
     *
     * @param userId 用户ID
     * @param targetId 目标ID
     * @return 收藏对象
     */
    fun addFavorite(userId: String, targetId: UUID): UserFavorite?

    /**
     * 用户取消收藏
     *
     * @param userId 用户ID
     * @param targetId 目标ID
     * @return 取消收藏是否成功
     */
    fun removeFavorite(userId: String, targetId: UUID): Boolean

    /**
     * 根据用户ID查找该用户的所有收藏记录
     *
     * @param userId 用户ID
     * @return 收藏记录列表
     */
    fun findFavoritesByUserId(userId: String): List<UserFavorite>

    /**
     * 根据目标ID查找所有收藏记录
     *
     * @param targetId 目标ID
     * @param targetType 目标类型（帖子或商品）
     * @return 收藏记录列表
     */
    fun findFavoritesByTargetId(targetId: UUID): List<UserFavorite>

    /**
     * 查找用户是否已对特定目标收藏
     *
     * @param userId 用户ID
     * @param targetId 目标ID
     * @param targetType 目标类型（帖子或商品）
     * @return 收藏对象或null
     */
    fun findFavorite(userId: String, targetId: UUID): UserFavorite? // 新增的方法
}
