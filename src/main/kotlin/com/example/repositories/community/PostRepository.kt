package com.example.repositories.community

import com.example.models.databaseTableModels.common.Users
import com.example.models.databaseTableModels.community.interaction.favorite.UserFavorites
import com.example.models.databaseTableModels.community.interaction.like.UserLikes
import com.example.models.databaseTableModels.community.post.content.*
import com.example.models.databaseTableModels.community.post.mPost.*
import com.example.models.transmissionModels.community.content.*
import com.example.models.transmissionModels.community.post.UpdatePostRequest
import com.example.models.transmissionModels.community.post.input.InputPost
import com.example.models.transmissionModels.community.post.output.OutputMyPost
import com.example.models.transmissionModels.community.post.output.OutputPost
import com.example.repositories.community.interfaces.IPostRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.util.*

class PostRepository : IPostRepository {
    /**
     * 出库操作
     * 根据用户ID查询并返回符合条件的推送列表
     * */
    override fun findUserPostedPosts(userId: String): List<OutputMyPost> {
        return transaction {
            Posts
                .selectAll().where { Posts.userId eq userId }
                .map { it.toMyPost(userId) }
        }
    }



    override fun findUserLikedPosts(userId: String): List<OutputMyPost> {
        return transaction {
            UserLikes
                .join(Posts, JoinType.INNER) { UserLikes.targetId eq Posts.id }
                .selectAll().where { UserLikes.userId eq userId }
                .map { it.toMyPost(userId) }
        }
    }


    override fun findUserFavoritedPosts(userId: String): List<OutputMyPost> {
        return transaction {
            UserFavorites
                .join(Posts, JoinType.INNER) { UserFavorites.targetId eq Posts.id }
                .selectAll().where { UserFavorites.userId eq userId }
                .map { it.toMyPost(userId) }
        }
    }


    /**
     * 入库操作
     * 根据提供的PostId为特定推送添加相应标签
     * */
    override fun addTag(postId: UUID, tag: String): Boolean = transaction {
        val tagId = PostTags.selectAll().where { PostTags.name eq tag }
            .map { it[PostTags.id] }
            .singleOrNull() ?: PostTags.insertAndGetId { it[name] = tag }

        val exists = PostTagRelations.selectAll()
            .where { (PostTagRelations.postId eq postId) and (PostTagRelations.tagId eq tagId) }.count() > 0

        if (!exists) {
            PostTagRelations.insert {
                it[PostTagRelations.postId] = postId
                it[PostTagRelations.tagId] = tagId.value
            }
            true
        } else {
            false
        }
    }

    /**
     * 入库操作
     * 根据特定的PostId移除相应的tag
     * */
    override fun removeTag(postId: UUID, tag: String): Boolean = transaction {
        val tagId = PostTags.selectAll().where { PostTags.name eq tag }
            .map { it[PostTags.id] }
            .singleOrNull() ?: return@transaction false

        PostTagRelations.deleteWhere {
            (PostTagRelations.postId eq postId) and (PostTagRelations.tagId eq tagId)
        } > 0
    }

    /**
     * 出库操作
     * 查询被标记为特定标签的所有推送
     * */
    override fun findPostsByTag(tag: String): List<OutputPost> = transaction {
        (PostTags innerJoin PostTagRelations innerJoin Posts)
            .selectAll().where { PostTags.name eq tag }
            .map { it.toPost() }
    }
    /**
     * 出库操作
     * 查询被分类为特定种类的所有推送
     * */
    override fun findByCategory(category: String): List<OutputPost> = transaction {
        (PostCategories innerJoin PostCategoryRelations innerJoin Posts)
            .selectAll().where { PostCategories.name eq category }
            .map { it.toPost() }
    }

