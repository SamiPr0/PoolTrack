package com.github.se.pooltrack.ui.icons

import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.ImageVector

// The glyphs that the core Material icon set lacks; material-icons-extended isn't a dependency.

private const val GIFT =
    "M20 6h-2.18c.11 -.31 .18 -.65 .18 -1c0 -1.66 -1.34 -3 -3 -3c-1.05 0 -1.96 .54 -2.5 1.35" +
        "l-.5 .67l-.5 -.68C10.96 2.54 10.05 2 9 2C7.34 2 6 3.34 6 5c0 .35 .07 .69 .18 1L4 6" +
        "c-1.11 0 -1.99 .89 -1.99 2L2 19c0 1.11 .89 2 2 2h16c1.11 0 2 -.89 2 -2L22 8" +
        "c0 -1.11 -.89 -2 -2 -2z" +
        "M15 4c.55 0 1 .45 1 1s-.45 1 -1 1s-1 -.45 -1 -1s.45 -1 1 -1z" +
        "M9 4c.55 0 1 .45 1 1s-.45 1 -1 1s-1 -.45 -1 -1s.45 -1 1 -1z" +
        "M20 19L4 19v-2h16v2z" +
        "M20 14L4 14v-5h5.08L7 11.83L8.62 13L11 9.76l1 -1.36l1 1.36L15.38 13L17 11.83L14.92 9" +
        "L20 9v5z"

private const val ERROR =
    "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10s10 -4.48 10 -10S17.52 2 12 2z" +
        "M13 17h-2v-2h2v2z M13 13h-2V7h2v6z"

/** Three finder squares (outer ring, then inner dot) and the data blocks. */
private const val QR_CODE =
    "M3 3h6v6h-6z M5 5v2h2v-2z M15 3h6v6h-6z M17 5v2h2v-2z M3 15h6v6h-6z M5 17v2h2v-2z" +
        "M13 13h3v3h-3z M18 13h3v3h-3z M13 18h3v3h-3z M18 18h3v3h-3z"

/** A sheet of paper with a folded corner. */
private const val DOCUMENT =
    "M6 2L14 2L20 8L20 20Q20 22 18 22L6 22Q4 22 4 20L4 4Q4 2 6 2z" + "M8 13h8v2h-8z M8 17h8v2h-8z"

private const val ARROW_DOWNWARD =
    "M20 12l-1.41 -1.41L13 16.17V4h-2v12.17l-5.58 -5.59L4 12l8 8l8 -8z"

private const val CALENDAR_TODAY =
    "M20 3h-1V1h-2v2H7V1H5v2H4c-1.1 0 -2 .9 -2 2v16c0 1.1 .9 2 2 2h16c1.1 0 2 -.9 2 -2V5" +
        "c0 -1.1 -.9 -2 -2 -2z M20 21H4V8h16v13z"

/** An update is a gift. */
internal val GiftIcon: ImageVector by lazy { pathIcon("Gift", GIFT) }

/** A filled circle with an exclamation mark; the core icon set only has the warning triangle. */
internal val ErrorIcon: ImageVector by lazy { pathIcon("Error", ERROR) }

internal val QrCodeIcon: ImageVector by lazy {
  pathIcon("QrCode", QR_CODE, fillType = PathFillType.EvenOdd)
}

internal val DocumentIcon: ImageVector by lazy {
  pathIcon("Document", DOCUMENT, fillType = PathFillType.EvenOdd)
}

internal val ArrowDownwardIcon: ImageVector by lazy { pathIcon("ArrowDownward", ARROW_DOWNWARD) }

internal val CalendarTodayIcon: ImageVector by lazy { pathIcon("CalendarToday", CALENDAR_TODAY) }
