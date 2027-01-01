package dev.rustite.companion.filepilot
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.*
import dev.rustite.companion.sdk.RustiteLocalApiClient
import org.json.JSONObject
import java.util.concurrent.Executors
class MainActivity:Activity(){
 private var selected:Uri?=null;private lateinit var details:TextView
 private val worker=Executors.newSingleThreadExecutor()
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val root=LinearLayout(this).apply{orientation=1;setPadding(22,30,22,22)}
 root.addView(TextView(this).apply{text="File Pilot";textSize=26f})
 root.addView(Button(this).apply{text="Choose a file";setOnClickListener{startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="*/*";addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)},41)}})
 root.addView(Button(this).apply{text="Share selected file";setOnClickListener{val u=selected;if(u==null)details.text="Choose a file first." else startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type=contentResolver.getType(u)?:"*/*";putExtra(Intent.EXTRA_STREAM,u);addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)},"Share file"))}})
 root.addView(Button(this).apply{text="Send selected file through Rustite";setOnClickListener{shareThroughRustite()}})
 details=TextView(this).apply{text="Choose a file, or receive one from another companion through Android's share sheet.";textSize=16f};root.addView(details);setContentView(root);handleIncomingShare(intent)}
 private fun handleIncomingShare(source:Intent?){if(source?.action!=Intent.ACTION_SEND)return;val uri=if(android.os.Build.VERSION.SDK_INT>=33)source.getParcelableExtra(Intent.EXTRA_STREAM,Uri::class.java) else @Suppress("DEPRECATION") source.getParcelableExtra<Uri>(Intent.EXTRA_STREAM);if(uri!=null){selected=uri;val name=contentResolver.query(uri,null,null,null,null)?.use{cursor->if(cursor.moveToFirst()){val i=cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(i>=0)cursor.getString(i)else "Shared file"}else "Shared file"}?:"Shared file";details.text="RECEIVED FROM ANOTHER APP\n$name\nType: ${contentResolver.getType(uri)?:"unknown"}\n\nYou can inspect or share this file onward."}else details.text="A share request arrived without a readable file URI."}
 private fun shareThroughRustite(){val u=selected;if(u==null){details.text="Choose or receive a file first.";return};details.text="Requesting Rustite file-sharing permission…";worker.execute{val r=runCatching{RustiteLocalApiClient(this).shareUri(u,"File Pilot")}.getOrElse{JSONObject().put("ok",false).put("error",it.message)};runOnUiThread{details.text=if(r.optBoolean("ok"))"Rustite opened its share sheet for the selected file." else "Rustite: ${r.optJSONObject("error")?.optString("code") ?: r.optString("error")}"}}}
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode==41&&resultCode==RESULT_OK){val u=data?.data?:return;selected=u;val name=contentResolver.query(u,null,null,null,null)?.use{c->if(c.moveToFirst()){val i=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(i>=0)c.getString(i)else "Selected file"}else "Selected file"}?:"Selected file";details.text="Selected: $name\nType: ${contentResolver.getType(u)?:"unknown"}\n\nYou can share it normally or send it through Rustite."}}
 override fun onDestroy(){worker.shutdownNow();super.onDestroy()}
}