    /**
     * 入库操作
     * 在存储与该Post关联的Tags，Categories和Contents之前，确保已有posts表中已有postId
     * 返回UUID类型的postId，方便服务层根据其postId插入其他关联表
     * */
    override fun addPartialPost(post: InputPost): UUID = transaction {
        val postId = Posts.insertAndGetId {
            it[id] = post.postId
            it[userId] = post.userId
            it[title] = post.title
            it[description] = post.description
            it[createdAt] = post.createdAt
            it[updatedAt] = post.updatedAt
        }
        postId.value
    }

    /**
     * 入库操作
     * 更新推送的部分字段
     * */
    override fun updatePartialPost(post: InputPost): Boolean = transaction {
        // 检查指定的 postId 是否存在
        val existingPost = Posts.selectAll().where { Posts.id eq post.postId }.singleOrNull()
        if (existingPost == null) {
            // 如果记录不存在，返回 false
            return@transaction false
        }

        // 执行更新操作
        val updatedRows = Posts.update({ Posts.id eq post.postId }) {
            it[title] = post.title
            it[description] = post.description
            it[updatedAt] = post.updatedAt
        }

        // 检查是否有行被更新
        updatedRows > 0
    }


    override fun findPostByPostId(postId: UUID): OutputPost {
        return transaction {
            Posts.selectAll().where { Posts.id eq postId }.single().toPost()
        }
    }

    // 根据推送ID删除相应的推送存储
    override fun delete(postId: UUID): Boolean = transaction {
        Posts.deleteWhere { id eq postId } > 0
    }

    /**
     * 入库操作
     * 删除特定推送相关的的种类
     * 此操作为管理员级别操作
     * */
    override fun removeCategory(postId: UUID, category: String): Boolean= transaction {
        // 查询分类表中是否存在对应名称的分类
        val categoryId = PostCategories.selectAll().where { PostCategories.name eq category }
            .map { it[PostCategories.id] }
            .singleOrNull() ?: return@transaction false // 如果分类不存在，直接返回 false

        // 删除帖子和分类之间的关系
        PostCategoryRelations.deleteWhere {
            (PostCategoryRelations.postId eq postId) and (PostCategoryRelations.categoryId eq categoryId)
        } > 0 // 返回删除是否成功
    }

    /**
     * 入库操作
     * 根据特定的 postId 和 种类分类 在数据库中添加与 posts 关联的种类
     * */
    override fun addCategory(postId: UUID, category: String): Boolean = transaction {
        // 查询分类表中是否已有对应名称的分类
        val categoryId = PostCategories.selectAll().where { PostCategories.name eq category }
            .map { it[PostCategories.id] }
            .singleOrNull() ?: PostCategories.insertAndGetId { it[name] = category } // 如果分类不存在，则插入新分类并获取ID

        // 检查分类和帖子之间的关系是否已存在
        val exists = PostCategoryRelations.selectAll()
            .where { (PostCategoryRelations.postId eq postId) and (PostCategoryRelations.categoryId eq categoryId) }.count() > 0

        // 如果关系不存在，则插入新关系
        if (!exists) {
            PostCategoryRelations.insert {
                it[PostCategoryRelations.postId] = postId
                it[PostCategoryRelations.categoryId] = categoryId
            }
            true // 返回成功标志
        } else {
            false // 如果关系已存在，则返回失败标志
        }
    }

