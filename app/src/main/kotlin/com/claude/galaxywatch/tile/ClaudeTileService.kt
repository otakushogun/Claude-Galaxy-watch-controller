package com.claude.galaxywatch.tile

import androidx.wear.protolayout.DeviceParametersBuilders
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import com.claude.galaxywatch.GalaxyWatchApp
import com.google.android.horologist.tiles.SuspendingTileService

// SuspendingTileService (Horologist) converts TileService's ListenableFuture API
// into coroutine suspend functions, keeping tile code in idiomatic Kotlin.
class ClaudeTileService : SuspendingTileService() {

    override suspend fun tileRequest(
        requestParams: RequestBuilders.TileRequest
    ): TileBuilders.Tile {
        val app = application as GalaxyWatchApp
        val activeTask = app.taskRepository.getActiveTask()

        val deviceParams = requestParams.deviceConfiguration
            ?: DeviceParametersBuilders.DeviceParameters.Builder()
                .setScreenWidthDp(192)
                .setScreenHeightDp(192)
                .setScreenShape(DeviceParametersBuilders.SCREEN_SHAPE_ROUND)
                .build()

        return TileRenderer.buildTile(
            request = requestParams,
            taskTitle = activeTask?.title ?: "",
            deviceParameters = deviceParams,
            context = this
        )
    }

    override suspend fun resourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest
    ): ResourceBuilders.Resources = TileRenderer.buildResources(requestParams)
}
