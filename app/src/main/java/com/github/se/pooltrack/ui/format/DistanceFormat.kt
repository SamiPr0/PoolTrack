package com.github.se.pooltrack.ui.format

import com.github.se.pooltrack.model.swim.METERS_PER_KM
import java.util.Locale

// Every screen writes distances through these, so they read the same everywhere.

/** "7.4": [km] with one decimal. */
fun formatKm(km: Double, locale: Locale = Locale.getDefault()): String =
    String.format(locale, "%.1f", km)

/** "1.25": [meters] in km with two decimals. */
fun formatSwimKm(meters: Int, locale: Locale = Locale.getDefault()): String =
    String.format(locale, "%.2f", meters / METERS_PER_KM)

/** "850 m" under a kilometre, otherwise kilometres with one decimal ("4.2 km"). */
fun formatTotalDistance(meters: Int, locale: Locale = Locale.getDefault()): String =
    if (meters < METERS_PER_KM) "$meters m" else "${formatKm(meters / METERS_PER_KM, locale)} km"

/** A swim's distance as the History row shows it: kilometres with two decimals ("1.25 km"). */
fun formatEntryDistance(meters: Int, locale: Locale = Locale.getDefault()): String =
    "${formatSwimKm(meters, locale)} km"
