package com.example.services.dataAccessServices.community.interfaces

import com.example.models.transmissionModels.community.content.ContentCreateRequest
import com.example.models.transmissionModels.community.content.ContentUpdateRequest
import com.example.models.transmissionModels.community.post.output.OutputMyPost
import com.example.models.transmissionModels.community.post.output.OutputPost
import java.util.*

interface IPostService {

    fun getFavoritedPostsByUser(userId: String): List<OutputMyPost>
    fun getPublishedPostsByUser(userId: String): List<OutputMyPost>
    fun getLikedPostsByUser(userId: String): List<OutputMyPost>

    /**
     * 创建新帖子
     *
     * @param userId 用户ID
     * @param title 帖子标题
     * @param description 帖子描述
     * @param contents 帖子内容列表，可以包含文本、图片、视频的组合
     * @param categories 帖子分类（可选）
     * @return 创建的帖子对象
     */
    fun createPost(
        userId: String,
        title: String,
        description: String,
        contents: List<ContentCreateRequest>,
        categories: List<String>,
        tags: List<String>
    ): OutputPost

    /**
     * 更新现有帖子
     *
     * @param postId 帖子ID
     * @param title 帖子标题（可选）
     * @param contents 帖子内容列表（可选）
     * @param categories 帖子分类（可选）
     * @return 更新帖子是否成功
     */
    fun updatePost(
        postId: UUID,
        title: String?,
        description: String?,
        tags: List<String>?,
        contents: List<ContentUpdateRequest>?,
        categories: List<String>?
    ): Boolean

    /**
     * 获取所有帖子
     *
     * @return 帖子列表
     */
    fun getAllPosts(): List<OutputPost?>

    /**
     * 根据帖子ID删除帖子
     *
     * @param postId 帖子ID
     * @return 删除帖子是否成功
     */
    fun deletePost(postId: UUID): Boolean

    /**
     * 根据帖子ID查询帖子
     *
     * @param postId 帖子ID
     * @return 帖子对象或null（如果未找到）
     */
    fun findPostById(postId: UUID): OutputPost?
}
