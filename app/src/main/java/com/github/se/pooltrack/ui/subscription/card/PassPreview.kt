package com.github.se.pooltrack.ui.subscription.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.poolColors

/** The `Pass preview` of the v2 Figma file is 328 by 437.33 dp: a portrait page, 3 to 4. */
private const val PREVIEW_ASPECT_RATIO = 328f / 437.333f

/**
 * The `Pass preview` of the v2 Figma file: the first page of the pass at [uri] on white paper, as
 * wide as its container, in a bordered card. Blank until it is rendered.
 */
@Composable
fun PassPreview(uri: String, modifier: Modifier = Modifier) {
  val shape = MaterialTheme.shapes.large
  Box(
      modifier =
          modifier
              .fillMaxWidth()
              .aspectRatio(PREVIEW_ASPECT_RATIO)
              .clip(shape)
              .background(MaterialTheme.poolColors.qrPaper)
              .border(
                  BorderStroke(PoolDimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                  shape,
              )
              .testTag(SubscriptionScreenTestTags.PREVIEW),
      contentAlignment = Alignment.Center,
  ) {
    val bitmap by rememberPassFirstPage(uri)
    bitmap?.let {
      Image(
          bitmap = it.asImageBitmap(),
          contentDescription = "Pass file",
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize(),
      )
    }
  }
}
