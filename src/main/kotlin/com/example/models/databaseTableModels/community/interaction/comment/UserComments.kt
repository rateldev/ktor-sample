package com.example.models.databaseTableModels.community.interaction.comment

import com.example.models.databaseTableModels.common.Users
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

object UserComments : UUIDTable("usercomments", columnName = "commentId") {
    val userId = reference("userId", Users.userId, onDelete = ReferenceOption.CASCADE)
    val targetId = uuid("targetId")
    val content = text("content")
    val createdAt = datetime("createdAt").defaultExpression(CurrentDateTime)
    val parentId = optReference("parentId", UserComments, onDelete = ReferenceOption.CASCADE)

    // 默认主键为 UUIDTable 的 id，不需要单独定义 primaryKey
}
