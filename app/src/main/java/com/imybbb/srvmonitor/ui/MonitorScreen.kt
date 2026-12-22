package com.imybbb.srvmonitor.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.imybbb.srvmonitor.data.DiskMetrics
import com.imybbb.srvmonitor.data.FetchResult
import com.imybbb.srvmonitor.data.MemoryMetrics
import com.imybbb.srvmonitor.data.MetricsRepository
import com.imybbb.srvmonitor.data.NetworkMetrics
import com.imybbb.srvmonitor.data.ServerMetrics
import com.imybbb.srvmonitor.data.ServiceStatus
import com.imybbb.srvmonitor.ui.components.CpuIcon
import com.imybbb.srvmonitor.ui.components.DiskIcon
import com.imybbb.srvmonitor.ui.components.KpiProgressCard
import com.imybbb.srvmonitor.ui.components.LoadKpiCard
import com.imybbb.srvmonitor.ui.components.MemoryIcon
import com.imybbb.srvmonitor.ui.components.NetworkKpiCard
import com.imybbb.srvmonitor.ui.components.RefreshIcon
import com.imybbb.srvmonitor.ui.components.ServiceRow
import com.imybbb.srvmonitor.ui.components.StatusDot
import com.imybbb.srvmonitor.ui.components.SurfaceCard
import com.imybbb.srvmonitor.ui.components.UptimeKpiCard
import com.imybbb.srvmonitor.ui.components.buildRatioAnnotatedText
import com.imybbb.srvmonitor.ui.components.formatCompactGb
import com.imybbb.srvmonitor.ui.components.formatOneDecimal
import com.imybbb.srvmonitor.ui.theme.AppColors
import com.imybbb.srvmonitor.ui.theme.AppRadii
import com.imybbb.srvmonitor.ui.theme.AppSizes
import com.imybbb.srvmonitor.ui.theme.AppSpacing
import com.imybbb.srvmonitor.ui.theme.AppTypography
import com.imybbb.srvmonitor.ui.theme.SrvMonitorTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private const val POLL_INTERVAL_MS = 5_000L

@Immutable
data class MonitorUiState(
    val metrics: ServerMetrics? = null,
    val lastSuccessTimeText: String? = null,
    val lastPollFailed: Boolean = false,
    val isManualRefreshing: Boolean = false,
    val isPullRefreshing: Boolean = false
) {
    val isOnline: Boolean
        get() = metrics != null && !lastPollFailed
}

@Stable
class MonitorStateHolder(
    private val repository: MetricsRepository,
    private val scope: CoroutineScope
) {
    var uiState by mutableStateOf(MonitorUiState())
        private set

    private val refreshMutex = Mutex()
    private val timeFormatter = DateTimeFormatter
        .ofPattern("HH:mm:ss", Locale.US)
        .withZone(ZoneId.systemDefault())

    suspend fun pollOnce() {
        if (!refreshMutex.tryLock()) return
        try {
            executeFetch()
        } finally {
            refreshMutex.unlock()
        }
    }

    fun triggerManualRefresh(fromPull: Boolean) {
        if (uiState.isManualRefreshing) return
        uiState = uiState.copy(
            isManualRefreshing = true,
            isPullRefreshing = fromPull
        )
        scope.launch {
            try {
                refreshMutex.withLock {
                    executeFetch()
                }
            } finally {
                uiState = uiState.copy(
                    isManualRefreshing = false,
                    isPullRefreshing = false
                )
            }
        }
    }

    private suspend fun executeFetch() {
        when (val result = repository.fetchMetrics()) {
            is FetchResult.Success -> {
                val formattedTime = timeFormatter.format(Instant.now())
                uiState = uiState.copy(
                    metrics = result.metrics,
                    lastSuccessTimeText = formattedTime,
                    lastPollFailed = false
                )
            }
            is FetchResult.Failure -> {
                uiState = uiState.copy(lastPollFailed = true)
            }
        }
    }
}

