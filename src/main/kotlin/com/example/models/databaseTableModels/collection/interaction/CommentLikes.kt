package com.example.models.databaseTableModels.collection.interaction

import com.example.models.databaseTableModels.common.Users
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

object CommentLikes : Table("CommentLikes") {
    val likeId = integer("likeId").autoIncrement()
    val userId = varchar("userId",50) references Users.userId
    val commentId = reference("CommentId", Comments, onDelete = ReferenceOption.CASCADE)
    val likeDate = datetime("likeDate").defaultExpression(CurrentDateTime)

    override val primaryKey = PrimaryKey(likeId, name = "PK_CommentLikes_like_id")

    init {
        uniqueIndex("idx_commentlikes_user_comment", userId, commentId)
    }
}