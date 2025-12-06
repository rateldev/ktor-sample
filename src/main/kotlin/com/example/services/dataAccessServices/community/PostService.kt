package com.example.services.dataAccessServices.community

import com.example.models.transmissionModels.community.content.*
import com.example.models.transmissionModels.community.post.PostStat
import com.example.models.transmissionModels.community.post.input.InputPost
import com.example.models.transmissionModels.community.post.output.OutputMyPost
import com.example.models.transmissionModels.community.post.output.OutputPost
import com.example.repositories.community.interfaces.IPostRepository
import com.example.repositories.community.interfaces.IContentRepository
import com.example.services.dataAccessServices.community.interfaces.IPostService
import com.example.services.dataAccessServices.community.interfaces.IPostStatService
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.util.UUID

class PostService(
    private val postRepository: IPostRepository,
    private val contentService: IContentRepository,
    private val postStatService: IPostStatService
) : IPostService {

    private fun createContentFromRequest(request: ContentCreateRequest): Content {
        return when (request.type) {
            ContentType.TextContent -> TextContent(
                contentId = UUID.randomUUID(), // 或使用数据库生成的ID
                order = request.order,
                text = request.text ?: throw IllegalArgumentException("Text is required for TextContent")
            )
            ContentType.ImageContent -> ImageContent(
                contentId = UUID.randomUUID(),
                order = request.order,
                imageUrl = request.imageUrl ?: throw IllegalArgumentException("Image URL is required for ImageContent")
            )
            ContentType.VideoContent -> VideoContent(
                contentId = UUID.randomUUID(),
                order = request.order,
                videoUrl = request.videoUrl ?: throw IllegalArgumentException("Video URL is required for VideoContent")
            )
        }
    }

    private fun insertContent(postId: UUID, contentRequest: ContentCreateRequest): UUID {
        // 根据 ContentCreateRequest 插入内容并获取 ID
        val content = createContentFromRequest(contentRequest)
        return contentService.insertContent(postId, content)
    }

    private fun insertContentDetail(contentId: UUID, contentRequest: ContentCreateRequest) {
        val content = createContentFromRequest(contentRequest)
        contentService.insertContentDetail(contentId, content)
    }

    private fun updateContentFromRequest(request: ContentUpdateRequest): Content {
        // 检查是否提供了 contentId 和 type
        val contentId = request.contentId
        val type = request.type ?: throw IllegalArgumentException("Content type is required")

        return when (type) {
            ContentType.TextContent -> {
                // 检查 text 是否为空，若为空抛出异常
                val text = request.text ?: throw IllegalArgumentException("Text content is required for TextContent")

                TextContent(
                    contentId = contentId, // 使用提供的 contentId
                    order = request.order ?: 0,  // 若 order 为空，默认值为 0
                    text = text
                )
            }
            ContentType.ImageContent -> {
                // 检查 imageUrl 是否为空，若为空抛出异常
                val imageUrl = request.imageUrl ?: throw IllegalArgumentException("Image URL is required for ImageContent")

                ImageContent(
                    contentId = contentId, // 使用提供的 contentId
                    order = request.order ?: 0,  // 若 order 为空，默认值为 0
                    imageUrl = imageUrl
                )
            }
            ContentType.VideoContent -> {
                // 检查 videoUrl 是否为空，若为空抛出异常
                val videoUrl = request.videoUrl ?: throw IllegalArgumentException("Video URL is required for VideoContent")

                VideoContent(
                    contentId = contentId, // 使用提供的 contentId
                    order = request.order ?: 0,  // 若 order 为空，默认值为 0
                    videoUrl = videoUrl
                )
            }
        }
    }


    override fun getLikedPostsByUser(userId: String): List<OutputMyPost> {
        return postRepository.findUserLikedPosts(userId)
    }

    override fun getFavoritedPostsByUser(userId: String): List<OutputMyPost> {
        return postRepository.findUserFavoritedPosts(userId)
    }

    override fun getPublishedPostsByUser(userId: String): List<OutputMyPost> {
        return postRepository.findUserPostedPosts(userId)
    }

    override fun createPost(
        userId: String,
        title: String,
        description: String,
        contents: List<ContentCreateRequest>,
        categories: List<String>,
        tags: List<String>
    ): OutputPost {
        return transaction {

            val newPostId = UUID.randomUUID()
            val post = InputPost(
                postId = newPostId,
                userId = userId,
                title = title,
                description = description,
                contents = contents.map { createContentFromRequest(it) },
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now(),
                categories = categories,
                tags = tags
            )

            // 将帖子存储到数据库并返回插入的 postId
            val savePostId = postRepository.addPartialPost(post)

            // 存储内容并关联到帖子
            contents.forEach { contentRequest ->
                val contentId = insertContent(savePostId, contentRequest)
                insertContentDetail(contentId, contentRequest)
            }

            // 存储标签并关联到帖子
            tags.forEach { tag ->
                postRepository.addTag(savePostId, tag)
            }

            // 存储种类并关联到帖子
            categories.forEach { category ->
                postRepository.addCategory(savePostId, category)
            }

            postStatService.createOrUpdatePostStats(
                PostStat(
                    postId = newPostId
                )
            )

            postRepository.findPostByPostId(savePostId)
        }
    }

    private fun OutputPost.toInputPost(): InputPost {
        return InputPost(
            postId = this.postId,
            userId = this.userId,
            title = this.title,
            description = this.description,
            categories = this.categories,
            tags = this.tags,
            contents = this.contents,
            createdAt = this.createdAt,
            updatedAt = this.updatedAt
        )
    }

    override fun updatePost(
        postId: UUID,
        title: String?,
        description: String?,
        tags: List<String>?,
        contents: List<ContentUpdateRequest>?,
        categories: List<String>?
    ): Boolean {
        // 查找现有的帖子
        val post = postRepository.findPostByPostId(postId)

        // 更新帖子字段
        val updatedPost = post.copy(
            title = title ?: post.title,
            userName = post.userName,
            categories = categories ?: post.categories,
            description = description ?: post.description,
            tags = tags ?: post.tags,
            updatedAt = LocalDateTime.now()
        )

        // 更新帖子信息
        postRepository.updatePartialPost(updatedPost.toInputPost())

        // 如果提供了内容列表，则更新或添加内容
        contents?.forEach { contentRequest ->
            try {
                // 将 ContentUpdateRequest 转换为具体的 Content 类型
                val content = updateContentFromRequest(contentRequest)

                // 更新内容或添加新内容
                if (contentService.getContentsByPostId(content.contentId).isEmpty()) {
                    val contentId = contentService.insertContent(postId, content)
                    contentService.insertContentDetail(contentId, content)
                } else {
                    contentService.updateContent(content)
                }
            } catch (e: IllegalArgumentException) {
                // 处理非法参数异常，通常是缺少必要字段
                println("更新内容失败: ${e.message}")
            }
        }
        return true
    }

    override fun getAllPosts(): List<OutputPost> {
        return postRepository.findAllPosts()
    }

    override fun deletePost(postId: UUID): Boolean {
        return transaction {
            // 首先删除与帖子关联的内容
            contentService.getContentsByPostId(postId).forEach { content ->
                contentService.removeContentFromPost(content.contentId)
            }

            // 然后删除帖子本身
            postRepository.delete(postId)
        }
    }

    override fun findPostById(postId: UUID): OutputPost {
        return postRepository.findPostByPostId(postId)
    }
}
