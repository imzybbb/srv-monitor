package com.imybbb.srvmonitor.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.imybbb.srvmonitor.ui.theme.AppColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RefreshIcon(
    modifier: Modifier = Modifier,
    tint: Color = AppColors.TextSecondary,
    size: Dp = 18.dp,
    strokeWidth: Dp = 1.5.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = strokeWidth.toPx()
        val inset = w * 0.18f
        val arcSize = Size(w - inset * 2f, h - inset * 2f)

        drawArc(
            color = tint,
            startAngle = 20f,
            sweepAngle = 295f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(
                width = strokePx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        val cx = w * 0.5f
        val cy = h * 0.5f
        val radius = arcSize.width * 0.5f
        val endRad = (-45.0 * PI / 180.0)
        val tipX = cx + (radius * cos(endRad)).toFloat()
        val tipY = cy + (radius * sin(endRad)).toFloat()
        val barb = w * 0.20f

        drawLine(
            color = tint,
            start = Offset(tipX, tipY),
            end = Offset(tipX - barb, tipY),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(tipX, tipY),
            end = Offset(tipX, tipY - barb),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun ServerIcon(
    modifier: Modifier = Modifier,
    tint: Color = AppColors.TextSecondary,
    size: Dp = 14.dp,
    strokeWidth: Dp = 1.5.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = strokeWidth.toPx()
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val corner = CornerRadius(w * 0.08f, h * 0.08f)

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.16f),
            size = Size(w * 0.72f, h * 0.28f),
            cornerRadius = corner,
            style = stroke
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.56f),
            size = Size(w * 0.72f, h * 0.28f),
            cornerRadius = corner,
            style = stroke
        )

        val dotRadius = strokePx * 0.55f
        drawCircle(
            color = tint,
            radius = dotRadius,
            center = Offset(w * 0.28f, h * 0.30f)
        )
        drawCircle(
            color = tint,
            radius = dotRadius,
            center = Offset(w * 0.28f, h * 0.70f)
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.54f, h * 0.30f),
            end = Offset(w * 0.72f, h * 0.30f),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.54f, h * 0.70f),
            end = Offset(w * 0.72f, h * 0.70f),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun CpuIcon(
    modifier: Modifier = Modifier,
    tint: Color = AppColors.TextSecondary,
    size: Dp = 14.dp,
    strokeWidth: Dp = 1.5.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = strokeWidth.toPx()
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.24f, h * 0.24f),
            size = Size(w * 0.52f, h * 0.52f),
            cornerRadius = CornerRadius(w * 0.08f, h * 0.08f),
            style = stroke
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.40f, h * 0.40f),
            size = Size(w * 0.20f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.03f, h * 0.03f),
            style = stroke
        )

        val pins = floatArrayOf(0.38f, 0.62f)
        for (p in pins) {
            // Top & bottom pins
            drawLine(tint, Offset(w * p, h * 0.10f), Offset(w * p, h * 0.24f), strokePx, StrokeCap.Round)
            drawLine(tint, Offset(w * p, h * 0.76f), Offset(w * p, h * 0.90f), strokePx, StrokeCap.Round)
            // Left & right pins
            drawLine(tint, Offset(w * 0.10f, h * p), Offset(w * 0.24f, h * p), strokePx, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.76f, h * p), Offset(w * 0.90f, h * p), strokePx, StrokeCap.Round)
        }
    }
}

@Composable
fun MemoryIcon(
    modifier: Modifier = Modifier,
    tint: Color = AppColors.TextSecondary,
    size: Dp = 14.dp,
    strokeWidth: Dp = 1.5.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = strokeWidth.toPx()
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.12f, h * 0.26f),
            size = Size(w * 0.76f, h * 0.38f),
            cornerRadius = CornerRadius(w * 0.06f, h * 0.06f),
            style = stroke
        )
        drawLine(tint, Offset(w * 0.37f, h * 0.36f), Offset(w * 0.37f, h * 0.54f), strokePx, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.63f, h * 0.36f), Offset(w * 0.63f, h * 0.54f), strokePx, StrokeCap.Round)

        val pins = floatArrayOf(0.26f, 0.42f, 0.58f, 0.74f)
        for (p in pins) {
            drawLine(tint, Offset(w * p, h * 0.64f), Offset(w * p, h * 0.78f), strokePx, StrokeCap.Round)
        }
    }
}

