package dev.rustite.companion.filepilot
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.*
class MainActivity:Activity(){
 private var selected:Uri?=null;private lateinit var details:TextView
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val root=LinearLayout(this).apply{orientation=1;setPadding(22,30,22,22)}
 root.addView(TextView(this).apply{text="File Pilot";textSize=26f})
 root.addView(dev.rustite.companion.sdk.RustiteLocalApiPanel(this).create())
 root.addView(Button(this).apply{text="Choose a file";setOnClickListener{startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="*/*"},41)}})
 root.addView(Button(this).apply{text="Share selected file";setOnClickListener{val u=selected;if(u==null)details.text="Choose a file first." else startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type=contentResolver.getType(u)?:"*/*";putExtra(Intent.EXTRA_STREAM,u);addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)},"Share file"))}})
 details=TextView(this).apply{text="No file selected. Files are accessed only through Android's system picker.";textSize=16f};root.addView(details);setContentView(root)}
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode==41&&resultCode==RESULT_OK){val u=data?.data?:return;selected=u;val name=contentResolver.query(u,null,null,null,null)?.use{c->if(c.moveToFirst()){val i=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(i>=0)c.getString(i)else "Selected file"}else "Selected file"}?:"Selected file";details.text="Selected: $name\nType: ${contentResolver.getType(u)?:"unknown"}\nURI: $u\n\nNo other folders are scanned."}}
}