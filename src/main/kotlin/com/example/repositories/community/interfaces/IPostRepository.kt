package com.example.repositories.community.interfaces

import com.example.models.transmissionModels.community.content.Content
import com.example.models.transmissionModels.community.post.UpdatePostRequest
import com.example.models.transmissionModels.community.post.input.InputPost
import com.example.models.transmissionModels.community.post.output.OutputMyPost
import com.example.models.transmissionModels.community.post.output.OutputPost
import java.util.*

interface IPostRepository {
    fun findUserFavoritedPosts(userId: String): List<OutputMyPost>


    fun findUserLikedPosts(userId: String): List<OutputMyPost>


    fun findUserPostedPosts(userId: String): List<OutputMyPost>


    fun findPostByPostId(postId: UUID): OutputPost


    fun findAllPosts(): List<OutputPost>


    fun findByCategory(category: String): List<OutputPost>


    fun addTag(postId: UUID, tag: String): Boolean


    fun removeTag(postId: UUID, tag: String): Boolean


    fun findPostsByTag(tag: String): List<OutputPost>


    fun addPartialPost(post: InputPost): UUID


    fun updatePartialPost(post: InputPost): Boolean


    fun delete(postId: UUID): Boolean


    fun getPostTags(postId: UUID): List<String>


    fun getPostContents(postId: UUID): List<Content>


    fun removeCategory(postId: UUID, category: String): Boolean


    fun addCategory(postId: UUID, category: String): Boolean


    fun getPostCategories(postId: UUID): List<String>
}
