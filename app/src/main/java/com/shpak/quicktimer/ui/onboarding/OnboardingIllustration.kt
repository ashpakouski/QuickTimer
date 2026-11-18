package com.shpak.quicktimer.ui.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.shpak.quicktimer.R
import com.shpak.quicktimer.core.designsystem.theme.TimerTextStyles
import com.shpak.quicktimer.util.toTimerDisplay
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

private val CanvasWidth = 312.dp
private val CanvasHeight = 300.dp
private val IllustrationShape = RoundedCornerShape(40.dp)

private const val DemoStartSeconds = 272

@Composable
internal fun OnboardingIllustration(
    page: OnboardingPage,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(IllustrationShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        IllustrationCanvas {
            when (page) {
                OnboardingPage.TILE -> TileIllustration()
                OnboardingPage.NOTIFICATION -> NotificationIllustration()
                // OnboardingPage.FLOATING_WINDOW -> FloatingIllustration()
                // OnboardingPage.SOUNDS -> SoundsIllustration()
            }
        }

//        if (page.isPremium) {
//            PremiumBadge(
//                modifier = Modifier
//                    .align(Alignment.TopStart)
//                    .padding(16.dp)
//            )
//        }
    }
}

@Composable
private fun IllustrationCanvas(
    content: @Composable () -> Unit
) {
    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        val scale = minOf(1f, maxWidth / CanvasWidth, maxHeight / CanvasHeight)

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .requiredSize(CanvasWidth, CanvasHeight)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            content()
        }
    }
}

@Composable
private fun PremiumBadge(
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(16.dp)
        )

        Text(
            text = stringResource(R.string.onboarding_badge_premium),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun rememberDemoCountdown(): State<String> =
    produceState(
        initialValue = DemoStartSeconds.toCountdownText()
    ) {
        var seconds = DemoStartSeconds
        while (true) {
            delay(1.seconds)
            seconds = if (seconds > 1) {
                seconds - 1
            } else {
                DemoStartSeconds
            }
            value = seconds.toCountdownText()
        }
    }

private fun Int.toCountdownText(): String = (this * 1000L).toTimerDisplay()

@Composable
private fun PlaceholderBar(
    widthFraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth(widthFraction)
            .height(height)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.18f))
    )
}

// region Quick Settings tile

private val TileSpacing = 10.dp
private val TileHeight = 68.dp
private val TileShape = RoundedCornerShape(24.dp)

@Composable
private fun TileIllustration() {
    val countdown by rememberDemoCountdown()
    val pulse by rememberInfiniteTransition(label = "tilePulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tileScale"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(TileSpacing),
        modifier = Modifier.fillMaxWidth()
    ) {
        TileRow {
            PlaceholderTile(Icons.Rounded.Wifi, Modifier.weight(1f))
            PlaceholderTile(Icons.Rounded.Bluetooth, Modifier.weight(1f))
        }

        TileRow {
            TimerTile(
                countdown = countdown,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = pulse
                        scaleY = pulse
                    }
            )
            PlaceholderTile(Icons.Rounded.FlashlightOn, Modifier.weight(1f))
        }

        TileRow {
            PlaceholderTile(Icons.Rounded.AirplanemodeActive, Modifier.weight(1f))
            PlaceholderTile(Icons.Rounded.DoNotDisturbOn, Modifier.weight(1f))
        }
    }
}

@Composable
private fun TileRow(content: @Composable RowScope.() -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(TileSpacing),
        modifier = Modifier.fillMaxWidth(),
        content = content
    )
}

@Composable
private fun PlaceholderTile(
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .height(TileHeight)
            .clip(TileShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 18.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        PlaceholderBar(widthFraction = 0.8f)
    }
}

@Composable
private fun TimerTile(
    countdown: String,
    modifier: Modifier = Modifier
) {
    val contentColor = MaterialTheme.colorScheme.onPrimary

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .height(TileHeight)
            .shadow(10.dp, TileShape)
            .clip(TileShape)
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 18.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Timer,
            contentDescription = null,
            tint = contentColor
        )

        Column {
            Text(
                text = stringResource(R.string.tile_label),
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = countdown,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = TimerTextStyles.countdown.fontFeatureSettings
                ),
                color = contentColor.copy(alpha = 0.8f),
                maxLines = 1
            )
        }
    }
}

// endregion

// region Notification

@Composable
private fun NotificationIllustration() {
    val countdown by rememberDemoCountdown()

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = countdown,
                style = TimerTextStyles.wheelSelected,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NotificationAction(
                    label = stringResource(R.string.notification_button_pause),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                NotificationAction(
                    label = stringResource(R.string.notification_button_cancel),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        PlaceholderNotification(alpha = 0.7f)
        PlaceholderNotification(alpha = 0.4f)
    }
}

@Composable
private fun NotificationAction(
    label: String,
    containerColor: Color,
    contentColor: Color
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
        maxLines = 1,
        modifier = Modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 18.dp, vertical = 9.dp)
    )
}

