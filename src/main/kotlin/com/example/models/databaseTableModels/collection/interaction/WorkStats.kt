package com.example.models.databaseTableModels.collection.interaction

import com.example.models.databaseTableModels.collection.Works
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.ReferenceOption

object WorkStats : UUIDTable("WorkStats") {
    val workId = reference("workId", Works, onDelete = ReferenceOption.CASCADE)

    val totalRating = float("totalRating").default(0f)
    val totalVotes = integer("totalVotes").default(0)

    val ratingCount = integer("ratingCount").default(0)
    val favoriteCount = integer("favoriteCount").default(0)
    val likedCount = integer("likedCount").default(0)
    val commentCount = integer("commentCount").default(0)
    val sharedCount = integer("sharedCount").default(0)
}