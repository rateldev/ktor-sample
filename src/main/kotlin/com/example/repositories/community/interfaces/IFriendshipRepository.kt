package com.example.repositories.community.interfaces

import com.example.models.databaseTableModels.community.interaction.communication.FriendRequestStatus
import com.example.models.transmissionModels.community.communication.FriendRequest

interface IFriendshipRepository {

    /*
    * 查询好友请求
    * 该方法将会查询当前用户所接受到的好友请求
    *
    * @param userId 当前用户的用户ID
    * @return 查询成功则返回好友请求列表，失败则返回错误信息
    */
    fun findFriendRequests(userId: String): List<FriendRequest>

    /**
     * 创建好友请求。
     * 该方法将发送方和接收方的用户ID存储到好友关系表中，并将状态设置为 PENDING。
     *
     * @param senderId 发送好友请求的用户ID。
     * @param receiverId 接收好友请求的用户ID。
     * @return 如果好友请求创建成功则返回 true，否则返回 false。
     */
    fun createFriendRequest(senderId: String, receiverId: String): Boolean

    /**
     * 更新好友请求的状态。
     * 该方法用于将好友请求的状态更新为 ACCEPTED、REJECTED 或其他自定义状态。
     *
     * @param userId 当前用户的ID。
     * @param friendId 好友的用户ID。
     * @param status 新的好友关系状态。
     * @return 如果状态更新成功则返回 true，否则返回 false。
     */
    fun updateFriendRequestStatus(userId: String, friendId: String, status: FriendRequestStatus): Boolean

    /**
     * 查找用户的好友列表。
     * 该方法返回用户的所有好友的ID列表，状态为 ACCEPTED 的好友关系会被返回。
     *
     * @param userId 用户的唯一标识符。
     * @return 好友的用户ID列表。
     */
    fun findFriends(userId: String): List<String>

    /**
     * 解除好友关系。
     * 根据排序后的 userId1 与 userId2 查找好友关系记录，并更新 terminatedAt 和 terminatedBy 字段。
     *
     * @param userId1 排序后的较小的用户ID。
     * @param userId2 排序后的较大的用户ID。
     * @param terminatedBy 发起解除关系的一方的用户ID。
     * @return 如果更新成功返回 true，否则返回 false。
     */
    fun terminateFriendship(userId1: String, userId2: String, terminatedBy: String): Boolean

}