@Composable
fun MonitorScreen(
    repository: MetricsRepository = remember { MetricsRepository() }
) {
    val coroutineScope = rememberCoroutineScope()
    val stateHolder = remember(repository, coroutineScope) {
        MonitorStateHolder(repository = repository, scope = coroutineScope)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentPollOnce by rememberUpdatedState<suspend () -> Unit>(
        newValue = { stateHolder.pollOnce() }
    )

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (isActive) {
                currentPollOnce()
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    MonitorContent(
        uiState = stateHolder.uiState,
        onRefreshClick = { stateHolder.triggerManualRefresh(fromPull = false) },
        onPullRefresh = { stateHolder.triggerManualRefresh(fromPull = true) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitorContent(
    uiState: MonitorUiState,
    onRefreshClick: () -> Unit,
    onPullRefresh: () -> Unit
) {
    val pullToRefreshState = rememberPullToRefreshState()
    val metrics = uiState.metrics
    val contentAlpha by animateFloatAsState(
        targetValue = if (uiState.lastPollFailed && metrics != null) 0.72f else 1f,
        animationSpec = tween(durationMillis = 200),
        label = "staleContentAlpha"
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AppColors.Canvas
    ) {
        PullToRefreshBox(
            isRefreshing = uiState.isPullRefreshing,
            onRefresh = onPullRefresh,
            state = pullToRefreshState,
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullToRefreshState,
                    isRefreshing = uiState.isPullRefreshing,
                    modifier = Modifier.align(Alignment.TopCenter),
                    containerColor = AppColors.Elevated,
                    color = AppColors.Accent
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppSpacing.PageHorizontal)
            ) {
                Spacer(modifier = Modifier.height(AppSpacing.Section))

                MonitorHeader(
                    isOnline = uiState.isOnline,
                    showConnectionError = uiState.lastPollFailed,
                    isRefreshing = uiState.isManualRefreshing && !uiState.isPullRefreshing,
                    onRefreshClick = onRefreshClick
                )

                Spacer(modifier = Modifier.height(AppSpacing.Section))

                KpiSection(
                    metrics = metrics,
                    modifier = Modifier.alpha(contentAlpha)
                )

                Spacer(modifier = Modifier.height(AppSpacing.Section))

                ServicesSection(
                    services = metrics?.services,
                    modifier = Modifier.alpha(contentAlpha)
                )

                Spacer(modifier = Modifier.height(AppSpacing.Section))

                NetworkKpiCard(
                    rxMb = metrics?.net?.rxMb,
                    txMb = metrics?.net?.txMb,
                    modifier = Modifier.alpha(contentAlpha)
                )

                Spacer(modifier = Modifier.height(AppSpacing.Section))

                FooterSection(lastSuccessTimeText = uiState.lastSuccessTimeText)

                Spacer(modifier = Modifier.height(AppSpacing.Bottom))
            }
        }
    }
}

@Composable
private fun MonitorHeader(
    isOnline: Boolean,
    showConnectionError: Boolean,
    isRefreshing: Boolean,
    onRefreshClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "ECS 监控",
                style = AppTypography.HeaderTitle,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(AppSpacing.Micro))
            Text(
                text = MetricsRepository.SERVER_HOST,
                style = AppTypography.HeaderSubtitle,
                maxLines = 1
            )
            if (showConnectionError) {
                Spacer(modifier = Modifier.height(AppSpacing.Micro))
                Text(
                    text = "连接失败",
                    style = AppTypography.ErrorLabel,
                    maxLines = 1
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Compact)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
            ) {
                StatusDot(
                    color = if (isOnline) AppColors.HeaderOnline else AppColors.TextTertiary,
                    size = AppSizes.HeaderStatusDot
                )
                Text(
                    text = if (isOnline) "在线" else "离线",
                    style = AppTypography.HeaderStatus.copy(
                        color = if (isOnline) AppColors.HeaderOnline else AppColors.TextTertiary
                    ),
                    maxLines = 1
                )
            }

            RefreshButton(
                isRefreshing = isRefreshing,
                onClick = onRefreshClick
            )
        }
    }
}

