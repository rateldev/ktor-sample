package com.example.models.databaseTableModels.community.interaction.favorite

import com.example.models.databaseTableModels.common.Users
import com.example.models.databaseTableModels.community.post.mPost.Posts
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

object UserFavorites : Table("userfavorites") {
    val favoriteId = varchar("favoriteId", 50)
    val userId = reference("userId", Users.userId, onDelete = ReferenceOption.CASCADE)
    val targetId = uuid("targetId")
    val createdAt = datetime("createdAt").defaultExpression(CurrentDateTime)

    override val primaryKey = PrimaryKey(favoriteId, name = "PK_UserFavorites_FavoriteId")

    init {
        uniqueIndex(userId, targetId)  // 添加唯一性约束
    }
}