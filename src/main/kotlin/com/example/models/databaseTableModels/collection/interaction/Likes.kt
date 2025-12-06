package com.example.models.databaseTableModels.collection.interaction

import com.example.models.databaseTableModels.collection.Works
import com.example.models.databaseTableModels.collection.interaction.Ratings.workId
import com.example.models.databaseTableModels.common.Users
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

object Likes : Table("Likes") {
    val likeId = integer("LikeId").autoIncrement()
    val userId = varchar("userId", 50) references Users.userId
    val workId = reference("workId", Works, onDelete = ReferenceOption.CASCADE)
    val likeDate = datetime("likeDate").defaultExpression(CurrentDateTime)

    override val primaryKey = PrimaryKey(likeId, name = "PK_Likes_like_id")

    init {
        uniqueIndex("idx_likes_user_work", userId, workId)
    }
}