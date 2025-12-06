package com.example.models.databaseTableModels.collection.interaction

import com.example.models.databaseTableModels.collection.Works
import com.example.models.databaseTableModels.common.Users
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

object Votes : Table("Votes") {
    val voteId = integer("voteId").autoIncrement()
    val userId = varchar("userId", 50) references Users.userId
    val workId = reference("workId", Works, onDelete = ReferenceOption.CASCADE)
    val voteType = varchar("voteType", 20) // 投票类型，例如 "UPVOTE", "DOWNVOTE"
    val voteDate = datetime("voteDate").defaultExpression(CurrentDateTime)

    override val primaryKey = PrimaryKey(voteId, name = "PK_Votes_vote_id")

    init {
        uniqueIndex("idx_votes_user_work", userId, workId)
    }
}