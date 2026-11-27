package org.alyamani.almahdi.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.alyamani.almahdi.data.PageCache
import org.alyamani.almahdi.data.db.AppDatabase
import org.alyamani.almahdi.data.db.BookmarkDao
import org.alyamani.almahdi.data.db.CachedPageDao
import org.alyamani.almahdi.data.db.ReadingDao
import org.alyamani.almahdi.data.db.RoomPageCache
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DbModule {

    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "almahdi.db").build()

    @Provides
    fun cachedPageDao(db: AppDatabase): CachedPageDao = db.cachedPages()

    @Provides
    fun bookmarkDao(db: AppDatabase): BookmarkDao = db.bookmarks()

    @Provides
    fun readingDao(db: AppDatabase): ReadingDao = db.reading()

    @Provides
    @Singleton
    fun pageCache(cache: RoomPageCache): PageCache = cache
}
