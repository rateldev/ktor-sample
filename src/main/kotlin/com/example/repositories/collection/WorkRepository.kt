package com.example.repositories.collection

import com.example.models.databaseTableModels.collection.Attachments
import com.example.models.databaseTableModels.collection.Categories
import com.example.models.databaseTableModels.collection.Reviews
import com.example.models.databaseTableModels.collection.Tags
import com.example.models.databaseTableModels.collection.WorkCategories
import com.example.models.databaseTableModels.collection.WorkTags
import com.example.models.databaseTableModels.collection.Works
import com.example.models.databaseTableModels.collection.interaction.Favorites
import com.example.models.databaseTableModels.collection.interaction.Likes
import com.example.models.databaseTableModels.collection.interaction.Ratings
import com.example.models.databaseTableModels.collection.interaction.Shares
import com.example.models.databaseTableModels.collection.interaction.Votes
import com.example.models.databaseTableModels.common.Users
import com.example.models.transmissionModels.collection.attachment.Attachment
import com.example.models.transmissionModels.collection.attachment.AttachmentInput
import com.example.models.transmissionModels.collection.review.ReviewRecord
import com.example.models.transmissionModels.collection.work.input.InputWork
import com.example.models.transmissionModels.collection.work.PartialWork
import com.example.models.transmissionModels.collection.work.WorkReviewStatus
import com.example.models.transmissionModels.collection.work.output.OutputMyWork
import com.example.models.transmissionModels.collection.work.output.OutputWork
import com.example.repositories.collection.interfaces.IWorkRepository
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.util.UUID

class WorkRepository : IWorkRepository {

    override fun addReviewRecord(record: ReviewRecord): Boolean {
        return transaction {
            Reviews.insert {
                it[workId] = record.workId
                it[reviewId] = UUID.randomUUID().toString()
                it[reviewerId] = record.reviewerId
                it[reviewStatus] = record.reviewStatus
                it[reviewDate] = LocalDateTime.now()
                it[comments] = record.comments
            }
            true
        }
    }

    override fun findLikedWorksByUser(userId: String): List<OutputMyWork> {
        return transaction {
            Works.innerJoin(Likes).selectAll().where { Likes.userId eq userId }
                .map { it.toMyWork(userId) }
        }
    }

    override fun findFavoritedWorksByUser(userId: String): List<OutputMyWork> {
        return transaction {
            Works.innerJoin(Favorites).selectAll().where { Favorites.userId eq userId }
                .map { it.toMyWork(userId) }
        }
    }

    override fun findPublishedWorksByUser(userId: String): List<OutputMyWork> {
        return transaction {
            Works.selectAll().where { Works.authorId eq userId }
                .map { it.toMyWork(userId) }
        }
    }

    override fun findWorksByStatus(status: WorkReviewStatus): List<OutputWork> {
        return transaction {
            Works.selectAll().where { Works.reviewStatus eq status }
                .map { it.toWork() }
        }
    }

    override fun updateWorkStatus(workId: UUID, status: WorkReviewStatus): Boolean {
        return transaction {
            Works.update({ Works.id eq workId }) {
                it[reviewStatus] = status
            } > 0
        }
    }

    override fun findWorksByKeyword(keyword: String): List<OutputWork> {
        return transaction {
            Works.selectAll().where { Works.title like "%$keyword%" or (Works.description like "%$keyword%") }
                .map { it.toWork() }
        }
    }

    override fun findWorksByTag(tag: String): List<OutputWork> {
        return transaction {
            Works.innerJoin(Tags).selectAll().where { Tags.name eq tag }
                .map { it.toWork() }
        }
    }
    // 入库操作
    override fun createWork(
        categories: List<String>,
        tags: List<String>,
        work: InputWork,
        attachments: List<Attachment>
    ): UUID {
        return transaction {
            // 1. 插入作品基本信息到 Works 表
            val workId = Works.insertAndGetId { row ->
                row[authorId] = work.authorId
                row[title] = work.title
                row[description] = work.description
                row[updateAt] = LocalDateTime.now()
                row[uploadDate] = LocalDateTime.now()
                row[reviewStatus] = WorkReviewStatus.PENDING
            }.value

            // 2. 插入分类信息到 WorkCategories 中间表
            categories.forEach { categoryName ->
                val categoryId = Categories.selectAll().where { Categories.name eq categoryName }
                    .map { it[Categories.id] }
                    .firstOrNull() ?: Categories.insertAndGetId { it[name] = categoryName }

                WorkCategories.insert {
                    it[WorkCategories.workId] = workId
                    it[WorkCategories.categoryId] = categoryId
                }
            }

            // 3. 插入标签信息到 WorkTags 中间表
            tags.forEach { tagName ->
                val tagId = Tags.selectAll().where { Tags.name eq tagName }
                    .map { it[Tags.id] }
                    .firstOrNull() ?: Tags.insertAndGetId { it[name] = tagName }

                WorkTags.insert {
                    it[WorkTags.workId] = workId
                    it[WorkTags.tagId] = tagId
                }
            }

            // 4. 插入附件信息到 Attachments 表
            attachments.forEach { attachment ->
                Attachments.insert {
                    it[Attachments.workId] = workId
                    it[attachmentName] = attachment.attachmentName
                    it[attachmentType] = attachment.attachmentType
                    it[attachmentUrl] = attachment.attachmentUrl
                    it[attachmentSize] = attachment.attachmentSize
                    it[uploadDate] = LocalDateTime.now()
                }
            }
            // 返回新创建作品的 ID
            workId
        }
    }

