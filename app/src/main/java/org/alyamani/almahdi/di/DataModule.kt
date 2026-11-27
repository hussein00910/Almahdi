package org.alyamani.almahdi.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.alyamani.almahdi.data.BookmarkStore
import org.alyamani.almahdi.data.LanguageSettings
import org.alyamani.almahdi.data.LibraryRepository
import org.alyamani.almahdi.data.PageSource
import org.alyamani.almahdi.data.SettingsStore
import org.alyamani.almahdi.data.SiteClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun pageSource(client: SiteClient): PageSource

    @Binds
    @Singleton
    abstract fun languageSettings(store: SettingsStore): LanguageSettings

    @Binds
    @Singleton
    abstract fun bookmarkStore(library: LibraryRepository): BookmarkStore
}
