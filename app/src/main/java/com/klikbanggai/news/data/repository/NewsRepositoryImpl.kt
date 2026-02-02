package com.klikbanggai.news.data.repository

import com.klikbanggai.news.data.local.BookmarkDao
import com.klikbanggai.news.data.mapper.toBookmarkedPost
import com.klikbanggai.news.data.mapper.toCategory
import com.klikbanggai.news.data.mapper.toPost
import com.klikbanggai.news.data.remote.WordPressApi
import com.klikbanggai.news.domain.model.Category
import com.klikbanggai.news.domain.model.Post
import com.klikbanggai.news.domain.repository.NewsRepository
import com.klikbanggai.news.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NewsRepositoryImpl @Inject constructor(
    private val api: WordPressApi,
    private val bookmarkDao: BookmarkDao
) : NewsRepository {

    override fun getPosts(
        page: Int,
        perPage: Int,
        categoryId: Int?
    ): Flow<Resource<List<Post>>> = flow {
        emit(Resource.Loading())

        try {
            val bookmarkedIds = bookmarkDao.getAllBookmarks()
                .first()
                .map { it.id }
                .toSet()

            val posts = api.getPosts(
                page = page,
                perPage = perPage,
                categoryId = categoryId
            ).map { it.toPost(bookmarkedIds) }

            emit(Resource.Success(posts))
        } catch (e: HttpException) {
            emit(Resource.Error(
                message = "Terjadi kesalahan server: ${e.message()}",
                data = null
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Tidak dapat terhubung ke server. Periksa koneksi internet Anda.",
                data = null
            ))
        } catch (e: Exception) {
            emit(Resource.Error(
                message = "Terjadi kesalahan: ${e.localizedMessage}",
                data = null
            ))
        }
    }

    override fun getPost(id: Int): Flow<Resource<Post>> = flow {
        emit(Resource.Loading())

        try {
            val isBookmarked = bookmarkDao.isBookmarkedSync(id)
            val bookmarkedIds = if (isBookmarked) setOf(id) else emptySet()

            val post = api.getPost(id).toPost(bookmarkedIds)
            emit(Resource.Success(post))
        } catch (e: HttpException) {
            // Try to get from bookmarks if network fails
            val bookmarkedPost = bookmarkDao.getBookmarkById(id)
            if (bookmarkedPost != null) {
                emit(Resource.Success(bookmarkedPost.toPost()))
            } else {
                emit(Resource.Error(
                    message = "Terjadi kesalahan server: ${e.message()}",
                    data = null
                ))
            }
        } catch (e: IOException) {
            // Try to get from bookmarks for offline reading
            val bookmarkedPost = bookmarkDao.getBookmarkById(id)
            if (bookmarkedPost != null) {
                emit(Resource.Success(bookmarkedPost.toPost()))
            } else {
                emit(Resource.Error(
                    message = "Tidak dapat terhubung ke server. Periksa koneksi internet Anda.",
                    data = null
                ))
            }
        } catch (e: Exception) {
            emit(Resource.Error(
                message = "Terjadi kesalahan: ${e.localizedMessage}",
                data = null
            ))
        }
    }

    override fun searchPosts(
        query: String,
        page: Int,
        perPage: Int
    ): Flow<Resource<List<Post>>> = flow {
        emit(Resource.Loading())

        if (query.isBlank()) {
            emit(Resource.Success(emptyList()))
            return@flow
        }

        try {
            val bookmarkedIds = bookmarkDao.getAllBookmarks()
                .first()
                .map { it.id }
                .toSet()

            val posts = api.searchPosts(
                query = query,
                page = page,
                perPage = perPage
            ).map { it.toPost(bookmarkedIds) }

            emit(Resource.Success(posts))
        } catch (e: HttpException) {
            emit(Resource.Error(
                message = "Terjadi kesalahan server: ${e.message()}",
                data = null
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Tidak dapat terhubung ke server. Periksa koneksi internet Anda.",
                data = null
            ))
        } catch (e: Exception) {
            emit(Resource.Error(
                message = "Terjadi kesalahan: ${e.localizedMessage}",
                data = null
            ))
        }
    }

    override fun getCategories(): Flow<Resource<List<Category>>> = flow {
        emit(Resource.Loading())

        try {
            val categories = api.getCategories()
                .map { it.toCategory() }
                .filter { it.count > 0 }
                .sortedByDescending { it.count }

            emit(Resource.Success(categories))
        } catch (e: HttpException) {
            emit(Resource.Error(
                message = "Terjadi kesalahan server: ${e.message()}",
                data = null
            ))
        } catch (e: IOException) {
            emit(Resource.Error(
                message = "Tidak dapat terhubung ke server. Periksa koneksi internet Anda.",
                data = null
            ))
        } catch (e: Exception) {
            emit(Resource.Error(
                message = "Terjadi kesalahan: ${e.localizedMessage}",
                data = null
            ))
        }
    }

    override fun getBookmarks(): Flow<List<Post>> {
        return bookmarkDao.getAllBookmarks().map { bookmarks ->
            bookmarks.map { it.toPost() }
        }
    }

    override fun isBookmarked(postId: Int): Flow<Boolean> {
        return bookmarkDao.isBookmarked(postId)
    }

    override suspend fun toggleBookmark(post: Post) {
        val isCurrentlyBookmarked = bookmarkDao.isBookmarkedSync(post.id)
        if (isCurrentlyBookmarked) {
            bookmarkDao.deleteBookmarkById(post.id)
        } else {
            bookmarkDao.insertBookmark(post.toBookmarkedPost())
        }
    }

    override suspend fun addBookmark(post: Post) {
        bookmarkDao.insertBookmark(post.toBookmarkedPost())
    }

    override suspend fun removeBookmark(postId: Int) {
        bookmarkDao.deleteBookmarkById(postId)
    }
}
