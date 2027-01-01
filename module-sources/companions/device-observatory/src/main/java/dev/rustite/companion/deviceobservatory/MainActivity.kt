package dev.rustite.companion.deviceobservatory
import android.app.Activity
import android.os.Bundle
import android.os.BatteryManager
import android.content.Context
import android.widget.*
import org.json.JSONObject
import dev.rustite.companion.sdk.RustiteLocalApiClient
import java.util.concurrent.Executors
class MainActivity:Activity(){
 private lateinit var info:TextView
 private val worker=Executors.newSingleThreadExecutor()
 private var localSnapshot=""
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val root=LinearLayout(this).apply{orientation=1;setPadding(24,32,24,24)}
 root.addView(TextView(this).apply{text="Device Observatory";textSize=26f})
 info=TextView(this).apply{textSize=16f};root.addView(info,LinearLayout.LayoutParams(-1,0,1f))
 root.addView(Button(this).apply{text="Refresh this device";setOnClickListener{refresh()}})
 root.addView(Button(this).apply{text="Compare with Rustite host";setOnClickListener{compareWithRustite()}})
 setContentView(root);refresh()}
 private fun refresh(){val bm=getSystemService(Context.BATTERY_SERVICE) as BatteryManager;val pct=bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);val am=getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager;val mem=android.app.ActivityManager.MemoryInfo();am.getMemoryInfo(mem)
 localSnapshot="Manufacturer: ${android.os.Build.MANUFACTURER}\nModel: ${android.os.Build.MODEL}\nAndroid: ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})\nBattery: ${if(pct>=0)"$pct%" else "Unavailable"}\nAvailable memory: ${mem.availMem/1024/1024} MB\nLow-memory state: ${mem.lowMemory}"
 info.text="THIS COMPANION\n$localSnapshot\n\nTap Compare to request the host snapshot from Rustite."}
 private fun compareWithRustite(){info.text="Requesting Rustite host device snapshot…";worker.execute{val r=runCatching{RustiteLocalApiClient(this).request("device.info.read")}.getOrElse{JSONObject().put("ok",false).put("error",it.message)};runOnUiThread{val host=r.optJSONObject("result");info.text=if(r.optBoolean("ok"))"THIS COMPANION\n$localSnapshot\n\nRUSTITE HOST\nManufacturer: ${host?.optString("manufacturer")}\nModel: ${host?.optString("model")}\nAndroid: ${host?.optString("androidRelease")} (API ${host?.optInt("sdkInt")})" else "Rustite request failed: ${r.optJSONObject("error")?.optString("code") ?: r.optString("error")}"}}}
 override fun onDestroy(){worker.shutdownNow();super.onDestroy()}
}