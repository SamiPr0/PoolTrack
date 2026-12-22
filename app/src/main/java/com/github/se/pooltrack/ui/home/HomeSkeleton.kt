package com.github.se.pooltrack.ui.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PoolCard
import com.github.se.pooltrack.ui.components.PoolDayDotSize
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing

private val HeroCardHeight = 216.dp
private val PassCardHeight = 108.dp
private val StatsCardHeight = 170.dp
private val ListCardHeight = 196.dp
private val CardInset = 20.dp

private val WeekTitleWidth = 90.dp
private val WeekTitleHeight = 14.dp
private const val DAYS = 7

private val DateSize = 46.dp
private val DateStart = 16.dp
private val DateTop = 14.dp
private val RowPitch = 62.dp
private const val ROWS = 3
private val TextStart = 74.dp
private val DistanceEnd = 16.dp

/** The place and size of one placeholder line or block in its card. */
private class BarSpec(val top: Dp, val width: Dp, val height: Dp)

private val HeroDateBar = BarSpec(top = 40.dp, width = 70.dp, height = 12.dp)
private val HeroNumberBar = BarSpec(top = 62.dp, width = 150.dp, height = 44.dp)
private val HeroCaptionBar = BarSpec(top = 118.dp, width = 190.dp, height = 12.dp)

private val PassLabelBar = BarSpec(top = 24.dp, width = 80.dp, height = 11.dp)
private val PassTitleBar = BarSpec(top = 46.dp, width = 170.dp, height = 16.dp)
private val PassValidityBar = BarSpec(top = 78.dp, width = 200.dp, height = 8.dp)

private val StatsLabelBar = BarSpec(top = 22.dp, width = 120.dp, height = 11.dp)
private val StatsNumberBar = BarSpec(top = 44.dp, width = 110.dp, height = 36.dp)
private val LaneTopOffset = 100.dp
private val LaneHeight = 34.dp
private val LaneStartBar = BarSpec(top = 144.dp, width = 60.dp, height = 10.dp)
private val LaneEndBar = BarSpec(top = 144.dp, width = 80.dp, height = 10.dp)

/** The bars of a list row, their tops counted from the top of the row's date block. */
private val RowTitleBar = BarSpec(top = 8.dp, width = 130.dp, height = 12.dp)
private val RowSubtitleBar = BarSpec(top = 28.dp, width = 80.dp, height = 9.dp)
private val RowDistanceBar = BarSpec(top = 16.dp, width = 44.dp, height = 12.dp)

private val ShimmerWidth = 110.dp
private const val SHIMMER_MILLIS = 1400

/** What Home shows while the swims are being read: the shapes of the cards, not their content. */
@Composable
fun HomeSkeleton(modifier: Modifier = Modifier) {
  val large = MaterialTheme.shapes.large
  val sweep =
      rememberInfiniteTransition(label = "shimmer")
          .animateFloat(
              initialValue = 0f,
              targetValue = 1f,
              animationSpec = infiniteRepeatable(tween(SHIMMER_MILLIS, easing = LinearEasing)),
              label = "shimmer sweep",
          )
  Column(
      modifier = modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg),
  ) {
    SkeletonCard(HeroCardHeight, MaterialTheme.shapes.extraLarge, sweep) {
      Bar(CardInset, HeroDateBar)
      Bar(CardInset, HeroNumberBar, MaterialTheme.shapes.medium)
      Bar(CardInset, HeroCaptionBar)
    }
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s14)) {
      Block(Modifier.size(WeekTitleWidth, WeekTitleHeight), PillShape)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        repeat(DAYS) { Block(Modifier.size(PoolDayDotSize), CircleShape) }
      }
    }
    SkeletonCard(PassCardHeight, large, sweep) {
      Bar(CardInset, PassLabelBar)
      Bar(CardInset, PassTitleBar)
      Bar(CardInset, PassValidityBar)
    }
    SkeletonCard(StatsCardHeight, large, sweep) {
      Bar(CardInset, StatsLabelBar)
      Bar(CardInset, StatsNumberBar, MaterialTheme.shapes.medium)
      Block(
          Modifier.padding(start = CardInset, top = LaneTopOffset, end = CardInset)
              .fillMaxWidth()
              .height(LaneHeight),
          PillShape,
      )
      Bar(CardInset, LaneStartBar)
      EndBar(CardInset, LaneEndBar)
    }
    SkeletonCard(ListCardHeight, large, sweep) {
      repeat(ROWS) {
        val top = DateTop + RowPitch * it
        Block(
            Modifier.offset(DateStart, top).size(DateSize),
            MaterialTheme.shapes.medium,
        )
        Bar(TextStart, RowTitleBar, offset = top)
        Bar(TextStart, RowSubtitleBar, offset = top)
        EndBar(DistanceEnd, RowDistanceBar, offset = top)
      }
    }
  }
}

/** A card outline with the shimmer band crossing it; [sweep] runs from 0 to 1. */
@Composable
private fun SkeletonCard(
    height: Dp,
    shape: Shape,
    sweep: State<Float>,
    content: @Composable BoxScope.() -> Unit,
) {
  val shimmer = MaterialTheme.poolColors.shimmer
  PoolCard(Modifier.height(height), MaterialTheme.colorScheme.surfaceContainer, shape) {
    Box(
        modifier =
            Modifier.drawWithContent {
              drawContent()
              val band = ShimmerWidth.toPx()
              val left = sweep.value * (size.width + band) - band
              drawRect(
                  Brush.horizontalGradient(
                      listOf(shimmer.copy(alpha = 0f), shimmer, shimmer.copy(alpha = 0f)),
                      startX = left,
                      endX = left + band,
                  ),
                  topLeft = Offset(left, 0f),
                  size = Size(band, size.height),
              )
            },
        content = content,
    )
  }
}

/** A placeholder line or block at [x] in its card, lowered by [offset] from the [spec]'s top. */
@Composable
private fun Bar(x: Dp, spec: BarSpec, shape: Shape = PillShape, offset: Dp = 0.dp) {
  Block(Modifier.offset(x, offset + spec.top).size(spec.width, spec.height), shape)
}

/** A [Bar] placed [end] from the right edge. */
@Composable
private fun BoxScope.EndBar(end: Dp, spec: BarSpec, offset: Dp = 0.dp) {
  Block(
      Modifier.align(Alignment.TopEnd)
          .offset(-end, offset + spec.top)
          .size(spec.width, spec.height),
      PillShape,
  )
}

@Composable
private fun Block(modifier: Modifier, shape: Shape) {
  Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh, shape))
}
