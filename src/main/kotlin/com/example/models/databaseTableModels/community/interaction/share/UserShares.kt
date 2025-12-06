package com.example.models.databaseTableModels.community.interaction.share

import com.example.models.databaseTableModels.common.Users
import com.example.models.databaseTableModels.community.interaction.like.UserLikes
import com.example.models.databaseTableModels.community.post.mPost.Posts
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

object UserShares : Table("usershares") {
    val shareId = varchar("shareId", 50)
    val userId = reference("userId", Users.userId, onDelete = ReferenceOption.CASCADE)
    val targetId = uuid("targetId")
    val shareAt = datetime("createdAt").defaultExpression(CurrentDateTime)
    val platform = varchar("platform", 50)
    val contentType = varchar("content_type", 20)

    override val primaryKey = PrimaryKey(shareId, name = "PK_UserShares_ShareId")

    init {
        uniqueIndex(userId, targetId)  // 添加唯一性约束
    }
}