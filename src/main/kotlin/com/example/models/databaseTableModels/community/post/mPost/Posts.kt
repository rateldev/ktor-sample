package com.example.models.databaseTableModels.community.post.mPost

import com.example.models.databaseTableModels.common.Users
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

// Posts 表使用 UUID 作为主键
object Posts : UUIDTable() {
    val userId = varchar("userId", 50).references(Users.userId)
    val title = varchar("title", 100)
    val description = varchar("description", 200)
    val createdAt = datetime("createdAt").defaultExpression(CurrentDateTime)
    val updatedAt = datetime("updatedAt").defaultExpression(CurrentDateTime)
}