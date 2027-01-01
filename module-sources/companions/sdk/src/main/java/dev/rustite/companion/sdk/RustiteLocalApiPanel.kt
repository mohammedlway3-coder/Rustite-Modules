package dev.rustite.companion.sdk

import android.content.Context
import android.graphics.Color
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONObject
import java.util.concurrent.Executors

/** Visible examples of companion-to-Rustite Local API requests. */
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
            text = "List installed Rustite components"
            setOnClickListener { runRequest("component.list", JSONObject()) }
        })
        val urlInput = EditText(context).apply {
            hint = "https://example.com"
            isSingleLine = true
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
        }
        addView(urlInput)
        addView(Button(context).apply {
            text = "Open URL in Rustite"
            setOnClickListener {
                val url = urlInput.text.toString().trim()
                if (!url.startsWith("https://") && !url.startsWith("http://")) {
                    status.text = "Enter a valid HTTP or HTTPS URL."
                } else {
                    runRequest("browser.open", JSONObject().put("url", url).put("destination", "tab"))
                }
            }
        })
    }

    private fun runRequest(service: String, params: JSONObject) {
        status.text = "Requesting $service..."
        executor.execute {
            val result = runCatching { RustiteLocalApiClient(status.context).request(service, params) }
                .getOrElse { JSONObject().put("ok", false).put("error", it.message ?: "request_failed") }
            status.post {
                status.text = when (result.optString("error")) {
                    "approval_required" -> "Rustite needs your $service approval. Approve it in Rustite, then retry."
                    else -> if (result.optBoolean("ok")) {
                        if (service == "component.list") {
                            "Connected. Rustite reports ${result.optJSONObject("result")?.optJSONArray("components")?.length() ?: 0} installed components."
                        } else "Rustite accepted the navigation request."
                    } else "Rustite response: ${result.optJSONObject("error")?.optString("code") ?: result.optString("error", "unknown_error")}"
                }
            }
        }
    }
}
