package com.github.se.pooltrack.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing

private val LineHeight = 10.dp
private val TitleHeight = 14.dp
private val HeroCardHeight = 216.dp
private val HeroKickerWidth = 70.dp
private val HeroNumberWidth = 150.dp
private val HeroNumberHeight = 44.dp
private val HeroDetailWidth = 190.dp
private val WeekTitleWidth = 90.dp
private val DayDotSize = 34.dp
private val PassCardHeight = 108.dp
private val PassKickerWidth = 80.dp
private val PassTitleWidth = 170.dp
private val PassBarWidth = 200.dp
private val PassBarHeight = 8.dp
private val StatsCardHeight = 168.dp
private val StatsKickerWidth = 120.dp
private val StatsNumberWidth = 110.dp
private val StatsBarHeight = 32.dp
private val StatsLaneWidth = 280.dp
private const val DAYS = 7
private const val DIM = 0.6f

/** What Home shows while the swims are being read: the shapes of the cards, not their content. */
@Composable
fun HomeSkeleton(modifier: Modifier = Modifier) {
  val small = MaterialTheme.shapes.extraSmall
  val large = MaterialTheme.shapes.large
  Column(
      modifier = modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg),
  ) {
    SkeletonCard(height = HeroCardHeight, shape = MaterialTheme.shapes.extraLarge) {
      Bar(HeroKickerWidth, LineHeight, small)
      Bar(HeroNumberWidth, HeroNumberHeight, MaterialTheme.shapes.medium)
      Bar(HeroDetailWidth, LineHeight, small)
    }
    Bar(WeekTitleWidth, TitleHeight, small)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      repeat(DAYS) { Bar(DayDotSize, DayDotSize, CircleShape) }
    }
    SkeletonCard(height = PassCardHeight, shape = large) {
      Bar(PassKickerWidth, LineHeight, small)
      Bar(PassTitleWidth, TitleHeight, small)
      Bar(PassBarWidth, PassBarHeight, small)
    }
    SkeletonCard(height = StatsCardHeight, shape = large) {
      Bar(StatsKickerWidth, LineHeight, small)
      Bar(StatsNumberWidth, StatsBarHeight, MaterialTheme.shapes.medium)
      Bar(StatsLaneWidth, StatsBarHeight, CircleShape)
    }
  }
}

@Composable
private fun SkeletonCard(
    height: Dp,
    shape: Shape,
    content: @Composable () -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  Surface(
      modifier = Modifier.fillMaxWidth().height(height),
      shape = shape,
      color = scheme.surfaceContainer.copy(alpha = DIM),
      border = BorderStroke(PoolDimens.BorderHairline, scheme.outlineVariant),
  ) {
    Column(
        modifier = Modifier.padding(MaterialTheme.spacing.s20),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
    ) {
      content()
    }
  }
}

@Composable
private fun Bar(width: Dp, height: Dp, shape: Shape) {
  Box(
      Modifier.width(width)
          .height(height)
          .clip(shape)
          .background(MaterialTheme.colorScheme.surfaceContainerHigh)
  )
}
