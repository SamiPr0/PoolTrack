// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.utils

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.text.TextLayoutResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

/**
 * Every text on screen, dialogs included, is whole: none cut or ellipsized, and no word broken in
 * two by a slot squeezed narrower than it. Text fields are left out: they scroll their content.
 */
fun ComposeTestRule.assertAllTextWhole() {
  val texts =
      onAllNodes(
              SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
              useUnmergedTree = true,
          )
          .fetchSemanticsNodes()
          .filterNot { it.config.contains(SemanticsActions.SetText) }
  assertTrue("No text on screen", texts.isNotEmpty())
  assertEquals("Clipped text", emptyList<String>(), texts.mapNotNull { flawOf(it) })
}

private fun flawOf(node: SemanticsNode): String? {
  val layouts = mutableListOf<TextLayoutResult>()
  node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
  val layout = layouts.firstOrNull() ?: return null
  val text = layout.layoutInput.text.text
  val lines = 0 until layout.lineCount
  return when {
    layout.didOverflowHeight -> "too tall: $text"
    lines.any { layout.isLineEllipsized(it) } -> "ellipsized: $text"
    lines.any { layout.lineWidth(it) > layout.size.width + ROUNDING } -> "too wide: $text"
    lines.drop(1).any { !breaksBetweenWords(text, layout.getLineStart(it)) } -> "word broken: $text"
    else -> null
  }
}

private fun TextLayoutResult.lineWidth(line: Int): Float = getLineRight(line) - getLineLeft(line)

private fun breaksBetweenWords(text: String, lineStart: Int): Boolean {
  val before = text[lineStart - 1]
  return before.isWhitespace() || before == '-'
}

/** Text is laid out in whole pixels. */
private const val ROUNDING = 1f
