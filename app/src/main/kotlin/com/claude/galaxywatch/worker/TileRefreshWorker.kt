package com.claude.galaxywatch.worker

import android.content.Context
import androidx.wear.tiles.TileService
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.claude.galaxywatch.tile.ClaudeTileService

// Pebble analogy: background worker running in low-power context to update the widget layer.
// Calls TileService.getUpdater() to signal the OS to re-fetch the tile.
class TileRefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            TileService.getUpdater(applicationContext)
                .requestUpdate(ClaudeTileService::class.java)
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
