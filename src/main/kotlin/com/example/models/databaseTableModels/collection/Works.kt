package com.example.models.databaseTableModels.collection

import com.example.models.databaseTableModels.common.Users
import com.example.models.transmissionModels.collection.work.WorkReviewStatus
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

object Works : UUIDTable() {
    val authorId = varchar("authorId", 50).references(Users.userId)
    val title = varchar("title", 100)
    val description = varchar("description", 200)
    val updateAt = datetime("updateDate").defaultExpression(CurrentDateTime)
    val uploadDate = datetime("uploadDate").defaultExpression(CurrentDateTime)
    val reviewStatus = enumerationByName("reviewStatus", 50, WorkReviewStatus::class)
}
