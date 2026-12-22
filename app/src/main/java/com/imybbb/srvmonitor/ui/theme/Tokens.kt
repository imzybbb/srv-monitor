package com.imybbb.srvmonitor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AppColors {
    val Canvas = Color(0xFF0A0A0A)
    val Surface = Color(0xFF141415)
    val Elevated = Color(0xFF222225)
    val Hairline = Color(0x0FFFFFFF)

    val TextPrimary = Color(0xFFFAFAFA)
    val TextSecondary = Color(0xFFA1A1AA)
    val TextTertiary = Color(0xFF71717A)
    val OfflineDot = Color(0xFF52525B)

    // Single accent used sparingly (< 5% screen area)
    val Accent = Color(0xFF5B7BFA)

    // Low-saturation status tokens
    val HeaderOnline = Color(0xFF4ADE80)
    val ServiceOnline = Color(0xFF34D399)
    val Error = Color(0xFFF87171)
}

object AppSpacing {
    val Micro = 4.dp
    val Compact = 8.dp
    val Section = 16.dp
    val PageHorizontal = 20.dp
    val Bottom = 24.dp
}

object AppRadii {
    val Pill = 6.dp
    val Button = 10.dp
    val Card = 16.dp
}

object AppSizes {
    val RefreshButton = 40.dp
    val ServiceRowHeight = 48.dp
    val ProgressBarHeight = 4.dp
    val HeaderStatusDot = 6.dp
    val ServiceStatusDot = 8.dp
    val DividerThickness = 1.dp
}

object AppTypography {
    private const val TABULAR_NUMS = "tnum"

    val HeaderTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp,
        color = AppColors.TextPrimary
    )

    val HeaderSubtitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = TABULAR_NUMS,
        color = AppColors.TextSecondary
    )

    val HeaderStatus = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = AppColors.TextTertiary
    )

    val ErrorLabel = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = AppColors.Error
    )

    val SectionLabel = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.6.sp,
        color = AppColors.TextTertiary
    )

    val CardLabel = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = AppColors.TextSecondary
    )

    val CardCaption = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontFeatureSettings = TABULAR_NUMS,
        color = AppColors.TextTertiary
    )

    val KpiValueLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = TABULAR_NUMS,
        color = AppColors.TextPrimary
    )

    val KpiValueMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = TABULAR_NUMS,
        color = AppColors.TextPrimary
    )

    val KpiUnitSuffix = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = TABULAR_NUMS,
        color = AppColors.TextSecondary
    )

    val UptimeValue = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp,
        fontFeatureSettings = TABULAR_NUMS,
        color = AppColors.TextPrimary
    )

    val StatValue = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontFeatureSettings = TABULAR_NUMS,
        color = AppColors.TextPrimary
    )

    val ServiceName = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = AppColors.TextPrimary
    )

    val ServiceValue = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = TABULAR_NUMS,
        color = AppColors.TextTertiary
    )

    val Footer = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = TABULAR_NUMS,
        color = AppColors.TextTertiary
    )
}

private val SrvDarkColorScheme = darkColorScheme(
    primary = AppColors.Accent,
    onPrimary = AppColors.TextPrimary,
    background = AppColors.Canvas,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.Surface,
    onSurface = AppColors.TextPrimary,
    surfaceVariant = AppColors.Elevated,
    onSurfaceVariant = AppColors.TextSecondary,
    error = AppColors.Error,
    onError = AppColors.TextPrimary
)

private val SrvMaterialTypography = Typography(
    titleLarge = AppTypography.HeaderTitle,
    bodyMedium = AppTypography.ServiceName,
    bodySmall = AppTypography.CardCaption,
    labelMedium = AppTypography.CardLabel
)

@Composable
fun SrvMonitorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SrvDarkColorScheme,
        typography = SrvMaterialTypography,
        content = content
    )
}
