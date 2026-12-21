package com.github.se.pooltrack.ui.update

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UpdateRequiredPreviewTest {

  @get:Rule val composeTestRule = createComposeRule()

  private fun assertRenders(preview: @Composable () -> Unit) {
    composeTestRule.setContent { preview() }

    composeTestRule.onNodeWithTag(UpdateRequiredScreenTestTags.SCREEN).assertIsDisplayed()
  }

  @Test fun availableLightPreview_renders() = assertRenders { AvailableLightPreview() }

  @Test fun availableDarkPreview_renders() = assertRenders { AvailableDarkPreview() }

  @Test fun downloadingLightPreview_renders() = assertRenders { DownloadingLightPreview() }

  @Test fun downloadingDarkPreview_renders() = assertRenders { DownloadingDarkPreview() }

  @Test fun readyToInstallLightPreview_renders() = assertRenders { ReadyToInstallLightPreview() }

  @Test fun readyToInstallDarkPreview_renders() = assertRenders { ReadyToInstallDarkPreview() }

  @Test fun readyPermissionLightPreview_renders() = assertRenders { ReadyPermissionLightPreview() }

  @Test fun readyPermissionDarkPreview_renders() = assertRenders { ReadyPermissionDarkPreview() }

  @Test fun failedLightPreview_renders() = assertRenders { FailedLightPreview() }

  @Test fun failedDarkPreview_renders() = assertRenders { FailedDarkPreview() }

  @Test fun failedCanSkipLightPreview_renders() = assertRenders { FailedCanSkipLightPreview() }

  @Test fun failedCanSkipDarkPreview_renders() = assertRenders { FailedCanSkipDarkPreview() }
}