    /**
     * 出库操作
     * 根据特定推送的 postId 返回特定顺序的 Content 列表
     * */
    override fun getPostContents(postId: UUID): List<Content> = transaction {

        // 创建一个可变列表以打包返回Content类型的列表
        val contents = mutableListOf<Content>()
        // 将特定推送相关的 contents 从 Contents表中查询出并转化为列表项
        val contentEntries = Contents.selectAll().where { Contents.postId eq postId }.toList()

        contentEntries.forEach { row ->
            when (row[Contents.type]) {
                ContentType.TextContent.name -> {
                    val textContent = TextContents
                        .selectAll().where { TextContents.contentId eq row[Contents.id] }
                        .firstOrNull() ?. let {
                            TextContent(
                                contentId = row[Contents.id].value,
                                order = row[Contents.order],
                                text = it[TextContents.text]
                            )
                        }
                    if (textContent != null) contents.add(textContent)
                }

                ContentType.ImageContent.name -> {
                    val imageContent = ImageContents
                        .selectAll().where { ImageContents.contentId eq row[Contents.id] }
                        .firstOrNull() ?. let {
                            ImageContent(
                                contentId = row[Contents.id].value,
                                order = row[Contents.order],
                                imageUrl = it[ImageContents.imageUrl]
                            )
                        }
                    if (imageContent != null) contents.add(imageContent)
                }

                ContentType.VideoContent.name -> {
                    val videoContent = VideoContents
                        .selectAll().where { VideoContents.contentId eq row[Contents.id] }
                        .firstOrNull() ?. let {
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

    /**
     * 出库操作
     * 根据postId查询特定Post相关的种类
     * 并返回种类列表
     * */
    override fun getPostCategories(postId: UUID): List<String> = transaction {
        PostCategoryRelations.join(
            PostCategories,
            JoinType.INNER,
            onColumn = PostCategoryRelations.categoryId,
            otherColumn = PostCategories.id
        )
            .selectAll().where { PostCategoryRelations.postId eq postId }
            .map { it[PostCategories.name] }
    }

    /**
     * 出库操作
     * 根据postId查询特定Post相关的标签
     * 并返回标签列表
     * */
    override fun getPostTags(postId: UUID): List<String> = transaction {
        PostTagRelations.join(
            PostTags,
            JoinType.INNER,
            onColumn = PostTagRelations.tagId,
            otherColumn = PostTags.id
        )
            .selectAll().where { PostTagRelations.postId eq postId }
            .map { it[PostTags.name] }
    }

    /**
     * 出库操作
     * 返回数据库中所有的推送
     * */
    override fun findAllPosts(): List<OutputPost> = transaction {
        Posts.selectAll()
            .map { it.toPost() }
    }

    private fun  getUsernameByUserId(userId: String): String {
        return transaction {
            Users
                .selectAll().where { Users.userId eq userId }
                .map { it[Users.username] }
                .single()
        }
    }

    /**
     * 出库操作私密方法
     * 将数据库中已存储完备的数据库表遍历转化为 完整 Post 传输模型
     * */
    private fun ResultRow.toPost(): OutputPost {
        return OutputPost(
            postId = this[Posts.id].value,
            userId = this[Posts.userId],
            userName = getUsernameByUserId(this[Posts.userId]),
            title = this[Posts.title],
            description = this[Posts.description],
            createdAt = this[Posts.createdAt],
            updatedAt = this[Posts.updatedAt],
            categories = getPostCategories(this[Posts.id].value),
            tags = getPostTags(this[Posts.id].value),
            contents = getPostContents(this[Posts.id].value),
        )
    }

    private fun ResultRow.toMyPost(userId: String): OutputMyPost {
        val postId = this[Posts.id].value
        return OutputMyPost(
            postId = postId,
            userId = this[Posts.userId],
            userName = getUsernameByUserId(userId),
            title = this[Posts.title],
            description = this[Posts.description],
            tags = getPostTags(this[Posts.id].value),
            createdAt = this[Posts.createdAt],
            updatedAt = this[Posts.updatedAt],
            likedAt = if (isPostLiked(userId, postId)) LocalDateTime.now() else null,
            favoritedAt = if (isPostFavorited(userId, postId)) LocalDateTime.now() else null
        )
    }

    private fun isPostLiked(userId: String, postId: UUID): Boolean {
        return !UserLikes
            .selectAll().where { (UserLikes.userId eq userId) and (UserLikes.targetId eq postId) }
            .empty()
    }

    private fun isPostFavorited(userId: String, postId: UUID): Boolean {
        return !UserFavorites
            .selectAll().where { (UserFavorites.userId eq userId) and (UserFavorites.targetId eq postId) }
            .empty()
    }

}
