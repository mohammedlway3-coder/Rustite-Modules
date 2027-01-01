package dev.rustite.companion.deviceobservatory
import android.app.Activity
import android.os.Bundle
import android.os.BatteryManager
import android.content.Context
import android.widget.*
class MainActivity:Activity(){
 private lateinit var info:TextView
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val root=LinearLayout(this).apply{orientation=1;setPadding(24,32,24,24)}
 root.addView(TextView(this).apply{text="Device Observatory";textSize=26f})
 root.addView(dev.rustite.companion.sdk.RustiteLocalApiPanel(this).create())
 info=TextView(this).apply{textSize=16f};root.addView(info,LinearLayout.LayoutParams(-1,0,1f))
 root.addView(Button(this).apply{text="Refresh device snapshot";setOnClickListener{refresh()}})
 setContentView(root);refresh()}
 private fun refresh(){val bm=getSystemService(Context.BATTERY_SERVICE) as BatteryManager;val pct=bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);val am=getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager;val mem=android.app.ActivityManager.MemoryInfo();am.getMemoryInfo(mem)
 info.text="Manufacturer: ${android.os.Build.MANUFACTURER}\nModel: ${android.os.Build.MODEL}\nAndroid: ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})\nBattery: ${if(pct>=0)"$pct%" else "Unavailable"}\nAvailable memory: ${mem.availMem/1024/1024} MB\nLow-memory state: ${mem.lowMemory}\n\nRead-only snapshot. No settings are changed."}
}