package com.example.models.databaseTableModels.collection.interaction

import com.example.models.databaseTableModels.collection.Works
import com.example.models.databaseTableModels.common.Users
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

object Favorites : Table("Favorites") {
    val favoriteId = integer("favoriteId").autoIncrement()
    val userId = varchar("userId", 50).references(Users.userId)
    val workId = reference("workId", Works, onDelete = ReferenceOption.CASCADE)
    val favoriteDate = datetime("favoriteDate").defaultExpression(CurrentDateTime)

    override val primaryKey = PrimaryKey(favoriteId, name = "PK_Favorites_favorite_id")

    init {
        uniqueIndex("idx_favorites_user_content", userId, workId)
    }
}
