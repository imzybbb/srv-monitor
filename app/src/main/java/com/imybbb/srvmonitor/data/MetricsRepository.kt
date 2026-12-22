package com.imybbb.srvmonitor.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class MetricsRepository(
    private val client: OkHttpClient = defaultClient()
) {
    suspend fun fetchMetrics(): FetchResult = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(METRICS_URL)
            .header(HEADER_TOKEN_NAME, HEADER_TOKEN_VALUE)
            .get()
            .build()

        val call = client.newCall(request)
        val completionHandle = coroutineContext[Job]?.invokeOnCompletion { cause ->
            if (cause != null) {
                call.cancel()
            }
        }

        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext FetchResult.Failure("HTTP ${response.code}")
                }
                val body = response.body?.string()
                if (body.isNullOrBlank()) {
                    return@withContext FetchResult.Failure("响应为空")
                }
                parseMetrics(body)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            coroutineContext.ensureActive()
            FetchResult.Failure(e.message ?: "网络异常")
        } finally {
            completionHandle?.dispose()
        }
    }

    internal fun parseMetrics(jsonText: String): FetchResult {
        val root = try {
            JSONObject(jsonText)
        } catch (_: JSONException) {
            return FetchResult.Failure("JSON 解析失败")
        }

        val okValue = root.optBooleanOrNull("ok")
        if (okValue == false) {
            return FetchResult.Failure("服务状态异常")
        }

        val loadArray = root.optJSONArray("load")
        val memJson = root.optJSONObject("mem")
        val diskJson = root.optJSONObject("disk")
        val netJson = root.optJSONObject("net")
        val servicesJson = root.optJSONObject("services")

        val metrics = ServerMetrics(
            ok = okValue ?: true,
            ts = root.optDoubleOrNull("ts"),
            host = root.optStringOrNull("host"),
            uptimeSec = root.optLongOrNull("uptime_sec"),
            load1 = loadArray.optDoubleAt(0),
            load5 = loadArray.optDoubleAt(1),
            load15 = loadArray.optDoubleAt(2),
            cpuPct = root.optDoubleOrNull("cpu_pct"),
            mem = MemoryMetrics(
                totalMb = memJson.optDoubleOrNull("total_mb"),
                availableMb = memJson.optDoubleOrNull("available_mb"),
                usedMb = memJson.optDoubleOrNull("used_mb"),
                swapTotalMb = memJson.optDoubleOrNull("swap_total_mb"),
                swapUsedMb = memJson.optDoubleOrNull("swap_used_mb")
            ),
            disk = DiskMetrics(
                totalGb = diskJson.optDoubleOrNull("total_gb"),
                usedGb = diskJson.optDoubleOrNull("used_gb"),
                pct = diskJson.optDoubleOrNull("pct")
            ),
            net = NetworkMetrics(
                rxMb = netJson.optDoubleOrNull("rx_mb"),
                txMb = netJson.optDoubleOrNull("tx_mb")
            ),
            services = ServiceStatus(
                snowluma = servicesJson.optServiceOnlineOrNull("snowluma"),
                qinglixi = servicesJson.optServiceOnlineOrNull("qinglixi"),
                wsClients = servicesJson.optIntOrNull("ws_clients"),
                pcWorker = servicesJson.optServiceOnlineOrNull("pc_worker")
            )
        )

        return FetchResult.Success(metrics)
    }

    companion object {
        const val SERVER_HOST = "8.148.78.144"
        private const val METRICS_URL = "http://8.148.78.144:8791/metrics"
        private const val HEADER_TOKEN_NAME = "X-Bridge-Token"
        private const val HEADER_TOKEN_VALUE = "bM_E8YTVrtxAsU5nMs4Xxo1L2XnY5v2d"

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .callTimeout(8, TimeUnit.SECONDS)
            .build()
    }
}

private fun JSONObject?.optDoubleOrNull(key: String): Double? {
    if (this == null || !has(key) || isNull(key)) return null
    val raw = opt(key) ?: return null
    val value = when (raw) {
        is Number -> raw.toDouble()
        is String -> raw.toDoubleOrNull()
        else -> null
    }
    return value?.takeIf { !it.isNaN() && !it.isInfinite() }
}

private fun JSONObject?.optLongOrNull(key: String): Long? {
    if (this == null || !has(key) || isNull(key)) return null
    val raw = opt(key) ?: return null
    return when (raw) {
        is Number -> raw.toLong()
        is String -> raw.toLongOrNull() ?: raw.toDoubleOrNull()?.toLong()
        else -> null
    }
}

private fun JSONObject?.optIntOrNull(key: String): Int? {
    return optLongOrNull(key)?.toInt()
}

private fun JSONObject?.optBooleanOrNull(key: String): Boolean? {
    if (this == null || !has(key) || isNull(key)) return null
    val raw = opt(key) ?: return null
    return when (raw) {
        is Boolean -> raw
        is Number -> raw.toInt() != 0
        is String -> when {
            raw.equals("true", ignoreCase = true) || raw == "1" -> true
            raw.equals("false", ignoreCase = true) || raw == "0" -> false
            else -> null
        }
        else -> null
    }
}

private fun JSONObject?.optServiceOnlineOrNull(key: String): Boolean? {
    if (this == null || !has(key) || isNull(key)) return null
    val raw = opt(key) ?: return null
    return when (raw) {
        is Boolean -> raw
        is Number -> raw.toDouble().let { !it.isNaN() && it != 0.0 }
        is String -> when (raw.trim().lowercase()) {
            "running", "active", "online", "ok", "up", "healthy", "true", "1", "started", "listening" -> true
            "stopped", "inactive", "offline", "failed", "down", "dead", "false", "0", "error", "disabled" -> false
            else -> null
        }
        else -> null
    }
}

private fun JSONObject?.optStringOrNull(key: String): String? {
    if (this == null || !has(key) || isNull(key)) return null
    val raw = opt(key) ?: return null
    return raw.toString().takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
}

private fun JSONArray?.optDoubleAt(index: Int): Double? {
    if (this == null || index < 0 || index >= length() || isNull(index)) return null
    val raw = opt(index) ?: return null
    val value = when (raw) {
        is Number -> raw.toDouble()
        is String -> raw.toDoubleOrNull()
        else -> null
    }
    return value?.takeIf { !it.isNaN() && !it.isInfinite() }
}
