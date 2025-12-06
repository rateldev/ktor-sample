package com.example.models.databaseTableModels.collection.interaction

import com.example.models.databaseTableModels.common.Users
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

object CommentReplies : UUIDTable("CommentReplies") {
    val commentId = reference("commentId", Comments, onDelete = ReferenceOption.CASCADE)
    val userId = varchar("userId", 50) references Users.userId
    val content = text("content")
    val replyDate = datetime("replyDate").defaultExpression(CurrentDateTime)
}