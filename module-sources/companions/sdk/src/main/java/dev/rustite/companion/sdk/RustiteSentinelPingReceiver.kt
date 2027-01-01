package dev.rustite.companion.sdk

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONObject

/**
 * Minimal, read-only Sentinel liveness response. Rustite sends an explicit,
 * permission-protected ordered broadcast to this installed package.
 */
class RustiteSentinelPingReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_PING) return
        val nonce = intent.getStringExtra(EXTRA_NONCE).orEmpty()
        val expectedPackage = intent.getStringExtra(EXTRA_PACKAGE).orEmpty()
        if (nonce.length !in 24..128 || expectedPackage != context.packageName) return

        val componentId = COMPONENTS[context.packageName] ?: return
        val response = JSONObject()
            .put("protocol", "rustite.sentinel.ping.v1")
            .put("nonce", nonce)
            .put("package", context.packageName)
            .put("componentId", componentId)
            .put("versionCode", try {
                val info = if (Build.VERSION.SDK_INT >= 33) {
                    context.packageManager.getPackageInfo(context.packageName,
                        android.content.pm.PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    context.packageManager.getPackageInfo(context.packageName, 0)
                }
                if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else {
                    @Suppress("DEPRECATION")
                    info.versionCode.toLong()
                }
            } catch (_: Exception) { -1L })
            .put("respondedAt", System.currentTimeMillis())

        setResultCode(RESULT_OK)
        setResultData(response.toString())
    }

    companion object {
        const val ACTION_PING = "dev.rustite.action.SENTINEL_MODULE_PING"
        const val EXTRA_NONCE = "dev.rustite.extra.SENTINEL_NONCE"
        const val EXTRA_PACKAGE = "dev.rustite.extra.SENTINEL_EXPECTED_PACKAGE"
        const val RESULT_OK = 731
        private val COMPONENTS = mapOf(
            "dev.rustite.companion.deviceobservatory" to "dev.rustite.modules.device-observatory",
            "dev.rustite.companion.qrstudio" to "dev.rustite.modules.qr-studio",
            "dev.rustite.companion.filepilot" to "dev.rustite.modules.file-pilot",
            "dev.rustite.companion.voicenotes" to "dev.rustite.modules.voice-notes",
            "dev.rustite.companion.networkobservatory" to "dev.rustite.modules.network-observatory"
        )
    }
}
