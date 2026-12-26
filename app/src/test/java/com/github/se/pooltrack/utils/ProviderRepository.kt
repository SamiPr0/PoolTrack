package com.github.se.pooltrack.utils

/**
 * The backing field of a repository provider's `repository`. It is a lateinit, so this is the only
 * way to read it before it is set, or to put the singleton back into its "never initialised" state.
 */
private fun Any.repositoryField() =
    javaClass.getDeclaredField("repository").apply { isAccessible = true }

/** The repository a provider holds, `null` if none was set. */
var Any.repositoryOrNull: Any?
  get() = repositoryField().get(this)
  set(value) = repositoryField().set(this, value)
