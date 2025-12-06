package com.example.services.dataAccessServices.community.interfaces

import com.example.models.transmissionModels.community.communication.FriendRequest

interface IFriendshipService {

    /*
    * 获取好友请求
    * 获取当前用户的好友请求
    *
    * @param userId 当前用户的用户ID
    * @return 如果请求成功则返回好友请求列表，请求失败就返回具体的错误信息
    */
    fun getFriendRequests(userId: String): List<FriendRequest>

    /**
     * 发送好友请求。
     * 用户A向用户B发送好友请求，将请求存储到数据库，并等待用户B接受或拒绝。
     *
     * @param senderId 发送好友请求的用户ID。
     * @param receiverId 接收好友请求的用户ID。
     * @return 如果请求发送成功则返回 true，否则返回 false。
     * @throws IllegalArgumentException 如果发送失败（如用户ID无效或请求已存在）。
     */
    fun sendFriendRequest(senderId: String, receiverId: String): Boolean

    /**
     * 接受好友请求。
     * 用户B接受用户A发送的好友请求，系统将更新好友关系的状态为 ACCEPTED，
     * 并在好友关系表中建立对应记录。
     *
     * @param userId 当前用户的ID（接收者）。
     * @param friendId 好友的用户ID（请求者）。
     * @return 如果请求接受成功则返回 true，否则返回 false。
     * @throws IllegalArgumentException 如果更新状态失败（如请求不存在或用户ID无效）。
     */
    fun acceptFriendRequest(userId: String, friendId: String): Boolean

    /**
     * 拒绝好友请求。
     * 用户B拒绝用户A的好友请求，系统更新请求状态为 DECLINED。
     *
     * @param userId 当前用户的ID（接收者）。
     * @param friendId 好友的用户ID（请求者）。
     * @return 如果请求拒绝成功则返回 true，否则返回 false。
     * @throws IllegalArgumentException 如果请求不存在或更新状态失败。
     */
    fun rejectFriendRequest(userId: String, friendId: String): Boolean

    /**
     * 解除好友关系。
     * 用户单方面或双方同意解除好友关系，系统将标记该关系为终止状态。
     *
     * @param userId 当前用户的ID。
     * @param friendId 好友的用户ID。
     * @return 如果解除成功则返回 true，否则返回 false。
     * @throws IllegalArgumentException 如果解除操作失败或好友关系不存在。
     */
    fun terminateFriendship(userId: String, friendId: String): Boolean

    /**
     * 获取好友列表。
     * 返回用户的所有好友列表，只包含状态为 ACCEPTED 的好友关系（未被解除）。
     *
     * @param userId 当前用户的ID。
     * @return 用户的好友ID列表。
     */
    fun getFriends(userId: String): List<String>
}

