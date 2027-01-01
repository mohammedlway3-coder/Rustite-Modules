package dev.rustite.companion.networkobservatory
import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.*
class MainActivity:Activity(){
 private lateinit var info:TextView
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val root=LinearLayout(this).apply{orientation=1;setPadding(22,30,22,22)}
 root.addView(TextView(this).apply{text="Network Observatory";textSize=26f});
 root.addView(dev.rustite.companion.sdk.RustiteLocalApiPanel(this).create())
 info=TextView(this).apply{textSize=16f};root.addView(info,LinearLayout.LayoutParams(-1,0,1f))
 root.addView(Button(this).apply{text="Refresh network snapshot";setOnClickListener{refresh()}});setContentView(root);refresh()}
 private fun refresh(){val cm=getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager;val caps=cm.activeNetwork?.let{cm.getNetworkCapabilities(it)};info.text="Connected: ${caps!=null}\nWi-Fi: ${caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)==true}\nCellular: ${caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)==true}\nEthernet: ${caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)==true}\nInternet capability: ${caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)==true}\nValidated internet: ${caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)==true}\nMetered: ${cm.isActiveNetworkMetered}\n\nRead-only snapshot. No traffic is captured."}
}