    override fun updateWork(
        work: PartialWork,
        attachments: List<AttachmentInput>,
        workId: UUID,
    ): Boolean {
        return transaction {
            try {
                // 更新作品基本信息
                val rowsUpdated = Works.update({ Works.id eq workId }) {
                    it[title] = work.title
                    it[description] = work.description
                    it[updateAt] = LocalDateTime.now()
                    it[reviewStatus] = WorkReviewStatus.PENDING // 重置审核状态
                }

                // 如果没有更新任何行，返回 false
                if (rowsUpdated == 0) {
                    println("No rows updated for workId: $workId")
                    return@transaction false
                }

                // 删除旧附件
                Attachments.deleteWhere { Attachments.workId eq workId }

                // 插入新附件
                attachments.forEach { attachment ->
                    Attachments.insert {
                        it[Attachments.workId] = workId
                        it[attachmentName] = attachment.attachmentName
                        it[attachmentType] = attachment.attachmentType
                        it[attachmentUrl] = attachment.attachmentUrl
                        it[attachmentSize] = attachment.attachmentSize
                        it[uploadDate] = LocalDateTime.now()
                    }
                }

                // 所有操作成功，返回 true
                true
            } catch (e: Exception) {
                // 记录异常，回滚事务
                e.printStackTrace()
                false
            }
        }
    }

    override fun deleteWork(workId: UUID): Boolean = transaction {
        // 删除作品关联的附件
        Attachments.deleteWhere { Attachments.workId eq workId }

        // 删除作品
        val deletedRows = Works.deleteWhere { id eq workId }

        // 判断是否删除成功
        deletedRows > 0
    }

