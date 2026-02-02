package com.klikbanggai.news.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.klikbanggai.news.data.local.entity.BookmarkedPost
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {

    @Query("SELECT * FROM bookmarked_posts ORDER BY bookmarkedAt DESC")
    fun getAllBookmarks(): Flow<List<BookmarkedPost>>

    @Query("SELECT * FROM bookmarked_posts WHERE id = :postId")
    suspend fun getBookmarkById(postId: Int): BookmarkedPost?

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarked_posts WHERE id = :postId)")
    fun isBookmarked(postId: Int): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarked_posts WHERE id = :postId)")
    suspend fun isBookmarkedSync(postId: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkedPost)

    @Delete
    suspend fun deleteBookmark(bookmark: BookmarkedPost)

    @Query("DELETE FROM bookmarked_posts WHERE id = :postId")
    suspend fun deleteBookmarkById(postId: Int)

    @Query("SELECT COUNT(*) FROM bookmarked_posts")
    fun getBookmarkCount(): Flow<Int>
}
