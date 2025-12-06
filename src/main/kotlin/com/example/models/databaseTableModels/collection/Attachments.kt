package com.example.models.databaseTableModels.collection

import com.example.models.transmissionModels.collection.attachment.AttachmentType
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

object Attachments : Table("Attachments") {
    val workId = reference("workId", Works, onDelete = ReferenceOption.CASCADE)
    val attachmentId = integer("attachmentId").autoIncrement()
    val attachmentName = varchar("attachmentName", 255)
    val attachmentType = enumerationByName("attachmentType", 50, AttachmentType::class)
    val attachmentSize = long("attachmentSize")
    val attachmentUrl = varchar("attachmentUrl", 255)
    val uploadDate = datetime("uploadDate").defaultExpression(CurrentDateTime)

    override val primaryKey = PrimaryKey(attachmentId, name = "PK_Attachments_attachment_id")
}