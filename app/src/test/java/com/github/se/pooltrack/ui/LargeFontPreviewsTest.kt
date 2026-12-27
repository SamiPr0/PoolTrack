// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui

import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.github.se.pooltrack.ui.account.*
import com.github.se.pooltrack.ui.components.*
import com.github.se.pooltrack.ui.entry.*
import com.github.se.pooltrack.ui.history.*
import com.github.se.pooltrack.ui.history.entry.*
import com.github.se.pooltrack.ui.home.*
import com.github.se.pooltrack.ui.home.state.HomeUiState
import com.github.se.pooltrack.ui.subscription.passes.*
import com.github.se.pooltrack.ui.subscription.quickview.*
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.ui.theme.WaterDepth
import com.github.se.pooltrack.ui.update.*
import com.github.se.pooltrack.utils.assertAllTextWhole
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The largest font size of the system settings. */
private const val LARGEST_FONT_SCALE = 2f

private class Screen(
    val name: String,
    val light: @Composable () -> Unit,
    val dark: @Composable () -> Unit = light,
)

private fun themed(name: String, content: @Composable () -> Unit) =
    Screen(
        name,
        { PoolTrackTheme(darkTheme = false) { content() } },
        { PoolTrackTheme(darkTheme = true) { content() } },
    )

private fun home(name: String, state: HomeUiState) =
    Screen(name, { HomePage(state, WaterDepth.Surface, 0) })

private val SCREENS =
    listOf(
        home("home", PreviewDefault),
        home("home, empty", PreviewEmpty),
        home("home, expired pass", PreviewExpired),
        Screen("deep end", { DeepEndPreview() }),
        Screen("gift", { ChristmasPreview() }),
        themed("history") { DefaultView() },
        themed("history, link banner") { LinkBannerView() },
        themed("history, month") { MonthView() },
        themed("history, year") { YearView() },
        themed("history, scrolled") { ScrolledView() },
        themed("history, empty") { EmptyView() },
        themed("history, entry added") { EntryAddedView() },
        Screen("add entry", { AddPastEntrySheetPreview() }),
        Screen("add entry, taken", { AddPastEntryErrorPreview() }),
        Screen("add entry, future", { AddPastEntryFuturePreview() }),
        Screen("date picker", { AddPastEntryDatePickerPreview() }),
        Screen("time picker", { AddPastEntryTimePickerPreview() }),
        Screen("entry", { EntryDetailsPreview() }),
        Screen("entry, no distance", { EntryNotRecordedPreview() }),
        Screen("entry, limited pass", { EntryLimitedPassPreview() }),
        Screen("edit distance", { EntryEditDistanceInvalidPreview() }),
        Screen("delete entry", { EntryDeletePreview() }),
        Screen("passes", { PassesListPreview() }),
        Screen("passes, none active", { PassesListNoActivePreview() }),
        Screen("passes, empty", { PassesEmptyPreview() }),
        Screen("pass, active", { PassDetailActivePreview() }),
        Screen("pass, expired", { PassDetailExpiredPreview() }),
        Screen("delete pass", { DeletePassPreview() }),
        Screen("edit pass, by date", { EditPassPreview() }),
        Screen("edit pass, by entries", { EditPassByEntriesPreview() }),
        Screen("add pass", { AddPassPreview() }),
        Screen("show pass", { DefaultLightPreview() }, { DefaultDarkPreview() }),
        Screen("sign in", { SignInLightPreview() }, { SignInDarkPreview() }),
        Screen("account dialog", { AccountDialogLightPreview() }, { AccountDialogDarkPreview() }),
        Screen("update", { AvailableLightPreview() }, { AvailableDarkPreview() }),
        Screen("downloading", { DownloadingLightPreview() }, { DownloadingDarkPreview() }),
        Screen("install", { ReadyPermissionLightPreview() }, { ReadyPermissionDarkPreview() }),
        Screen("update failed", { FailedCanSkipLightPreview() }, { FailedCanSkipDarkPreview() }),
        themed("components, glow page") { GlowPageLightPreview() },
        Screen("components, dialog", { DialogLightPreview() }, { DialogDarkPreview() }),
    )

/**
 * Every preview, in Light and Dark, at the largest font size on a narrow phone. The screen is tall
 * so that previews which don't scroll aren't cut by their own end.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h2400dp", fontScale = LARGEST_FONT_SCALE)
class LargeFontPreviewsTest(
    @Suppress("unused") private val name: String,
    private val dark: Boolean,
    private val content: @Composable () -> Unit,
) {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  /** Breaks if a fixed size or a squeezed row cuts a text once the font is enlarged. */
  @Test
  fun allTextIsWhole() {
    composeRule.setContent { InSystemTheme(dark, content) }

    composeRule.assertAllTextWhole()
  }

  companion object {
    @JvmStatic
    @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, dark={1}")
    fun screens(): List<Array<Any>> = SCREENS.flatMap {
      listOf(arrayOf(it.name, false, it.light), arrayOf(it.name, true, it.dark))
    }
  }
}

/** [content] as on a phone set to the [dark] theme, for the previews that follow the system. */
@Composable
private fun InSystemTheme(dark: Boolean, content: @Composable () -> Unit) {
  val night = if (dark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
  val configuration = Configuration(LocalConfiguration.current).apply { uiMode = night }
  CompositionLocalProvider(LocalConfiguration provides configuration, content = content)
}
