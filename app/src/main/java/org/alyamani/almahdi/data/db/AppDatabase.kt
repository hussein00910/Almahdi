package org.alyamani.almahdi.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [CachedPageEntity::class, BookmarkEntity::class, ReadingEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cachedPages(): CachedPageDao
    abstract fun bookmarks(): BookmarkDao
    abstract fun reading(): ReadingDao
}
