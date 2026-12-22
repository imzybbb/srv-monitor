package com.imybbb.srvmonitor.data

import androidx.compose.runtime.Immutable

@Immutable
data class MemoryMetrics(
    val totalMb: Double? = null,
    val availableMb: Double? = null,
    val usedMb: Double? = null,
    val swapTotalMb: Double? = null,
    val swapUsedMb: Double? = null
)

@Immutable
data class DiskMetrics(
    val totalGb: Double? = null,
    val usedGb: Double? = null,
    val pct: Double? = null
)

@Immutable
data class NetworkMetrics(
    val rxMb: Double? = null,
    val txMb: Double? = null
)

@Immutable
data class ServiceStatus(
    val snowluma: Boolean? = null,
    val qinglixi: Boolean? = null,
    val wsClients: Int? = null,
    val pcWorker: Boolean? = null
)

@Immutable
data class ServerMetrics(
    val ok: Boolean = true,
    val ts: Double? = null,
    val host: String? = null,
    val uptimeSec: Long? = null,
    val load1: Double? = null,
    val load5: Double? = null,
    val load15: Double? = null,
    val cpuPct: Double? = null,
    val mem: MemoryMetrics = MemoryMetrics(),
    val disk: DiskMetrics = DiskMetrics(),
    val net: NetworkMetrics = NetworkMetrics(),
    val services: ServiceStatus = ServiceStatus()
)

sealed interface FetchResult {
    data class Success(val metrics: ServerMetrics) : FetchResult
    data class Failure(val reason: String) : FetchResult
}
