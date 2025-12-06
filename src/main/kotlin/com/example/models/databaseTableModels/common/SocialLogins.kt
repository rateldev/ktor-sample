package com.example.models.databaseTableModels.common

import org.jetbrains.exposed.sql.Table

object SocialLogins : Table() {
    val id = uuid("id").autoGenerate()
    val provider = varchar("provider", 50)
    val socialId = varchar("social_id", 100)
    val userId = varchar("user_id", 50).references(Users.userId)
    override val primaryKey = PrimaryKey(id)
}
