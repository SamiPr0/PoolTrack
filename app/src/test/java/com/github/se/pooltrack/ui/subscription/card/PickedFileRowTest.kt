package com.github.se.pooltrack.ui.subscription.card

import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PickedFileRowTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun kind_tellsThePagesOfAPdf_orAnImage() {
    assertEquals("Image", pickedFileKind(null))
    assertEquals("PDF · 1 page", pickedFileKind(1))
    assertEquals("PDF · 3 pages", pickedFileKind(3))
  }

  @Test
  fun aFileThatCannotBeOpened_hasNoPages() = runBlocking {
    val file =
        loadPickedFile(
            ApplicationProvider.getApplicationContext(),
            "content://missing/pass.pdf",
            Dispatchers.Unconfined,
        )

    assertEquals(null, file.pages)
  }

  @Test
  fun row_showsTheFileOnceItIsRead_andReportsChange() {
    var changes = 0
    val file = mutableStateOf<PickedFile?>(null)
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        PickedFileRow(uri = "", file = file.value, onChange = { changes++ })
      }
    }
    composeRule.onNodeWithText("pass.pdf").assertDoesNotExist()

    file.value = PickedFile("pass.pdf", 1)

    composeRule.onNodeWithText("pass.pdf").assertExists()
    composeRule.onNodeWithText("PDF · 1 page").assertExists()
    composeRule.onNodeWithTag(PICKED_FILE_CHANGE_TAG).performClick()
    assertEquals(1, changes)
  }
}
