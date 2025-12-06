package com.example.models.databaseTableModels.collection

import com.example.models.databaseTableModels.common.Users
import com.example.models.transmissionModels.collection.work.WorkReviewStatus
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

object Reviews : Table("Reviews") {
    val workId = reference("workId", Works, onDelete = ReferenceOption.CASCADE)
    val reviewId = varchar("reviewId", 50)
    val reviewerId = varchar("reviewerId", 50) references Users.userId
    val reviewStatus = enumerationByName("reviewStatus", 50, WorkReviewStatus::class)
    val reviewDate = datetime("reviewDate").defaultExpression(CurrentDateTime)
    val comments = text("comments").nullable()

    override val primaryKey = PrimaryKey(reviewId, name = "PK_Reviews_review_id")
}