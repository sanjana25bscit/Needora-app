package com.needora.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.needora.app.ui.theme.NeedoraBluePrimary
import com.needora.app.ui.theme.PureWhite

/**
 * Vector-drawn Needora brand mark: a rounded relief shield enclosing
 * a bold stylized "N" and a subtle aid-cross badge.
 */
@Composable
fun NeedoraLogo(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    badgeColor: Color = PureWhite,
    emblemColor: Color = NeedoraBluePrimary,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Needora logo" },
    ) {
        val w = this.size.width
        val h = this.size.height

        // Shield silhouette
        val shieldPath = Path().apply {
            moveTo(w * 0.50f, h * 0.04f)
            lineTo(w * 0.88f, h * 0.17f)
            cubicTo(
                w * 0.90f, h * 0.52f,
                w * 0.78f, h * 0.79f,
                w * 0.50f, h * 0.96f,
            )
            cubicTo(
                w * 0.22f, h * 0.79f,
                w * 0.10f, h * 0.52f,
                w * 0.12f, h * 0.17f,
            )
            close()
        }
        drawPath(path = shieldPath, color = badgeColor)

        // Subtle inner shield outline for depth
        val innerShield = Path().apply {
            moveTo(w * 0.50f, h * 0.11f)
            lineTo(w * 0.81f, h * 0.22f)
            cubicTo(
                w * 0.82f, h * 0.50f,
                w * 0.72f, h * 0.74f,
                w * 0.50f, h * 0.88f,
            )
            cubicTo(
                w * 0.28f, h * 0.74f,
                w * 0.18f, h * 0.50f,
                w * 0.19f, h * 0.22f,
            )
            close()
        }
        drawPath(
            path = innerShield,
            color = emblemColor.copy(alpha = 0.12f),
            style = Stroke(width = w * 0.028f),
        )

        // Stylized bold "N" stroke
        val nPath = Path().apply {
            moveTo(w * 0.34f, h * 0.67f)
            lineTo(w * 0.34f, h * 0.37f)
            lineTo(w * 0.66f, h * 0.67f)
            lineTo(w * 0.66f, h * 0.37f)
        }
        drawPath(
            path = nPath,
            color = emblemColor,
            style = Stroke(
                width = w * 0.105f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        // Small relief cross accent at the top center of the shield
        val crossBarThickness = w * 0.052f
        val crossBarLength = w * 0.15f
        val crossCenterY = h * 0.22f
        drawRoundRect(
            color = emblemColor,
            topLeft = Offset(w * 0.50f - crossBarLength / 2f, crossCenterY - crossBarThickness / 2f),
            size = Size(crossBarLength, crossBarThickness),
            cornerRadius = CornerRadius(crossBarThickness / 2f, crossBarThickness / 2f),
        )
        drawRoundRect(
            color = emblemColor,
            topLeft = Offset(w * 0.50f - crossBarThickness / 2f, crossCenterY - crossBarLength / 2f),
            size = Size(crossBarThickness, crossBarLength),
            cornerRadius = CornerRadius(crossBarThickness / 2f, crossBarThickness / 2f),
        )
    }
}
