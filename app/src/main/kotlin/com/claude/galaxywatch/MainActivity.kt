package com.claude.galaxywatch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.claude.galaxywatch.navigation.WatchNavGraph
import com.claude.galaxywatch.ui.theme.WatchTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WatchTheme {
                WatchNavGraph()
            }
        }
    }
}
