package com.example.models.databaseTableModels.community.interaction.communication

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

// 好友请求表：记录好友请求的发起、状态、响应和时间戳等信息
object FriendRequests : Table() {
    val id = integer("id").autoIncrement()    // 主键
    val requesterId = varchar("requesterId", 50)    // 请求者的用户ID
    val receiverId = varchar("receiverId", 50)      // 接收者的用户ID
    val status = enumerationByName("status", 20, FriendRequestStatus::class)
    val requestedAt = datetime("requestedAt").default(LocalDateTime.now())  // 请求发起时间
    val respondedAt = datetime("respondedAt").nullable()                   // 响应时间（可为空）

    override val primaryKey = PrimaryKey(id)
}