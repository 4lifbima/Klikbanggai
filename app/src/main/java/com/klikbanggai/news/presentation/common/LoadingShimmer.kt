package com.klikbanggai.news.presentation.common

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.klikbanggai.news.ui.theme.AppShapes

@Composable
fun ShimmerEffect(
    modifier: Modifier = Modifier,
    content: @Composable (Brush) -> Unit
) {
    val shimmerColors = listOf(
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    )

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )

    content(brush)
}

@Composable
fun NewsCardShimmer(
    modifier: Modifier = Modifier
) {
    ShimmerEffect { brush ->
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = AppShapes.CardShape,
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column {
                // Image placeholder
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(brush)
                )

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // Title placeholder
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .clip(AppShapes.ChipShape)
                            .background(brush)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Title line 2
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(20.dp)
                            .clip(AppShapes.ChipShape)
                            .background(brush)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Excerpt placeholder
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .clip(AppShapes.ChipShape)
                            .background(brush)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(16.dp)
                            .clip(AppShapes.ChipShape)
                            .background(brush)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Date placeholder
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .height(12.dp)
                            .clip(AppShapes.ChipShape)
                            .background(brush)
                    )
                }
            }
        }
    }
}

@Composable
fun NewsCardCompactShimmer(
    modifier: Modifier = Modifier
) {
    ShimmerEffect { brush ->
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = AppShapes.CardShape,
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Thumbnail placeholder
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(AppShapes.ImageShape)
                        .background(brush)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // Category placeholder
                    Box(
                        modifier = Modifier
                            .width(60.dp)
                            .height(12.dp)
                            .clip(AppShapes.ChipShape)
                            .background(brush)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Title placeholder
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .clip(AppShapes.ChipShape)
                            .background(brush)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(16.dp)
                            .clip(AppShapes.ChipShape)
                            .background(brush)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Date placeholder
                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .height(12.dp)
                            .clip(AppShapes.ChipShape)
                            .background(brush)
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryChipShimmer(
    modifier: Modifier = Modifier
) {
    ShimmerEffect { brush ->
        Box(
            modifier = modifier
                .width(80.dp)
                .height(32.dp)
                .clip(AppShapes.ChipShape)
                .background(brush)
        )
    }
}

@Composable
fun DetailHeaderShimmer(
    modifier: Modifier = Modifier
) {
    ShimmerEffect { brush ->
        Column(modifier = modifier) {
            // Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .background(brush)
            )

            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Category
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(24.dp)
                        .clip(AppShapes.ChipShape)
                        .background(brush)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Title
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .clip(AppShapes.ChipShape)
                        .background(brush)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(28.dp)
                        .clip(AppShapes.ChipShape)
                        .background(brush)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Author info
                Row {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(brush)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(16.dp)
                                .clip(AppShapes.ChipShape)
                                .background(brush)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Box(
                            modifier = Modifier
                                .width(80.dp)
                                .height(12.dp)
                                .clip(AppShapes.ChipShape)
                                .background(brush)
                        )
                    }
                }
            }
        }
    }
}