    override fun likeWork(userId: String, workId: UUID): Boolean {
        return transaction {
            try {
                Likes.insertIgnore {
                    it[Likes.userId] = userId
                    it[Likes.workId] = workId
                    it[likeDate] = LocalDateTime.now()
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    override fun unlikeWork(userId: String, workId: UUID): Boolean {
        return transaction {
            Likes.deleteWhere {
                (Likes.userId eq userId) and (Likes.workId eq EntityID(workId, Works))
            } > 0
        }
    }

    override fun favoriteWork(userId: String, workId: UUID): Boolean {
        return transaction {
            try {
                Favorites.insertIgnore {
                    it[Favorites.userId] = userId
                    it[Favorites.workId] = workId
                    it[favoriteDate] = LocalDateTime.now()
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    override fun unfavoriteWork(userId: String, workId: UUID): Boolean {
        return transaction {
            Favorites.deleteWhere {
                (Favorites.userId eq userId) and (Favorites.workId eq EntityID(workId, Works))
            } > 0
        }
    }

    override fun shareWork(userId: String, workId: UUID, platform: String): Boolean {
        return transaction {
            try {
                Shares.insertIgnore {
                    it[Shares.userId] = userId
                    it[Shares.workId] = workId
                    it[Shares.platform] = platform
                    it[shareDate] = LocalDateTime.now()
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    override fun rateWork(userId: String, workId: UUID, ratingValue: Int): Boolean {
        return transaction {
            try {
                // 如果用户已评分，则更新评分
                val existingRating = Ratings.selectAll().where {
                    (Ratings.userId eq userId) and (Ratings.workId eq EntityID(workId, Works))
                }.singleOrNull()

                if (existingRating != null) {
                    Ratings.update({ (Ratings.userId eq userId) and (Ratings.workId eq EntityID(workId, Works)) }) {
                        it[Ratings.ratingValue] = ratingValue
                        it[ratingDate] = LocalDateTime.now()
                    }
                } else {
                    // 否则插入新的评分
                    Ratings.insert {
                        it[Ratings.userId] = userId
                        it[Ratings.workId] = EntityID(workId, Works)
                        it[Ratings.ratingValue] = ratingValue
                        it[ratingDate] = LocalDateTime.now()
                    }
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    override fun voteWork(userId: String, workId: UUID, voteType: String): Boolean {
        return transaction {
            try {
                // 如果用户已投票，则更新投票
                val existingVote = Votes.selectAll().where {
                    (Votes.userId eq userId) and (Votes.workId eq EntityID(workId, Works))
                }.singleOrNull()

                if (existingVote != null) {
                    Votes.update({ (Votes.userId eq userId) and (Votes.workId eq EntityID(workId, Works)) }) {
                        it[Votes.voteType] = voteType
                        it[voteDate] = LocalDateTime.now()
                    }
                } else {
                    // 否则插入新的投票
                    Votes.insert {
                        it[Votes.userId] = userId
                        it[Votes.workId] = EntityID(workId, Works)
                        it[Votes.voteType] = voteType
                        it[voteDate] = LocalDateTime.now()
                    }
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }



    override fun getLikedWorksByUser(userId: String): List<OutputMyWork> {
        return transaction {
            (Likes innerJoin Works).selectAll().where { Likes.userId eq userId }
                .map { it.toMyWork(userId) }
        }
    }

    // 出库操作
    override fun getApprovedWorks(): List<OutputWork> {
        return transaction {
            Works.selectAll().where { Works.reviewStatus eq WorkReviewStatus.APPROVED }
                .map { it.toWork() }
        }
    }

    // 出库操作
    override fun getWorkById(workId: UUID): OutputWork? {
        return transaction {
            Works.selectAll().where { Works.id eq workId }
                .map { it.toWork() }.firstOrNull()
        }
    }

    // 出库操作
    override fun getCategoriesByWorkId(workId: UUID): List<String> {
        return transaction {
            // 从 WorkCategories 表中选择与 workId 相关的分类
            WorkCategories
                .innerJoin(Categories)  // 假设 WorkCategories 是连接 Works 和 Categories 的中间表
                .selectAll().where { WorkCategories.workId eq workId }
                .map { it[Categories.name] } // 取出类别的名称
        }
    }

    // 出库操作
    override fun getTagsByWorkId(workId: UUID): List<String> {
        return transaction {
            WorkTags
                .innerJoin(Tags)
                .selectAll().where { WorkTags.workId eq workId }
                .map { it[Tags.name] }
        }
    }

    // 出库操作
    override fun getAttachmentsByWorkId(workId: UUID): List<Attachment> {
        return transaction {
            Attachments
                .selectAll().where { Attachments.workId eq workId }
                .map { it.toAttachment() }
        }
    }

    private fun  getUsernameByUserId(userId: String): String {
        return transaction {
            Users
                .selectAll().where { Users.userId eq userId }
                .map { it[Users.username] }
                .single()
        }
    }

    // 出库操作
    private fun ResultRow.toWork(): OutputWork {
        return OutputWork(
            workId = this[Works.id].value,
            authorId = this[Works.authorId],
            username = getUsernameByUserId(this[Works.authorId]),
            title = this[Works.title],
            description = this[Works.description],
            submitDate = LocalDateTime.now(),
            updateDate = LocalDateTime.now(),
            categories = getCategoriesByWorkId(this[Works.id].value),
            tags = getTagsByWorkId(this[Works.id].value),
            attachment = getAttachmentsByWorkId(this[Works.id].value),
        )
    }

    private fun ResultRow.toMyWork(userId: String): OutputMyWork {
        val workId = this[Works.id].value
        return OutputMyWork(
            workId = this[Works.id].value,
            authorId = this[Works.authorId],
            username = getUsernameByUserId(userId),
            title = this[Works.title],
            description = this[Works.description],
            submitDate = LocalDateTime.now(),
            updateDate = LocalDateTime.now(),
            tags = getTagsByWorkId(this[Works.id].value),
            reviewStatus = this[Works.reviewStatus],
            // 判断该用户是否对该作品点了赞
            isLiked = !Likes
                .selectAll().where { (Likes.userId eq userId) and (Likes.workId eq workId) }
                .empty(),
            // 判断该用户是否收藏了该作品
            isFavorited = !Favorites
                .selectAll().where { (Favorites.userId eq userId) and (Favorites.workId eq workId) }
                .empty()
        )
    }

    private fun ResultRow.toAttachment(): Attachment {
        return Attachment(
            attachmentId = this[Attachments.attachmentId],
            workId = this[Attachments.workId].value,
            attachmentUrl = this[Attachments.attachmentUrl],
            attachmentName = this[Attachments.attachmentName],
            attachmentSize = this[Attachments.attachmentSize],
            attachmentType = this[Attachments.attachmentType],
            uploadAt = this[Attachments.uploadDate],
        )
    }
}