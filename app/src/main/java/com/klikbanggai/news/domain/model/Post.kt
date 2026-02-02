package com.klikbanggai.news.domain.model

data class Post(
    val id: Int,
    val title: String,
    val content: String,
    val excerpt: String,
    val date: String,
    val link: String,
    val slug: String,
    val featuredImageUrl: String?,
    val featuredImageThumbnail: String?,
    val authorName: String,
    val authorAvatar: String?,
    val categories: List<Category>,
    val isBookmarked: Boolean = false
)

data class Category(
    val id: Int,
    val name: String,
    val slug: String,
    val count: Int = 0,
    val parent: Int = 0
)

data class Author(
    val id: Int,
    val name: String,
    val avatarUrl: String?
)
