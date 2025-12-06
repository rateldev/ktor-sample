package com.example.models.databaseTableModels.collection.interaction

import com.example.models.databaseTableModels.collection.Works
import com.example.models.databaseTableModels.common.Users
import org.apache.kafka.common.protocol.types.Field
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

object Ratings : Table("Ratings") {
    val ratingId = integer("ratingId").autoIncrement()
    val userId = varchar("userId", 50) references Users.userId
    val workId = reference("workId", Works, onDelete = ReferenceOption.CASCADE)
    val ratingValue = integer("ratingValue").check { it.between(1, 5) }
    val ratingDate = datetime("ratingDate").defaultExpression(CurrentDateTime)

    override val primaryKey = PrimaryKey(ratingId, name = "PK_Ratings_rating_id")

    init {
        uniqueIndex("idx_ratings_user_work", userId, workId)
    }
}
