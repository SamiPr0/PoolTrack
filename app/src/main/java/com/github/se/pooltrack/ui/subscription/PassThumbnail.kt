package com.github.se.pooltrack.ui.subscription

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.poolColors

/**
 * The `Pass thumbnail` of the v2 Figma file: the first page of the pass at [uri] (a PDF page or an
 * image), rendered off the main thread, at [width] by [height]. Blank until it is rendered, and for
 * a [uri] that is blank, e.g. a pass restored on a new device that has no file yet.
 */
@Composable
fun PassThumbnail(
    uri: String,
    modifier: Modifier = Modifier,
    width: Dp = 48.dp,
    height: Dp = 64.dp,
) {
  val shape = MaterialTheme.shapes.small
  Box(
      modifier =
          modifier
              .size(width = width, height = height)
              .clip(shape)
              .background(MaterialTheme.poolColors.qrPaper)
              .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape)
              .testTag(SubscriptionScreenTestTags.THUMBNAIL),
  ) {
    if (uri.isNotBlank()) {
      val bitmap by rememberPassFirstPage(uri)
      bitmap?.let {
        Image(
            bitmap = it.asImageBitmap(),
            contentDescription = "Pass preview",
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(width = width, height = height),
        )
      }
    }
  }
}
