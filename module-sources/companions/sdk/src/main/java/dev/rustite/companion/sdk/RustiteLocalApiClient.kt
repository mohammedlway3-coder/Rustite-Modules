package dev.rustite.companion.sdk

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.os.Build
import android.os.Parcel
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** Rustite Local API Binder client. Invoke from a worker thread; retry after approval_required. */
class RustiteLocalApiClient(private val context: Context) {
    companion object {
        private val COMPONENT_IDS = mapOf(
            "dev.rustite.companion.deviceobservatory" to "dev.rustite.modules.device-observatory",
            "dev.rustite.companion.qrstudio" to "dev.rustite.modules.qr-studio",
            "dev.rustite.companion.filepilot" to "dev.rustite.modules.file-pilot",
            "dev.rustite.companion.voicenotes" to "dev.rustite.modules.voice-notes",
            "dev.rustite.companion.networkobservatory" to "dev.rustite.modules.network-observatory"
        )
    }
    fun shareUri(uri: android.net.Uri, title: String = "Share from companion"): JSONObject {
        context.grantUriPermission("dev.rustite.browser", uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        return request("file.share", JSONObject().put("contentUri", uri.toString()).put("title", title))
    }

    fun request(service: String, params: JSONObject = JSONObject()): JSONObject {
        require(service in setOf("component.list", "browser.open", "file.share", "device.info.read", "network.status.read", "clipboard.write")) { "Unsupported Local API service" }
        val latch = CountDownLatch(1)
        val remote = AtomicReference<IBinder?>()
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                remote.set(binder)
                latch.countDown()
            }
            override fun onServiceDisconnected(name: ComponentName?) { remote.set(null) }
        }
        val intent = Intent("dev.rustite.action.LOCAL_API").setPackage("dev.rustite.browser")
        val bindFlags = Context.BIND_AUTO_CREATE or
            (if (Build.VERSION.SDK_INT >= 34) Context.BIND_ALLOW_ACTIVITY_STARTS else 0)
        if (!context.bindService(intent, connection, bindFlags))
            return JSONObject().put("ok", false).put("error", "rustite_unavailable")
        try {
            if (!latch.await(5, TimeUnit.SECONDS))
                return JSONObject().put("ok", false).put("error", "bind_timeout")
            val componentId = COMPONENT_IDS[context.packageName]
                ?: return JSONObject().put("ok", false).put("error", "unknown_companion_package")
            val payload = JSONObject().put("protocol", "rustite.local.v1")
                .put("requestId", UUID.randomUUID().toString())
                .put("service", service).put("params", params)
            RustiteCompanionProof.attach(context, payload, componentId)
            val data = Parcel.obtain()
            val reply = Parcel.obtain()
            try {
                data.writeInterfaceToken("dev.rustite.localapi.companion")
                data.writeString(payload.toString())
                val binder = remote.get()
                    ?: return JSONObject().put("ok", false).put("error", "service_disconnected")
                if (!binder.transact(IBinder.FIRST_CALL_TRANSACTION + 41, data, reply, 0))
                    return JSONObject().put("ok", false).put("error", "transaction_rejected")
                reply.readException()
                return JSONObject(reply.readString().orEmpty())
            } finally {
                data.recycle()
                reply.recycle()
            }
        } finally {
            context.unbindService(connection)
        }
    }
}
