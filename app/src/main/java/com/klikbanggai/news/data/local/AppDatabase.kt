package com.klikbanggai.news.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.klikbanggai.news.data.local.entity.BookmarkedPost

@Database(
    entities = [BookmarkedPost::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        const val DATABASE_NAME = "klikbanggai_db"
    }
}