@Composable
private fun RefreshButton(
    isRefreshing: Boolean,
    onClick: () -> Unit
) {
    val rotation = if (isRefreshing) {
        val transition = rememberInfiniteTransition(label = "refreshSpin")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 750, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "refreshAngle"
        )
        angle
    } else {
        0f
    }

    Box(
        modifier = Modifier
            .size(AppSizes.RefreshButton)
            .clip(RoundedCornerShape(AppRadii.Button))
            .background(AppColors.Surface)
            .semantics { contentDescription = "刷新" }
            .clickable(enabled = !isRefreshing, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        RefreshIcon(
            tint = if (isRefreshing) AppColors.TextPrimary else AppColors.TextSecondary,
            modifier = Modifier.graphicsLayer { rotationZ = rotation }
        )
    }
}

@Composable
private fun KpiSection(
    metrics: ServerMetrics?,
    modifier: Modifier = Modifier
) {
    val cpuPct = metrics?.cpuPct?.coerceIn(0.0, 100.0)
    val cpuDisplay = cpuPct?.let { "${formatOneDecimal(it)}%" } ?: "--"
    val cpuProgress = cpuPct?.let { (it / 100.0).toFloat() } ?: 0f

    val memoryDisplay = formatMemoryDisplay(metrics?.mem)
    val diskDisplay = formatDiskDisplay(metrics?.disk)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Compact)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Compact)
        ) {
            KpiProgressCard(
                label = "CPU",
                valueText = AnnotatedString(cpuDisplay),
                valueStyle = AppTypography.KpiValueLarge,
                progress = cpuProgress,
                caption = "占用",
                icon = { CpuIcon(tint = AppColors.TextTertiary) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            KpiProgressCard(
                label = "内存",
                valueText = memoryDisplay.text,
                valueStyle = AppTypography.KpiValueMedium,
                progress = memoryDisplay.progress,
                caption = "已用 / 总量",
                icon = { MemoryIcon(tint = AppColors.TextTertiary) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Compact)
        ) {
            KpiProgressCard(
                label = "磁盘",
                valueText = diskDisplay.text,
                valueStyle = AppTypography.KpiValueMedium,
                progress = diskDisplay.progress,
                caption = diskDisplay.caption,
                icon = { DiskIcon(tint = AppColors.TextTertiary) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            LoadKpiCard(
                load1 = metrics?.load1,
                load5 = metrics?.load5,
                load15 = metrics?.load15,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        UptimeKpiCard(uptimeSec = metrics?.uptimeSec)
    }
}

@Composable
private fun ServicesSection(
    services: ServiceStatus?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "服务状态",
            style = AppTypography.SectionLabel,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(AppSpacing.Compact))
        SurfaceCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = AppSpacing.Micro)
        ) {
            ServiceRow(
                name = "SnowLuma",
                valueText = formatBoolStatus(services?.snowluma),
                isOnline = services?.snowluma == true,
                showDivider = true
            )
            ServiceRow(
                name = "轻量汐",
                valueText = formatBoolStatus(services?.qinglixi),
                isOnline = services?.qinglixi == true,
                showDivider = true
            )
            ServiceRow(
                name = "OneBot 客户端",
                valueText = services?.wsClients?.let { "$it 个连接" } ?: "--",
                isOnline = (services?.wsClients ?: 0) > 0,
                showDivider = true
            )
            ServiceRow(
                name = "电脑 worker",
                valueText = formatBoolStatus(services?.pcWorker),
                isOnline = services?.pcWorker == true,
                showDivider = false
            )
        }
    }
}

@Composable
private fun FooterSection(lastSuccessTimeText: String?) {
    val footerText = if (lastSuccessTimeText != null) {
        "上次更新 $lastSuccessTimeText"
    } else {
        "尚未连接"
    }
    Text(
        text = footerText,
        style = AppTypography.Footer,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
        maxLines = 1
    )
}

private data class FormattedBarMetric(
    val text: AnnotatedString,
    val progress: Float,
    val caption: String = ""
)

private fun formatMemoryDisplay(mem: MemoryMetrics?): FormattedBarMetric {
    val totalMb = mem?.totalMb
    if (totalMb == null || totalMb <= 0.0) {
        return FormattedBarMetric(text = AnnotatedString("--"), progress = 0f)
    }

    val usedMb = mem.usedMb ?: mem.availableMb?.let { (totalMb - it).coerceAtLeast(0.0) }
    val progress = usedMb?.let { (it / totalMb).toFloat().coerceIn(0f, 1f) } ?: 0f

    val text = if (totalMb < 1024.0) {
        val usedPart = usedMb?.let { formatOneDecimal(it) } ?: "--"
        val totalPart = " / ${formatOneDecimal(totalMb)} MB"
        buildRatioAnnotatedText(usedPart, totalPart)
    } else {
        val usedPart = usedMb?.let { formatOneDecimal(it / 1024.0) } ?: "--"
        val totalPart = " / ${formatOneDecimal(totalMb / 1024.0)} GB"
        buildRatioAnnotatedText(usedPart, totalPart)
    }

    return FormattedBarMetric(text = text, progress = progress)
}

private fun formatDiskDisplay(disk: DiskMetrics?): FormattedBarMetric {
    val totalGb = disk?.totalGb
    if (totalGb == null || totalGb <= 0.0) {
        val pct = disk?.pct
        return FormattedBarMetric(
            text = AnnotatedString("--"),
            progress = pct?.let { (it / 100.0).toFloat().coerceIn(0f, 1f) } ?: 0f,
            caption = pct?.let { "${it.roundToInt().coerceIn(0, 100)}%" } ?: "--"
        )
    }

    val usedGb = disk.usedGb ?: disk.pct?.let { totalGb * (it / 100.0) }
    val effectivePct = disk.pct ?: usedGb?.let { (it / totalGb) * 100.0 }
    val progress = effectivePct?.let { (it / 100.0).toFloat().coerceIn(0f, 1f) } ?: 0f
    val caption = effectivePct?.let { "${it.roundToInt().coerceIn(0, 100)}%" } ?: "--"

    val usedPart = usedGb?.let { formatOneDecimal(it) } ?: "--"
    val totalPart = " / ${formatCompactGb(totalGb)} GB"

    return FormattedBarMetric(
        text = buildRatioAnnotatedText(usedPart, totalPart),
        progress = progress,
        caption = caption
    )
}

private fun formatBoolStatus(value: Boolean?): String = when (value) {
    true -> "在线"
    false -> "离线"
    null -> "--"
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0A)
@Composable
private fun MonitorContentPreview() {
    SrvMonitorTheme {
        MonitorContent(
            uiState = MonitorUiState(
                metrics = ServerMetrics(
                    ok = true,
                    uptimeSec = 1_051_512L,
                    load1 = 0.42,
                    load5 = 0.38,
                    load15 = 0.35,
                    cpuPct = 37.4,
                    mem = MemoryMetrics(
                        totalMb = 7987.2,
                        usedMb = 5324.8,
                        availableMb = 2662.4
                    ),
                    disk = DiskMetrics(
                        totalGb = 40.0,
                        usedGb = 23.4,
                        pct = 58.5
                    ),
                    net = NetworkMetrics(
                        rxMb = 123.4,
                        txMb = 45.6
                    ),
                    services = ServiceStatus(
                        snowluma = true,
                        qinglixi = true,
                        wsClients = 3,
                        pcWorker = false
                    )
                ),
                lastSuccessTimeText = "22:08:15",
                lastPollFailed = false
            ),
            onRefreshClick = {},
            onPullRefresh = {}
        )
    }
}
