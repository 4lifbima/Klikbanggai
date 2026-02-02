package com.klikbanggai.news.domain.repository

import com.klikbanggai.news.domain.model.Category
import com.klikbanggai.news.domain.model.Post
import com.klikbanggai.news.util.Resource
import kotlinx.coroutines.flow.Flow

interface NewsRepository {

    fun getPosts(
        page: Int = 1,
        perPage: Int = 10,
        categoryId: Int? = null
    ): Flow<Resource<List<Post>>>

    fun getPost(id: Int): Flow<Resource<Post>>

    fun searchPosts(
        query: String,
        page: Int = 1,
        perPage: Int = 10
    ): Flow<Resource<List<Post>>>

    fun getCategories(): Flow<Resource<List<Category>>>

    // Bookmark operations
    fun getBookmarks(): Flow<List<Post>>

    fun isBookmarked(postId: Int): Flow<Boolean>

    suspend fun toggleBookmark(post: Post)

    suspend fun addBookmark(post: Post)

    suspend fun removeBookmark(postId: Int)
}
