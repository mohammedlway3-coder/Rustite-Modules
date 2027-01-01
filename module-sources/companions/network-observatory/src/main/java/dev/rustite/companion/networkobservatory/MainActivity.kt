package dev.rustite.companion.networkobservatory
import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.*
import dev.rustite.companion.sdk.RustiteLocalApiClient
import org.json.JSONObject
import java.util.concurrent.Executors
class MainActivity:Activity(){
 private lateinit var info:TextView
 private val worker=Executors.newSingleThreadExecutor()
 private var localSnapshot=""
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val root=LinearLayout(this).apply{orientation=1;setPadding(22,30,22,22)}
 root.addView(TextView(this).apply{text="Network Observatory";textSize=26f})
 info=TextView(this).apply{textSize=16f};root.addView(info,LinearLayout.LayoutParams(-1,0,1f))
 root.addView(Button(this).apply{text="Refresh companion network";setOnClickListener{refresh()}})
 root.addView(Button(this).apply{text="Compare Rustite network";setOnClickListener{compareRustite()}})
 setContentView(root);refresh()}
 private fun refresh(){val cm=getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager;val caps=cm.activeNetwork?.let{cm.getNetworkCapabilities(it)};localSnapshot="Connected: ${caps!=null}\nWi-Fi: ${caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)==true}\nCellular: ${caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)==true}\nEthernet: ${caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)==true}\nInternet capability: ${caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)==true}\nValidated internet: ${caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)==true}\nMetered: ${cm.isActiveNetworkMetered}";info.text="THIS COMPANION\n$localSnapshot\n\nTap Compare to query Rustite's host snapshot."}
 private fun compareRustite(){info.text="Requesting Rustite network snapshot…";worker.execute{val r=runCatching{RustiteLocalApiClient(this).request("network.status.read")}.getOrElse{JSONObject().put("ok",false).put("error",it.message)};runOnUiThread{val n=r.optJSONObject("result");info.text=if(r.optBoolean("ok"))"THIS COMPANION\n$localSnapshot\n\nRUSTITE HOST NETWORK\nConnected: ${n?.optBoolean("connected")}\nWi-Fi: ${n?.optBoolean("wifi")}\nCellular: ${n?.optBoolean("cellular")}\nEthernet: ${n?.optBoolean("ethernet")}\nValidated internet: ${n?.optBoolean("validatedInternet")}\nMetered: ${n?.optBoolean("metered")}" else "Rustite: ${r.optJSONObject("error")?.optString("code") ?: r.optString("error")}"}}}
 override fun onDestroy(){worker.shutdownNow();super.onDestroy()}
}