package com.monuk7735.nope.remote.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** The usual symbol for a key that both plays and pauses. The Material set has none. */
val PlayPauseIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "PlayPause",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(2f, 5f)
            lineTo(12f, 12f)
            lineTo(2f, 19f)
            close()
            moveTo(14f, 5f)
            horizontalLineTo(16.6f)
            verticalLineTo(19f)
            horizontalLineTo(14f)
            close()
            moveTo(19.4f, 5f)
            horizontalLineTo(22f)
            verticalLineTo(19f)
            horizontalLineTo(19.4f)
            close()
        }
    }.build()
}
