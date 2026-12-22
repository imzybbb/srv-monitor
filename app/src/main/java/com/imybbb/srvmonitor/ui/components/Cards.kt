package com.imybbb.srvmonitor.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import com.imybbb.srvmonitor.ui.theme.AppColors
import com.imybbb.srvmonitor.ui.theme.AppRadii
import com.imybbb.srvmonitor.ui.theme.AppSizes
import com.imybbb.srvmonitor.ui.theme.AppSpacing
import com.imybbb.srvmonitor.ui.theme.AppTypography
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun StatusDot(
    color: Color,
    size: Dp = AppSizes.ServiceStatusDot,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun MetricProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = AppColors.Elevated,
    fillColor: Color = AppColors.Accent
) {
    val targetProgress = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 300),
        label = "metricProgress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(AppSizes.ProgressBarHeight)
            .clip(RoundedCornerShape(AppRadii.Pill))
            .background(trackColor)
    ) {
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(RoundedCornerShape(AppRadii.Pill))
                    .background(fillColor)
            )
        }
    }
}

@Composable
fun SurfaceCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(AppSpacing.Section),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(AppRadii.Card))
            .background(AppColors.Surface)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun KpiCardHeader(
    label: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
    ) {
        icon()
        Text(
            text = label,
            style = AppTypography.CardLabel,
            maxLines = 1
        )
    }
}

@Composable
fun KpiProgressCard(
    label: String,
    valueText: AnnotatedString,
    valueStyle: TextStyle,
    progress: Float,
    caption: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    SurfaceCard(modifier = modifier) {
        KpiCardHeader(label = label, icon = icon)
        Spacer(modifier = Modifier.height(AppSpacing.Compact))
        Text(
            text = valueText,
            style = valueStyle,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(AppSpacing.Compact))
        MetricProgressBar(progress = progress)
        Spacer(modifier = Modifier.height(AppSpacing.Compact))
        Text(
            text = caption,
            style = AppTypography.CardCaption,
            maxLines = 1
        )
    }
}

@Composable
fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    labelFirst: Boolean = false
) {
    Column(modifier = modifier) {
        if (labelFirst) {
            StatTileLabel(label = label, leadingIcon = leadingIcon)
            Spacer(modifier = Modifier.height(AppSpacing.Micro))
            Text(
                text = value,
                style = AppTypography.StatValue,
                maxLines = 1,
                softWrap = false
            )
        } else {
            Text(
                text = value,
                style = AppTypography.StatValue,
                maxLines = 1,
                softWrap = false
            )
            Spacer(modifier = Modifier.height(AppSpacing.Micro))
            StatTileLabel(label = label, leadingIcon = leadingIcon)
        }
    }
}

@Composable
private fun StatTileLabel(
    label: String,
    leadingIcon: (@Composable () -> Unit)?
) {
    if (leadingIcon == null) {
        Text(
            text = label,
            style = AppTypography.CardCaption,
            maxLines = 1
        )
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
        ) {
            leadingIcon()
            Text(
                text = label,
                style = AppTypography.CardCaption,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LoadKpiCard(
    load1: Double?,
    load5: Double?,
    load15: Double?,
    modifier: Modifier = Modifier
) {
    SurfaceCard(modifier = modifier) {
        KpiCardHeader(
            label = "负载",
            icon = { ServerIcon(tint = AppColors.TextTertiary) }
        )
        Spacer(modifier = Modifier.height(AppSpacing.Compact))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatTile(label = "1m", value = formatLoad(load1))
            StatTile(label = "5m", value = formatLoad(load5))
            StatTile(label = "15m", value = formatLoad(load15))
        }
        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(AppSpacing.Compact))
        Text(
            text = "平均负载",
            style = AppTypography.CardCaption,
            maxLines = 1
        )
    }
}

@Composable
fun UptimeKpiCard(
    uptimeSec: Long?,
    modifier: Modifier = Modifier
) {
    SurfaceCard(modifier = modifier.fillMaxWidth()) {
        KpiCardHeader(
            label = "运行时长",
            icon = { ClockIcon(tint = AppColors.TextTertiary) }
        )
        Spacer(modifier = Modifier.height(AppSpacing.Compact))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = formatUptime(uptimeSec),
                style = AppTypography.UptimeValue,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = "自上次重启",
                style = AppTypography.CardCaption,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ServiceRow(
    name: String,
    valueText: String,
    isOnline: Boolean,
    showDivider: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(AppSizes.ServiceRowHeight)
                .padding(horizontal = AppSpacing.Section),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusDot(
                color = if (isOnline) AppColors.ServiceOnline else AppColors.OfflineDot,
                size = AppSizes.ServiceStatusDot
            )
            Spacer(modifier = Modifier.width(AppSpacing.Compact))
            Text(
                text = name,
                style = AppTypography.ServiceName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = valueText,
                style = AppTypography.ServiceValue.copy(
                    color = if (isOnline) AppColors.TextSecondary else AppColors.TextTertiary
                ),
                maxLines = 1,
                softWrap = false
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = AppSpacing.Section),
                thickness = AppSizes.DividerThickness,
                color = AppColors.Hairline
            )
        }
    }
}

@Composable
fun NetworkKpiCard(
    rxMb: Double?,
    txMb: Double?,
    modifier: Modifier = Modifier
) {
    SurfaceCard(modifier = modifier.fillMaxWidth()) {
        KpiCardHeader(
            label = "网络",
            icon = { NetworkIcon(tint = AppColors.TextTertiary) }
        )
        Spacer(modifier = Modifier.height(AppSpacing.Compact))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Section)
        ) {
            StatTile(
                label = "接收",
                value = formatNetworkMb(rxMb),
                leadingIcon = { ArrowDownIcon(tint = AppColors.TextTertiary) },
                labelFirst = true,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "发送",
                value = formatNetworkMb(txMb),
                leadingIcon = { ArrowUpIcon(tint = AppColors.TextTertiary) },
                labelFirst = true,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

fun buildRatioAnnotatedText(primary: String, suffix: String): AnnotatedString {
    return buildAnnotatedString {
        append(primary)
        withStyle(
            SpanStyle(
                fontSize = AppTypography.KpiUnitSuffix.fontSize,
                fontWeight = AppTypography.KpiUnitSuffix.fontWeight,
                color = AppColors.TextSecondary,
                fontFeatureSettings = AppTypography.KpiUnitSuffix.fontFeatureSettings
            )
        ) {
            append(suffix)
        }
    }
}

fun formatOneDecimal(value: Double): String {
    return String.format(Locale.US, "%.1f", value)
}

fun formatCompactGb(value: Double): String {
    val rounded = value.roundToInt()
    return if (abs(value - rounded) < 0.05) {
        rounded.toString()
    } else {
        formatOneDecimal(value)
    }
}

fun formatLoad(value: Double?): String {
    return value?.let { String.format(Locale.US, "%.2f", it) } ?: "--"
}

fun formatUptime(uptimeSec: Long?): String {
    if (uptimeSec == null) return "--"
    val safeSec = uptimeSec.coerceAtLeast(0L)
    val days = safeSec / 86_400L
    val hours = (safeSec % 86_400L) / 3_600L
    val minutes = (safeSec % 3_600L) / 60L
    val seconds = safeSec % 60L
    return if (days >= 1L) {
        String.format(Locale.US, "%d天 %02d:%02d:%02d", days, hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }
}

fun formatNetworkMb(valueMb: Double?): String {
    return valueMb?.let { "${formatOneDecimal(it)} MB" } ?: "--"
}