@Composable
fun DiskIcon(
    modifier: Modifier = Modifier,
    tint: Color = AppColors.TextSecondary,
    size: Dp = 14.dp,
    strokeWidth: Dp = 1.5.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = strokeWidth.toPx()
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.16f),
            size = Size(w * 0.72f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.10f, h * 0.10f),
            style = stroke
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.14f, h * 0.58f),
            end = Offset(w * 0.86f, h * 0.58f),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.28f, h * 0.71f),
            end = Offset(w * 0.48f, h * 0.71f),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = tint,
            radius = strokePx * 0.55f,
            center = Offset(w * 0.70f, h * 0.71f)
        )
    }
}

@Composable
fun NetworkIcon(
    modifier: Modifier = Modifier,
    tint: Color = AppColors.TextSecondary,
    size: Dp = 14.dp,
    strokeWidth: Dp = 1.5.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = strokeWidth.toPx()

        // Up arrow (left)
        drawLine(tint, Offset(w * 0.34f, h * 0.20f), Offset(w * 0.34f, h * 0.80f), strokePx, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.20f, h * 0.34f), Offset(w * 0.34f, h * 0.20f), strokePx, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.48f, h * 0.34f), Offset(w * 0.34f, h * 0.20f), strokePx, StrokeCap.Round)

        // Down arrow (right)
        drawLine(tint, Offset(w * 0.66f, h * 0.20f), Offset(w * 0.66f, h * 0.80f), strokePx, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.52f, h * 0.66f), Offset(w * 0.66f, h * 0.80f), strokePx, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.80f, h * 0.66f), Offset(w * 0.66f, h * 0.80f), strokePx, StrokeCap.Round)
    }
}

@Composable
fun ClockIcon(
    modifier: Modifier = Modifier,
    tint: Color = AppColors.TextSecondary,
    size: Dp = 14.dp,
    strokeWidth: Dp = 1.5.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = strokeWidth.toPx()

        drawCircle(
            color = tint,
            radius = w * 0.36f,
            center = Offset(w * 0.50f, h * 0.50f),
            style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, h * 0.50f),
            end = Offset(w * 0.50f, h * 0.28f),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, h * 0.50f),
            end = Offset(w * 0.66f, h * 0.60f),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun ArrowDownIcon(
    modifier: Modifier = Modifier,
    tint: Color = AppColors.TextTertiary,
    size: Dp = 12.dp,
    strokeWidth: Dp = 1.5.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = strokeWidth.toPx()

        drawLine(tint, Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, h * 0.82f), strokePx, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.26f, h * 0.58f), Offset(w * 0.50f, h * 0.82f), strokePx, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.74f, h * 0.58f), Offset(w * 0.50f, h * 0.82f), strokePx, StrokeCap.Round)
    }
}

@Composable
fun ArrowUpIcon(
    modifier: Modifier = Modifier,
    tint: Color = AppColors.TextTertiary,
    size: Dp = 12.dp,
    strokeWidth: Dp = 1.5.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = strokeWidth.toPx()

        drawLine(tint, Offset(w * 0.50f, h * 0.82f), Offset(w * 0.50f, h * 0.18f), strokePx, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.26f, h * 0.42f), Offset(w * 0.50f, h * 0.18f), strokePx, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.74f, h * 0.42f), Offset(w * 0.50f, h * 0.18f), strokePx, StrokeCap.Round)
    }
}
