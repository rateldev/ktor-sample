package com.example.utils.database

import com.example.models.databaseTableModels.auth.authToken.RefreshTokens
import com.example.models.databaseTableModels.auth.verification.VerificationCodes
import com.example.models.databaseTableModels.collection.Attachments
import com.example.models.databaseTableModels.collection.Categories
import com.example.models.databaseTableModels.collection.Reviews
import com.example.models.databaseTableModels.collection.Tags
import com.example.models.databaseTableModels.collection.WorkCategories
import com.example.models.databaseTableModels.collection.WorkTags
import com.example.models.databaseTableModels.collection.Works
import com.example.models.databaseTableModels.collection.interaction.CommentLikes
import com.example.models.databaseTableModels.collection.interaction.CommentReplies
import com.example.models.databaseTableModels.collection.interaction.Comments
import com.example.models.databaseTableModels.collection.interaction.Favorites
import com.example.models.databaseTableModels.collection.interaction.Likes
import com.example.models.databaseTableModels.collection.interaction.Ratings
import com.example.models.databaseTableModels.collection.interaction.ReplyLikes
import com.example.models.databaseTableModels.collection.interaction.Shares
import com.example.models.databaseTableModels.collection.interaction.Votes
import com.example.models.databaseTableModels.collection.interaction.WorkStats
import com.example.models.databaseTableModels.common.Notifications
import com.example.models.databaseTableModels.common.SocialLogins
import com.example.models.databaseTableModels.common.UserAddresses
import com.example.models.databaseTableModels.common.Users
import com.example.models.databaseTableModels.community.interaction.communication.Friendships
import com.example.models.databaseTableModels.community.interaction.communication.Messages
import com.example.models.databaseTableModels.community.post.PostStats
import com.example.models.databaseTableModels.community.interaction.comment.UserComments
import com.example.models.databaseTableModels.community.interaction.communication.FriendRequests
import com.example.models.databaseTableModels.community.interaction.favorite.UserFavorites
import com.example.models.databaseTableModels.community.interaction.like.UserLikes
import com.example.models.databaseTableModels.community.interaction.share.UserShares
import com.example.models.databaseTableModels.community.post.content.Contents
import com.example.models.databaseTableModels.community.post.content.ImageContents
import com.example.models.databaseTableModels.community.post.content.TextContents
import com.example.models.databaseTableModels.community.post.content.VideoContents
import com.example.models.databaseTableModels.community.post.mPost.PostCategories
import com.example.models.databaseTableModels.community.post.mPost.PostCategoryRelations
import com.example.models.databaseTableModels.community.post.mPost.PostTagRelations
import com.example.models.databaseTableModels.community.post.mPost.PostTags
import com.example.models.databaseTableModels.community.post.mPost.Posts
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseTables {

    private val authTables = arrayOf(
        Users,
        RefreshTokens,
        VerificationCodes,
        Notifications,
        SocialLogins,
        UserAddresses
    )

    private val collectionTables = arrayOf(
        Works,
        Tags,
        WorkTags,
        Categories,
        WorkCategories,
        Attachments,
        Reviews,
        WorkStats,
        Likes,
        Shares,
        Comments,
        CommentReplies,
        CommentLikes,
        Favorites,
        Ratings,
        Votes,
        ReplyLikes
    )

    private val communityTables = arrayOf(
        Posts,
        PostCategories,
        PostCategoryRelations,
        PostTags,
        PostTagRelations,
        Contents,
        TextContents,
        ImageContents,
        VideoContents,
        PostStats,
        UserLikes,
        UserComments,
        UserFavorites,
        UserShares,
        Friendships,
        Messages,
        FriendRequests
    )

    fun initAll() {
        transaction {
            SchemaUtils.create(
                *authTables,
                *collectionTables,
                *communityTables,
            )
        }
    }

    fun resetOnlyAuthModule() = transaction {
        SchemaUtils.drop(*authTables)
        SchemaUtils.create(*authTables)
    }

    // ---------- COLLECTION MODULE ----------
    fun resetCollectionModule() = transaction {
        SchemaUtils.drop(*collectionTables)
        SchemaUtils.create(*collectionTables)
    }

    fun dropOnlyCollectionModule() = transaction {
        SchemaUtils.drop(*collectionTables)
    }

    fun createOnlyCollectionModule() = transaction {
        SchemaUtils.create(*collectionTables)
    }

    // ---------- COMMUNITY MODULE ----------
    fun resetCommunityModule() = transaction {
        SchemaUtils.drop(*communityTables)
        SchemaUtils.create(*communityTables)
    }

    fun dropOnlyCommunityModule() = transaction {
        SchemaUtils.drop(*communityTables)
    }

    fun createOnlyCommunityModule() = transaction {
        SchemaUtils.create(*communityTables)
    }

    // ---------- ALL NON-AUTH TABLES ----------
    fun resetAllExceptAuth() = transaction {
        SchemaUtils.drop(*collectionTables, *communityTables)
        SchemaUtils.create(*collectionTables, *communityTables)
    }

    fun dropOnlyNonAuth() = transaction {
        SchemaUtils.drop(*collectionTables, *communityTables)
    }

    fun createOnlyNonAuth() = transaction {
        SchemaUtils.create(*collectionTables, *communityTables)
    }
}
