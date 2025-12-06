package com.example.repositories.community.interfaces

import com.example.models.transmissionModels.community.content.Content
import org.jetbrains.exposed.sql.statements.InsertStatement
import java.util.UUID

interface IContentRepository {
    fun insertContent(postId: UUID, content: Content): UUID

    fun insertContentDetail(contentId: UUID, content: Content): InsertStatement<Number>

    /**
     * 从帖子中移除指定的内容项
     *
     * @param contentId 内容项ID
     * @return 移除内容是否成功
     */
    fun removeContentFromPost(contentId: UUID): Boolean

    /**
     * 更新帖子中的内容项
     *
     * @param content 内容对象
     * @return 更新内容是否成功
     */
    fun updateContent(content: Content): Boolean

    /**
     * 获取帖子的所有内容
     *
     * @param postId 帖子ID
     * @return 内容列表
     */
    fun getContentsByPostId(postId: UUID): List<Content>
}
