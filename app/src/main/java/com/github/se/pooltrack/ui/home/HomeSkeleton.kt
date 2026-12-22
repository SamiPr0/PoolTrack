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
private val FirstLineOffset = 8.dp
private val SecondLineOffset = 28.dp
private val DistanceOffset = 16.dp
private val DistanceEnd = 16.dp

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
      Bar(CardInset, 40.dp, 70.dp, 12.dp)
      Bar(CardInset, 62.dp, 150.dp, 44.dp, MaterialTheme.shapes.medium)
      Bar(CardInset, 118.dp, 190.dp, 12.dp)
    }
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s14)) {
      Block(Modifier.size(WeekTitleWidth, WeekTitleHeight), PillShape)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        repeat(DAYS) { Block(Modifier.size(PoolDayDotSize), CircleShape) }
      }
    }
    SkeletonCard(PassCardHeight, large, sweep) {
      Bar(CardInset, 24.dp, 80.dp, 11.dp)
      Bar(CardInset, 46.dp, 170.dp, 16.dp)
      Bar(CardInset, 78.dp, 200.dp, 8.dp)
    }
    SkeletonCard(StatsCardHeight, large, sweep) {
      Bar(CardInset, 22.dp, 120.dp, 11.dp)
      Bar(CardInset, 44.dp, 110.dp, 36.dp, MaterialTheme.shapes.medium)
      Block(
          Modifier.padding(start = CardInset, top = 100.dp, end = CardInset)
              .fillMaxWidth()
              .height(34.dp),
          PillShape,
      )
      Bar(CardInset, 144.dp, 60.dp, 10.dp)
      EndBar(CardInset, 144.dp, 80.dp, 10.dp)
    }
    SkeletonCard(ListCardHeight, large, sweep) {
      repeat(ROWS) {
        val top = DateTop + RowPitch * it
        Bar(DateStart, top, DateSize, DateSize, MaterialTheme.shapes.medium)
        Bar(TextStart, top + FirstLineOffset, 130.dp, 12.dp)
        Bar(TextStart, top + SecondLineOffset, 80.dp, 9.dp)
        EndBar(DistanceEnd, top + DistanceOffset, 44.dp, 12.dp)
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

/** A placeholder line or block at ([x], [y]) in its card. */
@Composable
private fun Bar(x: Dp, y: Dp, width: Dp, height: Dp, shape: Shape = PillShape) {
  Block(Modifier.offset(x, y).size(width, height), shape)
}

/** A [Bar] placed [end] from the right edge. */
@Composable
private fun BoxScope.EndBar(end: Dp, y: Dp, width: Dp, height: Dp) {
  Block(Modifier.align(Alignment.TopEnd).offset(-end, y).size(width, height), PillShape)
}

@Composable
private fun Block(modifier: Modifier, shape: Shape) {
  Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh, shape))
}
