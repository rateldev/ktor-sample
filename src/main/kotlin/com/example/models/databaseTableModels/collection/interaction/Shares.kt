package com.example.models.databaseTableModels.collection.interaction

import com.example.models.databaseTableModels.collection.Works
import com.example.models.databaseTableModels.common.Users
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

object Shares : Table("Shares") {
    val shareId = integer("shareId").autoIncrement()
    val userId = varchar("userId", 50) references Users.userId
    val workId = reference("workId", Works, onDelete = ReferenceOption.CASCADE)
    val shareDate = datetime("shareDate").defaultExpression(CurrentDateTime)
    val platform = varchar("platform", 50)

    override val primaryKey = PrimaryKey(shareId, name = "PK_Shares_share_id")
}