package com.github.se.pooltrack.utils

/**
 * Whether the tests run on a Windows host. Android's FileProvider only matches a file to its root
 * when the next path character is '/', so there it rejects every file; CI runs on Linux.
 */
fun isWindowsHost(): Boolean = System.getProperty("os.name").orEmpty().startsWith("Windows")
