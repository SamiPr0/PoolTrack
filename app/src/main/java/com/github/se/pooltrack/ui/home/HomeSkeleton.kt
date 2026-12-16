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

private const val DAYS = 7
private const val DIM = 0.6f

/** What Home shows while the swims are being read: the shapes of the cards, not their content. */
@Composable
fun HomeSkeleton(modifier: Modifier = Modifier) {
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
    SkeletonCard(height = 216.dp, shape = MaterialTheme.shapes.extraLarge) {
      Bar(70.dp, 10.dp)
      Bar(150.dp, 44.dp, MaterialTheme.shapes.medium)
      Bar(190.dp, 10.dp)
    }
    Bar(90.dp, 14.dp)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      repeat(DAYS) { Bar(34.dp, 34.dp, CircleShape) }
    }
    SkeletonCard(height = 108.dp) {
      Bar(80.dp, 10.dp)
      Bar(170.dp, 14.dp)
      Bar(200.dp, 8.dp)
    }
    SkeletonCard(height = 168.dp) {
      Bar(120.dp, 10.dp)
      Bar(110.dp, 32.dp, MaterialTheme.shapes.medium)
      Bar(280.dp, 32.dp, CircleShape)
    }
  }
}

@Composable
private fun SkeletonCard(
    height: Dp,
    shape: Shape = MaterialTheme.shapes.large,
    content: @Composable () -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  Surface(
      modifier = Modifier.fillMaxWidth().height(height),
      shape = shape,
      color = scheme.surfaceContainer.copy(alpha = DIM),
      border = BorderStroke(1.dp, scheme.outlineVariant),
  ) {
    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      content()
    }
  }
}

@Composable
private fun Bar(width: Dp, height: Dp, shape: Shape = MaterialTheme.shapes.extraSmall) {
  Box(
      Modifier.width(width)
          .height(height)
          .clip(shape)
          .background(MaterialTheme.colorScheme.surfaceContainerHigh)
  )
}
