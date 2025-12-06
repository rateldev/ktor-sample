package com.example.models.databaseTableModels.collection

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table

object WorkTags : Table("WorkTags") {
    val workId = reference("workId", Works, onDelete = ReferenceOption.CASCADE)
    val tagId = reference("tagId", Tags, onDelete = ReferenceOption.CASCADE)

    // 可以加上联合主键约束
    override val primaryKey = PrimaryKey(workId, tagId, name = "pk_WorkTags")
}