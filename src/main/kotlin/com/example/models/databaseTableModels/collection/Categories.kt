package com.example.models.databaseTableModels.collection

import org.jetbrains.exposed.dao.id.UUIDTable

object Categories : UUIDTable() {
    val name = varchar("name", 255)
}