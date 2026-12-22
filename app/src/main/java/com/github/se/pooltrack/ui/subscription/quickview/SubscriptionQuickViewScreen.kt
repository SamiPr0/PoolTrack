package com.github.se.pooltrack.ui.subscription.quickview

import android.graphics.Bitmap
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.se.pooltrack.R
import com.github.se.pooltrack.SecureWindow
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolTopBar
import com.github.se.pooltrack.ui.components.poolGlows
import com.github.se.pooltrack.ui.navigation.NavigationActions
import com.github.se.pooltrack.ui.navigation.NavigationTestTags
import com.github.se.pooltrack.ui.subscription.SubscriptionScreen
import com.github.se.pooltrack.ui.subscription.SubscriptionViewModel
import com.github.se.pooltrack.ui.subscription.card.rememberPassFirstPage
import com.github.se.pooltrack.ui.subscription.formatCooldown
import com.github.se.pooltrack.ui.subscription.passes.PassTransform
import com.github.se.pooltrack.ui.subscription.passes.PassZoomViewModel
import com.github.se.pooltrack.ui.subscription.rememberRemainingCooldown
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing
import java.time.Duration

object SubscriptionQuickViewScreenTestTags {
  const val LOADING_INDICATOR = "SubscriptionQuickViewScreenLoadingIndicator"
  const val PDF_IMAGE = "SubscriptionQuickViewScreenPdfImage"
  const val ACCEPT_BUTTON = "SubscriptionQuickViewScreenAcceptButton"
  const val COOLDOWN_MESSAGE = "SubscriptionQuickViewScreenCooldownMessage"
}

/**
 * The focused flow opened from Home's FAB: shows the active pass, an Accept button, and a way
 * back - nothing else. Managing subscriptions (adding, switching, deleting) is reserved for the
 * [SubscriptionScreen] tab, reached from the bottom bar.
 */
@Composable
fun SubscriptionQuickViewScreen(
    viewModel: SubscriptionViewModel = viewModel(),
    navigationActions: NavigationActions? = null,
) {
  val activeSubscription by viewModel.activeSubscription.collectAsState()
  val lastEntryTimestamp by viewModel.lastEntryTimestamp.collectAsState()
  val remainingCooldown = rememberRemainingCooldown(lastEntryTimestamp)

  SecureWindow()
  if (remainingCooldown == null && activeSubscription != null) {
    MaxBrightness()
  }

  ShowPassPage(onBack = { navigationActions?.goBack() }) {
    val cooldown = remainingCooldown
    val currentUri = activeSubscription?.uri
    when {
      cooldown != null -> CooldownLockedMessage(cooldown = cooldown)
      currentUri == null -> NoActiveSubscriptionMessage()
      else ->
          PassDisplayAndAccept(
              uri = currentUri,
              onAccepted = {
                viewModel.onScannerAccepted()
                navigationActions?.goBack()
              },
          )
    }
  }
}

/** The page frame: background glows, the centred "Your pass" top bar and the [content] below. */
@Composable
internal fun ShowPassPage(onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
  Box(
      modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).poolGlows()
  ) {
    Scaffold(containerColor = Color.Transparent) { paddingValues ->
      Column(
          modifier =
              Modifier.fillMaxSize()
                  .padding(paddingValues)
                  .padding(horizontal = MaterialTheme.spacing.lg)
                  .padding(top = MaterialTheme.spacing.xl, bottom = MaterialTheme.spacing.s20),
          verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
      ) {
        PoolTopBar(
            title = "Your pass",
            onLeadingClick = onBack,
            leadingModifier = Modifier.testTag(NavigationTestTags.GO_BACK_BUTTON),
            centered = true,
        )
        content()
      }
    }
  }
}

/** The radius of the loading card (`radius/20`). */
private val LoadingCardShape = RoundedCornerShape(20.dp)

/** The size of the icon above the cooldown and no-subscription messages. */
private val MessageIconSize = 64.dp

/** How much the Accepted button is dimmed while the pass is still loading. */
private const val ACCEPT_LOADING_ALPHA = 0.4f

