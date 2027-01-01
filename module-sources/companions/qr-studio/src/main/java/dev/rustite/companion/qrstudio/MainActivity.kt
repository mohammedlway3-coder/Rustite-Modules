package dev.rustite.companion.qrstudio
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.widget.*
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.integration.android.IntentIntegrator
class MainActivity:Activity(){
 private lateinit var input:EditText;private lateinit var image:ImageView;private lateinit var status:TextView
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val root=LinearLayout(this).apply{orientation=1;setPadding(20,28,20,20)}
 root.addView(TextView(this).apply{text="QR Studio";textSize=26f});
 root.addView(dev.rustite.companion.sdk.RustiteLocalApiPanel(this).create())
 input=EditText(this).apply{hint="Text or URL to encode"};root.addView(input)
 root.addView(Button(this).apply{text="Generate QR";setOnClickListener{generate()}})
 root.addView(Button(this).apply{text="Scan with camera";setOnClickListener{IntentIntegrator(this@MainActivity).setDesiredBarcodeFormats(IntentIntegrator.QR_CODE).setPrompt("Scan a QR code").setBeepEnabled(false).initiateScan()}})
 image=ImageView(this);root.addView(image,LinearLayout.LayoutParams(-1,0,1f));status=TextView(this);root.addView(status);setContentView(root)}
 private fun generate(){val text=input.text.toString();if(text.isBlank()){status.text="Enter text first.";return};try{val m=MultiFormatWriter().encode(text,BarcodeFormat.QR_CODE,720,720);val b=Bitmap.createBitmap(720,720,Bitmap.Config.ARGB_8888);for(y in 0 until 720)for(x in 0 until 720)b.setPixel(x,y,if(m[x,y])Color.BLACK else Color.WHITE);image.setImageBitmap(b);status.text="Generated locally."}catch(e:Exception){status.text="QR error: ${e.message}"}}
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){val r=IntentIntegrator.parseActivityResult(requestCode,resultCode,data);if(r!=null){if(r.contents!=null){input.setText(r.contents);status.text="Scanned text ready."}else status.text="Scan cancelled."}else super.onActivityResult(requestCode,resultCode,data)}
}