package com.example.repositories.community

import com.example.models.databaseTableModels.community.post.content.*
import com.example.models.databaseTableModels.community.post.mPost.Posts
import com.example.models.transmissionModels.community.content.*
import com.example.repositories.community.interfaces.IContentRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

class ContentRepository : IContentRepository {

    // 插入内容到 Contents 表
    override fun insertContent(postId: UUID, content: Content): UUID = transaction {
        // 检查 postId 是否存在
        val postExists = Posts.selectAll().where { Posts.id eq postId }.count() > 0
        if (!postExists) {
            throw IllegalStateException("Post ID $postId does not exist in Posts table.")
        }

        // 插入 Contents 表，获取内容 ID
        val contentId = Contents.insertAndGetId {
            it[Contents.postId] = postId
            it[type] = content.type.name
            it[order] = content.order
        }
        contentId.value
    }

    // 根据内容类型插入到相应的细化表
    override fun insertContentDetail(contentId: UUID, content: Content) = transaction {
        when (content) {
            is TextContent -> {
                TextContents.insert {
                    it[TextContents.contentId] = contentId
                    it[text] = content.text
                }
            }
            is ImageContent -> {
                ImageContents.insert {
                    it[ImageContents.contentId] = contentId
                    it[imageUrl] = content.imageUrl
                }
            }
            is VideoContent -> {
                VideoContents.insert {
                    it[VideoContents.contentId] = contentId
                    it[videoUrl] = content.videoUrl
                }
            }
        }
    }

    override fun removeContentFromPost(contentId: UUID): Boolean = transaction {
        // 删除内容相关联的详细信息
        TextContents.deleteWhere { TextContents.contentId eq contentId }
        ImageContents.deleteWhere { ImageContents.contentId eq contentId }
        VideoContents.deleteWhere { VideoContents.contentId eq contentId }

        // 删除内容
        Contents.deleteWhere { id eq contentId } > 0
    }

    override fun updateContent(content: Content): Boolean = transaction {
        val updated = Contents.update({ Contents.id eq content.contentId }) {
            it[type] = content.type.name
            it[order] = content.order
        }

        when (content) {
            is TextContent -> {
                TextContents.update({ TextContents.contentId eq content.contentId }) {
                    it[text] = content.text
                }
            }
            is ImageContent -> {
                ImageContents.update({ ImageContents.contentId eq content.contentId }) {
                    it[imageUrl] = content.imageUrl
                }
            }
            is VideoContent -> {
                VideoContents.update({ VideoContents.contentId eq content.contentId }) {
                    it[videoUrl] = content.videoUrl
                }
            }
        }
        updated > 0
    }

    override fun getContentsByPostId(postId: UUID): List<Content> = transaction {
        val contents = mutableListOf<Content>()
        val contentEntries = Contents.selectAll().where { Contents.postId eq postId }.toList()

        contentEntries.forEach { row ->
            when (row[Contents.type]) {
                ContentType.TextContent.name -> {
                    val textContent = TextContents.selectAll().where { TextContents.contentId eq row[Contents.id] }
                        .firstOrNull()?.let {
                            TextContent(
                                contentId = row[Contents.id].value,
                                order = row[Contents.order],
                                text = it[TextContents.text]
                            )
                        }
                    if (textContent != null) contents.add(textContent)
                }

                ContentType.ImageContent.name -> {
                    val imageContent = ImageContents.selectAll().where { ImageContents.contentId eq row[Contents.id] }
                        .firstOrNull()?.let {
                            ImageContent(
                                contentId = row[Contents.id].value,
                                order = row[Contents.order],
                                imageUrl = it[ImageContents.imageUrl]
                            )
                        }
                    if (imageContent != null) contents.add(imageContent)
                }

                ContentType.VideoContent.name -> {
                    val videoContent = VideoContents.selectAll().where { VideoContents.contentId eq row[Contents.id] }
                        .firstOrNull()?.let {
                            VideoContent(
                                contentId = row[Contents.id].value,
                                order = row[Contents.order],
                                videoUrl = it[VideoContents.videoUrl]
                            )
                        }
                    if (videoContent != null) contents.add(videoContent)
                }
            }
        }
        contents.sortedBy { it.order }
    }
}
