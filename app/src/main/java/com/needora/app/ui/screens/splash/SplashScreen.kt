package com.needora.app.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.needora.app.R
import com.needora.app.ui.components.NeedoraLogo
import com.needora.app.ui.theme.NeedoraBluePrimary
import com.needora.app.ui.theme.NeedoraBluePrimaryDark
import com.needora.app.ui.theme.NeedoraSkySecondary
import com.needora.app.ui.theme.NeedoraTheme
import com.needora.app.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    durationMillis: Int = 2100,
) {
    val logoScale = remember { Animatable(0.72f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val loadingProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            )
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
            )
        }
        launch {
            delay(220)
            textAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            )
        }
        loadingProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
        )
        delay(180)
        onSplashFinished()
    }

    SplashContent(
        logoScale = logoScale.value,
        logoAlpha = logoAlpha.value,
        textAlpha = textAlpha.value,
        loadingProgress = loadingProgress.value,
    )
}

@Composable
private fun SplashContent(
    logoScale: Float,
    logoAlpha: Float,
    textAlpha: Float,
    loadingProgress: Float,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_pulse")

    val pulseOuter by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_outer",
    )
    val pulseInner by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_inner",
    )

    val dotPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "dot_phase",
    )

    val statusText = when {
        loadingProgress < 0.35f -> "Initializing relief network"
        loadingProgress < 0.72f -> "Loading shelters & advisories"
        else -> "Ready to help"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        NeedoraBluePrimaryDark,
                        NeedoraBluePrimary,
                        NeedoraSkySecondary,
                    ),
                ),
            ),
    ) {
        // Subtle pulsing relief-wave rings behind the logo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = this.center
            val baseRadius = minOf(size.width, size.height) * 0.16f
            val maxExtraRadius = minOf(size.width, size.height) * 0.34f

            listOf(pulseOuter, pulseInner % 1f).forEach { progress ->
                val radius = baseRadius + progress * maxExtraRadius
                val alpha = (1f - progress) * 0.22f
                drawCircle(
                    color = PureWhite.copy(alpha = alpha),
                    radius = radius,
                    center = center.copy(y = center.y * 0.90f),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 32.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Elevated circular halo + vector Needora logo
            Box(
                modifier = Modifier
                    .scale(logoScale)
                    .alpha(logoAlpha),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier.size(136.dp),
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.16f),
                ) {}
                NeedoraLogo(
                    size = 104.dp,
                    badgeColor = PureWhite,
                    emblemColor = NeedoraBluePrimaryDark,
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App Name & Tagline
            Column(
                modifier = Modifier.alpha(textAlpha),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                    ),
                    color = PureWhite,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.3.sp,
                    ),
                    color = PureWhite.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Smooth loading bar + animated dots + status caption
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(textAlpha),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(3) { index ->
                        val distance = kotlin.math.abs((dotPhase - index).let {
                            if (it > 1.5f) 3f - it else if (it < -1.5f) 3f + it else it
                        })
                        val dotScale = 1f + (1f - distance.coerceIn(0f, 1f)) * 0.45f
                        val dotAlpha = 0.45f + (1f - distance.coerceIn(0f, 1f)) * 0.55f
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .scale(dotScale)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = dotAlpha)),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(PureWhite.copy(alpha = 0.25f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction = loadingProgress.coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(50))
                            .background(PureWhite),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PureWhite.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashContentPreview() {
    NeedoraTheme {
        SplashContent(
            logoScale = 1f,
            logoAlpha = 1f,
            textAlpha = 1f,
            loadingProgress = 0.65f,
        )
    }
}
