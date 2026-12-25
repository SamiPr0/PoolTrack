package com.github.se.pooltrack.utils

import java.security.MessageDigest

/** The SHA-256 of [bytes] in lowercase hexadecimal, as a release asset states its digest. */
fun sha256Hex(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
