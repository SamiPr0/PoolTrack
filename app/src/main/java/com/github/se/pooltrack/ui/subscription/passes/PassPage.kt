package com.github.se.pooltrack.ui.subscription.passes

import com.github.se.pooltrack.model.subscription.Subscription

/** The page of the Passes tab that is open on top of the list, if any. */
internal sealed interface PassPage {
  /** The detail of the pass with this id. */
  data class Detail(val id: String) : PassPage

  /** The form to edit the pass with this id. */
  data class Edit(val id: String) : PassPage

  /** The form to add the picked file as a pass. */
  data class Add(val uri: String) : PassPage
}

/** [page], unless its pass no longer exists (it was deleted): then the list shows. */
internal fun openPassPage(page: PassPage?, subscriptions: List<Subscription>): PassPage? {
  fun exists(id: String) = subscriptions.any { it.id == id }
  return page?.takeIf {
    when (it) {
      is PassPage.Detail -> exists(it.id)
      is PassPage.Edit -> exists(it.id)
      is PassPage.Add -> true
    }
  }
}

/** Where Back goes from [page]: an edit returns to its pass, the rest to the list (`null`). */
internal fun pageBehind(page: PassPage): PassPage? =
    if (page is PassPage.Edit) PassPage.Detail(page.id) else null
