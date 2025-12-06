package com.example.models.databaseTableModels.community.post.mPost

import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.Table

// PostCategories 表，主键仍为 categoryId
object PostCategories : IntIdTable() {
    val name = varchar("name", 255).uniqueIndex()
}