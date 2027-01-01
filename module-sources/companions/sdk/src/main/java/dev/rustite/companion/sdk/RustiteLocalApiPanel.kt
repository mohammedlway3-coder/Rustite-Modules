package dev.rustite.companion.sdk

import android.content.Context
import android.graphics.Color
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONObject
import java.util.concurrent.Executors

/** Visible demo panel for a companion-to-Rustite Local API request. */
class RustiteLocalApiPanel(context: Context) {
    private val executor = Executors.newSingleThreadExecutor()
    private val status = TextView(context).apply {
        text = "Rustite connection has not been requested."
        textSize = 13f
        setTextColor(Color.DKGRAY)
        setPadding(0, 8, 0, 8)
    }

    fun create(): View = LinearLayout(status.context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, 12, 0, 12)
        addView(TextView(context).apply { text = "RUSTITE LOCAL API"; textSize = 12f })
        addView(status)
        addView(Button(context).apply {
            text = "Connect to Rustite"
            setOnClickListener {
                isEnabled = false
                status.text = "Requesting component registry..."
                executor.execute {
                    val result = runCatching { RustiteLocalApiClient(context).request("component.list") }
                        .getOrElse { JSONObject().put("ok", false).put("error", it.message ?: "request_failed") }
                    status.post {
                        isEnabled = true
                        status.text = when (result.optString("error")) {
                            "approval_required" -> "Rustite needs your approval. Approve the request in Rustite, then tap Connect again."
                            else -> if (result.optBoolean("ok")) {
                                "Connected. Rustite reports ${result.optJSONArray("components")?.length() ?: 0} registered components."
                            } else "Rustite response: ${result.optString("error", "unknown_error")}"
                        }
                    }
                }
            }
        })
    }
}