@Composable
private fun PlaceholderNotification(alpha: Float) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .graphicsLayer {
                this.alpha = alpha
            }
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 20.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.18f))
        )

        PlaceholderBar(widthFraction = 0.6f)
    }
}

// endregion

// region Floating timer

private val FloatingWindowWidth = 140.dp
private val FloatingWindowHeight = 72.dp
private val FloatingWindowInset = 12.dp
private val FloatingWindowShape = RoundedCornerShape(24.dp)

// Keeps the app underneath clear of the Premium badge in the card's corner
private val PremiumBadgeClearance = 36.dp

@Composable
private fun FloatingIllustration() {
    val countdown by rememberDemoCountdown()
    val travel by rememberInfiniteTransition(
        label = "floatingTravel"
    ).animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2_600, delayMillis = 500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatingFraction"
    )

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // The app underneath: a video and a few lines of text
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(top = PremiumBadgeClearance)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.size(56.dp)
                )
            }

            PlaceholderBar(widthFraction = 0.9f, height = 12.dp)
            PlaceholderBar(widthFraction = 0.7f, height = 12.dp)
            PlaceholderBar(widthFraction = 0.45f, height = 12.dp)
        }

        FloatingWindow(
            countdown = countdown,
            modifier = Modifier.offset {
                val start = CanvasWidth - FloatingWindowWidth - FloatingWindowInset
                val top = PremiumBadgeClearance + FloatingWindowInset
                val bottom = CanvasHeight - FloatingWindowHeight - FloatingWindowInset
                IntOffset(
                    x = lerp(start, FloatingWindowInset, travel).roundToPx(),
                    y = lerp(top, bottom, travel).roundToPx()
                )
            }
        )
    }
}

@Composable
private fun FloatingWindow(
    countdown: String,
    modifier: Modifier = Modifier
) {
    val contentColor = MaterialTheme.colorScheme.onPrimary

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        modifier = modifier
            .size(FloatingWindowWidth, FloatingWindowHeight)
            .shadow(16.dp, FloatingWindowShape)
            .clip(FloatingWindowShape)
            .background(MaterialTheme.colorScheme.primary)
    ) {
        CircularProgressIndicator(
            progress = { 0.7f },
            strokeWidth = 4.dp,
            strokeCap = StrokeCap.Round,
            color = contentColor,
            trackColor = contentColor.copy(alpha = 0.25f),
            modifier = Modifier.size(32.dp)
        )

        Text(
            text = countdown,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFeatureSettings = TimerTextStyles.countdown.fontFeatureSettings
            ),
            color = contentColor,
            maxLines = 1
        )
    }
}

// endregion

// region Custom sounds

private class EqualizerBar(val peak: Float, val durationMillis: Int)

private val EqualizerBars = listOf(
    EqualizerBar(0.5f, 520),
    EqualizerBar(0.8f, 700),
    EqualizerBar(1f, 430),
    EqualizerBar(0.7f, 610),
    EqualizerBar(0.9f, 480),
    EqualizerBar(0.6f, 760),
    EqualizerBar(1f, 560),
    EqualizerBar(0.75f, 640),
    EqualizerBar(0.5f, 450)
)
private const val EqualizerBarRest = 0.12f
private val EqualizerBarWidth = 14.dp
private val EqualizerBarSpacing = 10.dp
private val EqualizerHeight = 124.dp

@Composable
private fun SoundsIllustration() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Equalizer()
        SelectedSound()
    }
}

@Composable
private fun Equalizer() {
    val color = MaterialTheme.colorScheme.primary
    val transition = rememberInfiniteTransition(label = "equalizer")
    val levels = EqualizerBars.map { bar ->
        transition.animateFloat(
            initialValue = EqualizerBarRest,
            targetValue = bar.peak,
            animationSpec = infiniteRepeatable(
                animation = tween(bar.durationMillis, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "equalizerBar"
        )
    }
    val width =
        EqualizerBarWidth * EqualizerBars.size + EqualizerBarSpacing * (EqualizerBars.size - 1)

    Canvas(
        modifier = Modifier.size(width, EqualizerHeight)
    ) {
        val barWidth = EqualizerBarWidth.toPx()
        val step = barWidth + EqualizerBarSpacing.toPx()

        levels.forEachIndexed { index, level ->
            val x = index * step + barWidth / 2
            val halfLength = (size.height - barWidth) * level.value / 2
            drawLine(
                color = color,
                start = Offset(x, center.y - halfLength),
                end = Offset(x, center.y + halfLength),
                strokeWidth = barWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun SelectedSound() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .shadow(10.dp, CircleShape)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 8.dp, end = 22.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }

        Text(
            text = stringResource(R.string.onboarding_sounds_sample),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

// endregion