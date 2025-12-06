package com.example.models.databaseTableModels.community.interaction.communication

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

object Friendships : Table() {
    val id = integer("id").autoIncrement()   // 主键
    val userId1 = varchar("userId1", 50)      // 好友关系中的一方
    val userId2 = varchar("userId2", 50)      // 好友关系中的另一方
    val createdAt = datetime("createdAt").default(LocalDateTime.now())  // 好友关系建立时间
    val terminatedAt = datetime("terminatedAt").nullable()              // 解除关系的时间（如果有）
    val terminatedBy = varchar("terminatedBy", 50).nullable()             // 记录由哪一方解除好友关系（用户ID），可为空

    override val primaryKey = PrimaryKey(id)
}
