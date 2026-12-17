package com.github.se.pooltrack.ui.history.list

import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.ui.graphics.vector.ImageVector

/** Material's `arrow_downward`; material-icons-extended isn't a dependency. */
internal val ArrowDownwardIcon: ImageVector by lazy {
  materialIcon(name = "ArrowDownward") {
    materialPath {
      moveTo(20f, 12f)
      lineToRelative(-1.41f, -1.41f)
      lineTo(13f, 16.17f)
      verticalLineTo(4f)
      horizontalLineToRelative(-2f)
      verticalLineToRelative(12.17f)
      lineToRelative(-5.58f, -5.59f)
      lineTo(4f, 12f)
      lineToRelative(8f, 8f)
      lineToRelative(8f, -8f)
      close()
    }
  }
}

/** Material's `calendar_today`; material-icons-extended isn't a dependency. */
internal val CalendarTodayIcon: ImageVector by lazy {
  materialIcon(name = "CalendarToday") {
    materialPath {
      moveTo(20f, 3f)
      horizontalLineToRelative(-1f)
      verticalLineTo(1f)
      horizontalLineToRelative(-2f)
      verticalLineToRelative(2f)
      horizontalLineTo(7f)
      verticalLineTo(1f)
      horizontalLineTo(5f)
      verticalLineToRelative(2f)
      horizontalLineTo(4f)
      curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
      verticalLineToRelative(16f)
      curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
      horizontalLineToRelative(16f)
      curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
      verticalLineTo(5f)
      curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
      close()
      moveTo(20f, 21f)
      horizontalLineTo(4f)
      verticalLineTo(8f)
      horizontalLineToRelative(16f)
      verticalLineToRelative(13f)
      close()
    }
  }
}
