package dev.rustite.companion.qrstudio
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.widget.*
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.integration.android.IntentIntegrator
import dev.rustite.companion.sdk.RustiteLocalApiClient
import org.json.JSONObject
import java.util.concurrent.Executors
class MainActivity:Activity(){
 private lateinit var input:EditText;private lateinit var image:ImageView;private lateinit var status:TextView
 private val worker=Executors.newSingleThreadExecutor()
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val root=LinearLayout(this).apply{orientation=1;setPadding(20,28,20,20)}
 root.addView(TextView(this).apply{text="QR Studio";textSize=26f})
 input=EditText(this).apply{hint="Text or URL to encode"};root.addView(input)
 root.addView(Button(this).apply{text="Generate QR";setOnClickListener{generate()}})
 root.addView(Button(this).apply{text="Scan with camera";setOnClickListener{IntentIntegrator(this@MainActivity).setDesiredBarcodeFormats(IntentIntegrator.QR_CODE).setPrompt("Scan a QR code").setBeepEnabled(false).initiateScan()}})
 root.addView(Button(this).apply{text="Open scanned website in Rustite";setOnClickListener{openScannedUrl()}})
 image=ImageView(this);root.addView(image,LinearLayout.LayoutParams(-1,0,1f));status=TextView(this);root.addView(status);setContentView(root)}
 private fun generate(){val text=input.text.toString();if(text.isBlank()){status.text="Enter text first.";return};try{val m=MultiFormatWriter().encode(text,BarcodeFormat.QR_CODE,720,720);val b=Bitmap.createBitmap(720,720,Bitmap.Config.ARGB_8888);for(y in 0 until 720)for(x in 0 until 720)b.setPixel(x,y,if(m[x,y])Color.BLACK else Color.WHITE);image.setImageBitmap(b);status.text="Generated locally."}catch(e:Exception){status.text="QR error: ${e.message}"}}
 private fun openScannedUrl(){val value=input.text.toString().trim();val uri=runCatching{Uri.parse(value)}.getOrNull();if(uri==null||uri.scheme !in listOf("http","https")||uri.host.isNullOrBlank()||!uri.userInfo.isNullOrBlank()){status.text="Scan or enter a valid website URL first.";return};status.text="Asking Rustite to open the scanned link…";worker.execute{val r=runCatching{RustiteLocalApiClient(this).request("browser.open",JSONObject().put("url",uri.toString()).put("destination","tab"))}.getOrElse{JSONObject().put("ok",false).put("error",it.message)};runOnUiThread{status.text=if(r.optBoolean("ok"))"Rustite opened the scanned link in a browser tab." else "Rustite: ${r.optJSONObject("error")?.optString("code") ?: r.optString("error")}"}}}
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){val r=IntentIntegrator.parseActivityResult(requestCode,resultCode,data);if(r!=null){if(r.contents!=null){input.setText(r.contents);status.text="Scanned. Check the content, then open it in Rustite if it is a website."}else status.text="Scan cancelled."}else super.onActivityResult(requestCode,resultCode,data)}
 override fun onDestroy(){worker.shutdownNow();super.onDestroy()}
}