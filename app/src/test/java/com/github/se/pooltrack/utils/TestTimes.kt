package com.github.se.pooltrack.utils

/**
 * A fixed past instant (2023-11-14) for test timestamps: documents older than the year 2000 or in
 * the future are rejected as invalid, so tiny literals like `1_000L` are not valid ones.
 */
const val T0 = 1_700_000_000_000L
