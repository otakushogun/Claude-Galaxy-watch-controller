package com.claude.galaxywatch.tile

import android.content.Context
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.ResourceBuilders.Resources
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.protolayout.material.ChipColors
import androidx.wear.protolayout.material.Colors
import androidx.wear.protolayout.material.CompactChip
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.PrimaryLayout
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders

// The Tile rendering pipeline is separate from Compose — it uses a protobuf LayoutElement
// tree built here. Pebble analogy: this is the watchface/widget layer with its own draw context.
object TileRenderer {

    private val PRIMARY_COLOR = 0xFF4FC3F7.toInt()
    private val SURFACE_COLOR = 0xFF1A1A1A.toInt()
    private val ON_PRIMARY = 0xFF000000.toInt()
    private val ON_SURFACE = 0xFFFFFFFF.toInt()

    private val tileColors = Colors(PRIMARY_COLOR, ON_PRIMARY, SURFACE_COLOR, ON_SURFACE)

    fun buildTile(
        request: RequestBuilders.TileRequest,
        taskTitle: String,
        deviceParameters: DeviceParameters,
        context: Context
    ): TileBuilders.Tile {
        val timeline = TimelineBuilders.Timeline.Builder()
            .addTimelineEntry(
                TimelineBuilders.TimelineEntry.Builder()
                    .setLayout(
                        androidx.wear.protolayout.LayoutElementBuilders.Layout.Builder()
                            .setRoot(buildRoot(taskTitle, deviceParameters, context))
                            .build()
                    )
                    .build()
            )
            .build()

        return TileBuilders.Tile.Builder()
            .setResourcesVersion("1")
            .setTileTimeline(timeline)
            .setFreshnessIntervalMillis(15 * 60 * 1000L)
            .build()
    }

    fun buildResources(request: RequestBuilders.ResourcesRequest): Resources =
        Resources.Builder().setVersion("1").build()

    private fun buildRoot(
        taskTitle: String,
        deviceParameters: DeviceParameters,
        context: Context
    ): LayoutElement {
        val launchAction = ActionBuilders.LaunchAction.Builder()
            .setAndroidActivity(
                ActionBuilders.AndroidActivity.Builder()
                    .setPackageName(context.packageName)
                    .setClassName("com.claude.galaxywatch.MainActivity")
                    .build()
            )
            .build()

        val clickable = androidx.wear.protolayout.ModifiersBuilders.Clickable.Builder()
            .setOnClick(launchAction)
            .setId("ask_claude")
            .build()

        val display = taskTitle.ifBlank { "No active task" }
            .let { if (it.length > 30) it.take(27) + "…" else it }

        return PrimaryLayout.Builder(deviceParameters)
            .setResponsiveContentInsetEnabled(true)
            .setPrimaryLabelTextContent(
                Text.Builder(context, "Cowork Task")
                    .setTypography(Typography.TYPOGRAPHY_CAPTION1)
                    .setColor(argb(PRIMARY_COLOR))
                    .build()
            )
            .setContent(
                Text.Builder(context, display)
                    .setTypography(Typography.TYPOGRAPHY_BODY1)
                    .setColor(argb(ON_SURFACE))
                    .setMaxLines(2)
                    .build()
            )
            .setPrimaryChipContent(
                CompactChip.Builder(context, "Ask Claude", clickable, deviceParameters)
                    .setChipColors(ChipColors.primaryChipColors(tileColors))
                    .build()
            )
            .build()
    }
}