/** Shown instead of the pass when no subscription is active. */
@Composable
private fun NoActiveSubscriptionMessage(modifier: Modifier = Modifier) {
  Column(
      modifier = modifier.fillMaxSize(),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Icon(
        imageVector = Icons.Filled.Person,
        contentDescription = null,
        modifier = Modifier.size(MessageIconSize),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = "No active subscription",
        style = MaterialTheme.typography.titleMedium,
        modifier =
            Modifier.padding(top = MaterialTheme.spacing.lg, bottom = MaterialTheme.spacing.xs),
    )
    Text(
        text = "Add or activate one from the Passes tab.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

/** Shown instead of the pass while its reopen cooldown is active. */
@Composable
private fun CooldownLockedMessage(cooldown: Duration, modifier: Modifier = Modifier) {
  Column(
      modifier = modifier.fillMaxSize(),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Icon(
        imageVector = Icons.Filled.Lock,
        contentDescription = null,
        modifier = Modifier.size(MessageIconSize),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = "Already entered the pool",
        style = MaterialTheme.typography.titleMedium,
        modifier =
            Modifier.padding(top = MaterialTheme.spacing.lg, bottom = MaterialTheme.spacing.xs),
    )
    Text(
        text = "You can show your pass again in ${formatCooldown(cooldown)}.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.testTag(SubscriptionQuickViewScreenTestTags.COOLDOWN_MESSAGE),
    )
  }
}

/**
 * Renders the pass plus the Accept button; calls [onAccepted] once tapped. The user pinch-zooms and
 * pans to bring the QR code up to size themselves - rather than the app guessing where it is on the
 * page - since that guess depends on on-device detection that isn't always available.
 */
@Composable
private fun PassDisplayAndAccept(
    uri: String,
    onAccepted: () -> Unit,
    modifier: Modifier = Modifier,
    zoomViewModel: PassZoomViewModel =
        // Activity-scoped so the zoom outlives this navigation entry.
        viewModel(
            viewModelStoreOwner =
                (LocalActivity.current as? ComponentActivity)
                    ?: checkNotNull(LocalViewModelStoreOwner.current),
        ),
) {
  val pageBitmap by rememberPassFirstPage(uri)
  val transform by zoomViewModel.transform.collectAsState()
  SideEffect { zoomViewModel.onPassShown(uri) }
  // Don't leave the last gesture waiting on the save delay when the screen goes away.
  DisposableEffect(zoomViewModel) { onDispose { zoomViewModel.persistNow() } }

  PassCardAndAccept(
      pageBitmap = pageBitmap,
      transform = transform,
      onViewportChanged = { zoomViewModel.onViewportChanged(it) },
      onGesture = { zoom, fromCenter, pan, viewport ->
        zoomViewModel.onGesture(zoom, fromCenter, pan, viewport)
      },
      onAccepted = onAccepted,
      modifier = modifier,
  )
}

/**
 * The hint, the pass card (the page, or its loading state when [pageBitmap] is null) and the
 * Accepted button. Stateless: the zoom and the render live in the caller.
 */
@Composable
internal fun PassCardAndAccept(
    pageBitmap: Bitmap?,
    transform: PassTransform,
    onViewportChanged: (Size) -> Unit,
    onGesture: (zoom: Float, fromCenter: Offset, pan: Offset, viewport: Size) -> Unit,
    onAccepted: () -> Unit,
    modifier: Modifier = Modifier,
) {
  var viewport by remember { mutableStateOf(Size.Zero) }
  val loaded = pageBitmap != null
  Column(
      modifier = modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
  ) {
    Text(
        text = "Pinch to zoom in on the QR code so it fills the screen for the scanner.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    // The pass page stays white with dark ink in both themes, so the code scans.
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier =
            Modifier.weight(1f)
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
      val bitmap = pageBitmap
      if (bitmap == null) {
        CircularProgressIndicator(
            modifier =
                Modifier.size(PoolDimens.IconButton)
                    .testTag(SubscriptionQuickViewScreenTestTags.LOADING_INDICATOR),
        )
      } else {
        Image(
            bitmap = bitmap.asImageBitmap(),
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

    // A scan the scanner declines must not count as an entry. There's no dedicated
    // "Declined" control for that: simply not tapping Accepted already leaves nothing
    // recorded, and the pass stays up for the user to try scanning again.
    PoolButton(
        text = "Accepted",
        onClick = onAccepted,
        icon = ImageVector.vectorResource(R.drawable.ic_check_accepted),
        modifier =
            Modifier.fillMaxWidth()
                .alpha(if (loaded) 1f else ACCEPT_LOADING_ALPHA)
                .testTag(SubscriptionQuickViewScreenTestTags.ACCEPT_BUTTON),
    )
  }
}

/** Forces the current activity's screen brightness to maximum while this composable is shown. */
@Composable
private fun MaxBrightness() {
  val activity = LocalActivity.current ?: return
  DisposableEffect(activity) {
    val window = activity.window
    val originalBrightness = window.attributes.screenBrightness

    val maxParams = window.attributes
    maxParams.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
    window.attributes = maxParams

    onDispose {
      val restoredParams = window.attributes
      restoredParams.screenBrightness = originalBrightness
      window.attributes = restoredParams
    }
  }
}
