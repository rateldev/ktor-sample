package com.example.services.dataAccessServices.community.interfaces

import com.example.models.transmissionModels.community.interaction.output.UserLike
import java.util.UUID

interface  IUserLikeService {
    /**
     * 添加点赞
     *
     * @param userId 用户ID
     * @param targetId 目标对象ID
     * @param targetType 目标对象类型
     * @return 新增的点赞对象
     */
    fun addLike(userId: String, targetId: UUID): UserLike?

    /**
     * 移除点赞
     *
     * @param userId 用户ID
     * @param targetId 目标对象ID
     * @param targetType 目标对象类型
     * @return 移除点赞是否成功
     */
    fun removeLike(userId: String, targetId: UUID): Boolean

    /**
     * 获取用户的所有点赞
     *
     * @param userId 用户ID
     * @return 点赞列表
     */
    fun getLikesByUserId(userId: String): List<UserLike>

    /**
     * 统计特定对象的点赞数量
     *
     * @param targetId 目标对象ID
     * @param targetType 目标对象类型
     * @return 点赞数量
     */
    fun countLikes(targetId: UUID): Int
}
