package com.example.models.databaseTableModels.collection.interaction

import com.example.models.databaseTableModels.collection.Works
import com.example.models.databaseTableModels.common.Users
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

object Comments: UUIDTable("Comments") {
    val userId = varchar("userId", 50) references Users.userId
    val workId = reference("workId", Works, onDelete = ReferenceOption.CASCADE)
    val content = text("content")
    val commentDate = datetime("commentDate").defaultExpression(CurrentDateTime)
}