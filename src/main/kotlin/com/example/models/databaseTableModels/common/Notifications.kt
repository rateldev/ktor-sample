package com.example.models.databaseTableModels.common

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

/**
 * 表示通知的数据库表结构
 */
object Notifications : UUIDTable("Notifications") {

    // 用户ID，表示该通知属于哪个用户，外键引用到 Users 表的 userId
    val userId = varchar("userId", 50).references(Users.userId)

    // 发送者的用户ID（可以为空，表示系统通知等）
    val senderId = optReference("senderId", Users.userId)

    // 通知的内容类型，可能是评论、点赞、作品等
    val contentType = varchar("contentType", 50).nullable()

    // 关联的内容ID，如作品ID、评论ID等，具体视情况而定
    val contentId = uuid("contentId").nullable()

    // 执行动作的类型，例如：like, comment, collect 等
    val actionType = varchar("actionType", 50)

    // 通知消息的内容
    val message = varchar("message", 255)

    // 是否已读，默认为未读
    val isRead = bool("isRead").default(false)

    // 通知的创建时间（例如，通知的时间戳）
    val notificationDate = datetime("notificationDate").defaultExpression(CurrentDateTime)

    // 可选的额外信息，JSON 格式或二进制数据（例如：与通知相关的其他动态信息）
    val additionalData = text("additionaldata").nullable()

    // 为用户查询通知类型时可能添加的索引字段
    init {
        index(true, userId, isRead)
        index(true, contentId, actionType)
    }
}