package com.muffledcry.guitartrainer.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Lightweight custom vector icons replacing material-icons-extended (~10 MB APK reduction). */
object GuitarIcons {

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply(block).build()
    }

    private fun ImageVector.Builder.fillPath(pathData: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) {
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.NonZero,
            pathBuilder = pathData,
        )
    }

    val Explore: ImageVector by lazy {
        icon("Explore") {
            fillPath {
                moveTo(7f, 18f); horizontalLineTo(9f); verticalLineTo(6f); horizontalLineTo(7f); close()
                moveTo(11f, 22f); horizontalLineTo(13f); verticalLineTo(2f); horizontalLineTo(11f); close()
                moveTo(3f, 14f); horizontalLineTo(5f); verticalLineTo(10f); horizontalLineTo(3f); close()
                moveTo(15f, 18f); horizontalLineTo(17f); verticalLineTo(6f); horizontalLineTo(15f); close()
                moveTo(19f, 14f); horizontalLineTo(21f); verticalLineTo(10f); horizontalLineTo(19f); close()
            }
        }
    }

    val Chords: ImageVector by lazy {
        icon("Chords") {
            fillPath {
                moveTo(12f, 3f); verticalLineTo(13.55f)
                curveTo(11.41f, 13.21f, 10.73f, 13f, 10f, 13f)
                curveTo(7.79f, 13f, 6f, 14.79f, 6f, 17f)
                reflectiveCurveTo(7.79f, 21f, 10f, 21f)
                reflectiveCurveTo(14f, 19.21f, 14f, 17f)
                verticalLineTo(7f); horizontalLineTo(18f); verticalLineTo(3f); horizontalLineTo(12f); close()
            }
        }
    }

    val Lessons: ImageVector by lazy {
        icon("Lessons") {
            fillPath {
                moveTo(5f, 13.18f); verticalLineTo(17.18f); lineTo(12f, 21f); lineTo(19f, 17.18f); verticalLineTo(13.18f)
                lineTo(12f, 17f); close()
                moveTo(12f, 3f); lineTo(1f, 9f); lineTo(12f, 15f); lineTo(21f, 10.09f); verticalLineTo(17f)
                horizontalLineTo(23f); verticalLineTo(9f); close()
            }
        }
    }

    val SheetMusic: ImageVector by lazy {
        icon("SheetMusic") {
            fillPath {
                moveTo(14f, 2f); horizontalLineTo(6f); curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f); verticalLineTo(20f)
                curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f); horizontalLineTo(18f); curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
                verticalLineTo(8f); close()
                moveTo(13f, 9f); verticalLineTo(3.5f); lineTo(18.5f, 9f); close()
                moveTo(7f, 13f); horizontalLineTo(17f); verticalLineTo(14.5f); horizontalLineTo(7f); close()
                moveTo(7f, 16f); horizontalLineTo(17f); verticalLineTo(17.5f); horizontalLineTo(7f); close()
                moveTo(7f, 19f); horizontalLineTo(13f); verticalLineTo(20.5f); horizontalLineTo(7f); close()
            }
        }
    }

    val EarDrill: ImageVector by lazy {
        icon("EarDrill") {
            fillPath {
                moveTo(12f, 3f); curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f); verticalLineTo(19f)
                curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f); horizontalLineTo(9f); verticalLineTo(13f); horizontalLineTo(5f)
                verticalLineTo(12f); curveTo(5f, 8.13f, 8.13f, 5f, 12f, 5f); reflectiveCurveTo(19f, 8.13f, 19f, 12f)
                verticalLineTo(13f); horizontalLineTo(15f); verticalLineTo(21f); horizontalLineTo(19f)
                curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f); verticalLineTo(12f)
                curveTo(21f, 7.03f, 16.97f, 3f, 12f, 3f); close()
            }
        }
    }

    val Tuner: ImageVector by lazy {
        icon("Tuner") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round) {
                moveTo(3f, 17f); curveTo(3f, 5f, 21f, 5f, 21f, 17f)
                moveTo(6f, 12f); lineTo(8f, 13.5f)
                moveTo(12f, 8.5f); lineTo(12f, 11f)
                moveTo(18f, 12f); lineTo(16f, 13.5f)
                moveTo(12f, 17f); lineTo(16f, 10f)
            }
            fillPath { moveTo(10.5f, 17f); lineTo(12f, 15.5f); lineTo(13.5f, 17f); lineTo(12f, 18.5f); close() }
        }
    }

    val Shuffle: ImageVector by lazy {
        icon("Shuffle") {
            fillPath {
                moveTo(10.59f, 9.17f); lineTo(5.41f, 4f); lineTo(4f, 5.41f); lineTo(9.17f, 10.58f); close()
                moveTo(14.5f, 4f); lineTo(16.54f, 6.04f); lineTo(4f, 18.59f); lineTo(5.41f, 20f)
                lineTo(17.96f, 7.46f); lineTo(20f, 9.5f); verticalLineTo(4f); close()
                moveTo(14.83f, 13.41f); lineTo(13.42f, 14.82f); lineTo(16.55f, 17.95f); lineTo(14.5f, 20f)
                horizontalLineTo(20f); verticalLineTo(14.5f); lineTo(17.96f, 16.54f); close()
            }
        }
    }

    val VolumeOn: ImageVector by lazy {
        icon("VolumeOn") {
            fillPath {
                moveTo(3f, 9f); verticalLineTo(15f); horizontalLineTo(7f); lineTo(12f, 20f); verticalLineTo(4f)
                lineTo(7f, 9f); close()
                moveTo(16.5f, 12f); curveTo(16.5f, 10.23f, 15.48f, 8.71f, 14f, 7.97f); verticalLineTo(16.02f)
                curveTo(15.48f, 15.29f, 16.5f, 13.77f, 16.5f, 12f); close()
                moveTo(14f, 3.23f); verticalLineTo(5.29f); curveTo(16.89f, 6.15f, 19f, 8.83f, 19f, 12f)
                reflectiveCurveTo(16.89f, 17.85f, 14f, 18.71f); verticalLineTo(20.77f)
                curveTo(18.01f, 19.86f, 21f, 16.28f, 21f, 12f); reflectiveCurveTo(18.01f, 4.14f, 14f, 3.23f); close()
            }
        }
    }

    val VolumeOff: ImageVector by lazy {
        icon("VolumeOff") {
            fillPath {
                moveTo(16.5f, 12f); curveTo(16.5f, 10.23f, 15.48f, 8.71f, 14f, 7.97f); verticalLineTo(10.18f)
                lineTo(16.45f, 12.63f); curveTo(16.48f, 12.43f, 16.5f, 12.22f, 16.5f, 12f); close()
                moveTo(4.27f, 3f); lineTo(3f, 4.27f); lineTo(7.73f, 9f); horizontalLineTo(3f); verticalLineTo(15f)
                horizontalLineTo(7f); lineTo(12f, 20f); verticalLineTo(13.27f); lineTo(16.25f, 17.52f)
                curveTo(15.58f, 18.04f, 14.83f, 18.45f, 14f, 18.7f); verticalLineTo(20.76f)
                curveTo(15.38f, 20.45f, 16.63f, 19.81f, 17.69f, 18.95f); lineTo(19.73f, 21f); lineTo(21f, 19.73f)
                lineTo(12f, 10.73f); close()
                moveTo(12f, 4f); lineTo(9.91f, 6.09f); lineTo(12f, 8.18f); close()
            }
        }
    }

    val Print: ImageVector by lazy {
        icon("Print") {
            fillPath {
                moveTo(19f, 8f); horizontalLineTo(5f); curveTo(3.34f, 8f, 2f, 9.34f, 2f, 11f); verticalLineTo(17f)
                horizontalLineTo(6f); verticalLineTo(21f); horizontalLineTo(18f); verticalLineTo(17f); horizontalLineTo(22f)
                verticalLineTo(11f); curveTo(22f, 9.34f, 20.66f, 8f, 19f, 8f); close()
                moveTo(16f, 19f); horizontalLineTo(8f); verticalLineTo(14f); horizontalLineTo(16f); close()
                moveTo(18f, 3f); horizontalLineTo(6f); verticalLineTo(7f); horizontalLineTo(18f); close()
            }
        }
    }

    val Keyboard: ImageVector by lazy {
        icon("Keyboard") {
            fillPath {
                moveTo(20f, 5f); horizontalLineTo(4f); curveTo(2.9f, 5f, 2f, 5.9f, 2f, 7f); verticalLineTo(17f)
                curveTo(2f, 18.1f, 2.9f, 19f, 4f, 19f); horizontalLineTo(20f); curveTo(21.1f, 19f, 22f, 18.1f, 22f, 17f)
                verticalLineTo(7f); curveTo(22f, 5.9f, 21.1f, 5f, 20f, 5f); close()
                moveTo(11f, 8f); horizontalLineTo(13f); verticalLineTo(10f); horizontalLineTo(11f); close()
                moveTo(11f, 11f); horizontalLineTo(13f); verticalLineTo(13f); horizontalLineTo(11f); close()
                moveTo(8f, 8f); horizontalLineTo(10f); verticalLineTo(10f); horizontalLineTo(8f); close()
                moveTo(8f, 11f); horizontalLineTo(10f); verticalLineTo(13f); horizontalLineTo(8f); close()
                moveTo(5f, 11f); horizontalLineTo(7f); verticalLineTo(13f); horizontalLineTo(5f); close()
                moveTo(5f, 8f); horizontalLineTo(7f); verticalLineTo(10f); horizontalLineTo(5f); close()
                moveTo(16f, 17f); horizontalLineTo(8f); verticalLineTo(15f); horizontalLineTo(16f); close()
                moveTo(16f, 13f); horizontalLineTo(14f); verticalLineTo(11f); horizontalLineTo(16f); close()
                moveTo(16f, 10f); horizontalLineTo(14f); verticalLineTo(8f); horizontalLineTo(16f); close()
                moveTo(19f, 13f); horizontalLineTo(17f); verticalLineTo(11f); horizontalLineTo(19f); close()
                moveTo(19f, 10f); horizontalLineTo(17f); verticalLineTo(8f); horizontalLineTo(19f); close()
            }
        }
    }

    val OpenWindow: ImageVector by lazy {
        icon("OpenWindow") {
            fillPath {
                moveTo(19f, 19f); horizontalLineTo(5f); verticalLineTo(5f); horizontalLineTo(12f); verticalLineTo(3f)
                horizontalLineTo(5f); curveTo(3.89f, 3f, 3f, 3.9f, 3f, 5f); verticalLineTo(19f)
                curveTo(3f, 20.1f, 3.89f, 21f, 5f, 21f); horizontalLineTo(19f); curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f)
                verticalLineTo(12f); horizontalLineTo(19f); close()
                moveTo(14f, 3f); verticalLineTo(5f); horizontalLineTo(17.59f); lineTo(7.76f, 14.83f)
                lineTo(9.17f, 16.24f); lineTo(19f, 6.41f); verticalLineTo(10f); horizontalLineTo(21f); verticalLineTo(3f); close()
            }
        }
    }

    val Export: ImageVector by lazy {
        icon("Export") {
            fillPath {
                moveTo(19f, 12f); verticalLineTo(19f); horizontalLineTo(5f); verticalLineTo(12f); horizontalLineTo(3f)
                verticalLineTo(19f); curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f); horizontalLineTo(19f)
                curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f); verticalLineTo(12f); close()
                moveTo(13f, 12.67f); lineTo(15.59f, 10.09f); lineTo(17f, 11.5f); lineTo(12f, 16.5f)
                lineTo(7f, 11.5f); lineTo(8.41f, 10.09f); lineTo(11f, 12.67f); verticalLineTo(3f); horizontalLineTo(13f); close()
            }
        }
    }

    val Import: ImageVector by lazy {
        icon("Import") {
            fillPath {
                moveTo(9f, 16f); horizontalLineTo(15f); verticalLineTo(10f); horizontalLineTo(19f); lineTo(12f, 3f)
                lineTo(5f, 10f); horizontalLineTo(9f); close()
                moveTo(5f, 18f); horizontalLineTo(19f); verticalLineTo(20f); horizontalLineTo(5f); close()
            }
        }
    }

    val LockOpen: ImageVector by lazy {
        icon("LockOpen") {
            fillPath {
                moveTo(12f, 17f); curveTo(13.1f, 17f, 14f, 16.1f, 14f, 15f); reflectiveCurveTo(13.1f, 13f, 12f, 13f)
                reflectiveCurveTo(10f, 13.9f, 10f, 15f); reflectiveCurveTo(10.9f, 17f, 12f, 17f); close()
                moveTo(18f, 8f); horizontalLineTo(17f); verticalLineTo(6f); curveTo(17f, 3.24f, 14.76f, 1f, 12f, 1f)
                curveTo(9.72f, 1f, 7.8f, 2.53f, 7.2f, 4.62f); lineTo(9.13f, 5.18f)
                curveTo(9.5f, 3.92f, 10.65f, 3f, 12f, 3f); curveTo(13.66f, 3f, 15f, 4.34f, 15f, 6f)
                verticalLineTo(8f); horizontalLineTo(6f); curveTo(4.9f, 8f, 4f, 8.9f, 4f, 10f); verticalLineTo(20f)
                curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f); horizontalLineTo(18f); curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
                verticalLineTo(10f); curveTo(20f, 8.9f, 19.1f, 8f, 18f, 8f); close()
                moveTo(18f, 20f); horizontalLineTo(6f); verticalLineTo(10f); horizontalLineTo(18f); close()
            }
        }
    }

    val Play: ImageVector by lazy {
        icon("Play") {
            fillPath {
                moveTo(8f, 5f); lineTo(19f, 12f); lineTo(8f, 19f); close()
            }
        }
    }

    val Stop: ImageVector by lazy {
        icon("Stop") {
            fillPath {
                moveTo(6f, 6f); horizontalLineTo(18f); verticalLineTo(18f); horizontalLineTo(6f); close()
            }
        }
    }

    val Repeat: ImageVector by lazy {
        icon("Repeat") {
            fillPath {
                moveTo(7f, 7f); horizontalLineTo(17f); verticalLineTo(10f); lineTo(21f, 6f); lineTo(17f, 2f)
                verticalLineTo(5f); horizontalLineTo(5f); verticalLineTo(11f); horizontalLineTo(7f); close()
                moveTo(17f, 17f); horizontalLineTo(7f); verticalLineTo(14f); lineTo(3f, 18f); lineTo(7f, 22f)
                verticalLineTo(19f); horizontalLineTo(19f); verticalLineTo(13f); horizontalLineTo(17f); close()
            }
        }
    }
}
