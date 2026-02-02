package com.klikbanggai.news.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarked_posts")
data class BookmarkedPost(
    @PrimaryKey
    val id: Int,
    val title: String,
    val excerpt: String,
    val content: String,
    val date: String,
    val link: String,
    val slug: String,
    val featuredImageUrl: String?,
    val featuredImageThumbnail: String?,
    val authorName: String,
    val authorAvatar: String?,
    val categoriesJson: String,
    val bookmarkedAt: Long = System.currentTimeMillis()
)
