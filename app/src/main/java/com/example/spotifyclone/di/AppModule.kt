package com.example.spotifyclone.di

import android.content.Context
import androidx.room.Room
import com.example.spotifyclone.data.local.FollowedArtistDao
import com.example.spotifyclone.data.local.LikedSongDao
import com.example.spotifyclone.data.local.PinnedDao
import com.example.spotifyclone.data.local.RecentPlayDao
import com.example.spotifyclone.data.local.SavedAlbumDao
import com.example.spotifyclone.data.local.SpotifyDatabase
import com.example.spotifyclone.data.local.UserPlaylistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SpotifyDatabase =
        Room.databaseBuilder(context, SpotifyDatabase::class.java, "spotify_clone.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideLikedSongDao(db: SpotifyDatabase): LikedSongDao = db.likedSongDao()
    @Provides fun providePinnedDao(db: SpotifyDatabase): PinnedDao = db.pinnedDao()
    @Provides fun provideFollowedArtistDao(db: SpotifyDatabase): FollowedArtistDao = db.followedArtistDao()
    @Provides fun provideSavedAlbumDao(db: SpotifyDatabase): SavedAlbumDao = db.savedAlbumDao()
    @Provides fun provideUserPlaylistDao(db: SpotifyDatabase): UserPlaylistDao = db.userPlaylistDao()
    @Provides fun provideRecentPlayDao(db: SpotifyDatabase): RecentPlayDao = db.recentPlayDao()
}
