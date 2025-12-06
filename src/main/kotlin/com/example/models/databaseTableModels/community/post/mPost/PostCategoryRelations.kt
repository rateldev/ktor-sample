package com.example.models.databaseTableModels.community.post.mPost

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table

object PostCategoryRelations : Table("postCategoryRelations") {
    val postId = reference("postId", Posts, onDelete = ReferenceOption.CASCADE)
    val categoryId = reference("categoryId", PostCategories, onDelete = ReferenceOption.CASCADE)
}