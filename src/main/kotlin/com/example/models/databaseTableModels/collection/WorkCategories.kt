package com.example.models.databaseTableModels.collection

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table

object WorkCategories : Table("WorkCategories") {
    val workId = reference("workId", Works.id, onDelete = ReferenceOption.CASCADE)
    val categoryId = reference("categoryId", Categories.id ,onDelete = ReferenceOption.CASCADE)

    // 联合主键
    override val primaryKey = PrimaryKey(workId, categoryId, name = "pk_WorkCategories")
}