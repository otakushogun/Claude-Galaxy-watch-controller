package com.claude.galaxywatch

import android.app.Application
import androidx.room.Room
import androidx.work.*
import com.claude.galaxywatch.data.datastore.SettingsDataStore
import com.claude.galaxywatch.data.db.AppDatabase
import com.claude.galaxywatch.data.network.ClaudeApiClient
import com.claude.galaxywatch.data.repository.ConversationRepository
import com.claude.galaxywatch.data.repository.TaskRepository
import com.claude.galaxywatch.worker.TileRefreshWorker
import java.util.concurrent.TimeUnit

class GalaxyWatchApp : Application() {

    val database by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, "claude_watch_db")
            .fallbackToDestructiveMigration()
            .build()
    }

    val settingsDataStore by lazy { SettingsDataStore(this) }

    val claudeApiClient by lazy { ClaudeApiClient(settingsDataStore) }

    val taskRepository by lazy { TaskRepository(database.taskDao()) }

    val conversationRepository by lazy {
        ConversationRepository(database.messageDao(), claudeApiClient)
    }

    override fun onCreate() {
        super.onCreate()
        scheduleTileRefresh()
    }

    private fun scheduleTileRefresh() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<TileRefreshWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "tile_refresh",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
