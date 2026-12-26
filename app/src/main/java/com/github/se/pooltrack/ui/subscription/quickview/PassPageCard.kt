package com.github.se.pooltrack.ui.subscription.quickview

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.subscription.passes.PassTransform
import com.github.se.pooltrack.ui.theme.PoolDimens

/** The radius of the loading card (`radius/20`). */
private val LoadingCardShape = RoundedCornerShape(20.dp)

/**
 * The card holding the page, which pinching zooms and dragging pans, or its loading state while
 * [pageBitmap] is null.
 */
@Composable
internal fun PassPageCard(
    pageBitmap: Bitmap?,
    transform: PassTransform,
    onViewportChanged: (Size) -> Unit,
    onGesture: (zoom: Float, fromCenter: Offset, pan: Offset, viewport: Size) -> Unit,
    modifier: Modifier = Modifier,
) {
  var viewport by remember { mutableStateOf(Size.Zero) }
  val loaded = pageBitmap != null
  // The pass page stays white with dark ink in both themes, so the code scans.
  val scheme = MaterialTheme.colorScheme
  Box(
      modifier =
          modifier
              .fillMaxWidth()
              .clip(if (loaded) MaterialTheme.shapes.extraLarge else LoadingCardShape)
              .background(if (loaded) Color.White else scheme.surfaceContainer)
              .then(
                  if (loaded) Modifier
                  else
                      Modifier.border(
                          PoolDimens.BorderHairline,
                          scheme.outlineVariant,
                          LoadingCardShape,
                      )
              )
              .clipToBounds()
              .onSizeChanged {
                viewport = Size(it.width.toFloat(), it.height.toFloat())
                onViewportChanged(viewport)
              }
              .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                  val center = Offset(size.width / 2f, size.height / 2f)
                  onGesture(zoom, centroid - center, pan, viewport)
                }
              },
      contentAlignment = Alignment.Center,
  ) {
    if (pageBitmap == null) {
      CircularProgressIndicator(
          modifier =
              Modifier.size(PoolDimens.IconButton)
                  .testTag(SubscriptionQuickViewScreenTestTags.LOADING_INDICATOR),
      )
    } else {
      Image(
          bitmap = pageBitmap.asImageBitmap(),
          contentDescription = "Subscription pass - pinch to zoom in on its QR code",
          contentScale = ContentScale.Fit,
          modifier =
              Modifier.fillMaxSize()
                  .graphicsLayer(
                      scaleX = transform.scale,
                      scaleY = transform.scale,
                      translationX = transform.offset.x,
                      translationY = transform.offset.y,
                  )
                  .testTag(SubscriptionQuickViewScreenTestTags.PDF_IMAGE),
      )
    }
  }
}
