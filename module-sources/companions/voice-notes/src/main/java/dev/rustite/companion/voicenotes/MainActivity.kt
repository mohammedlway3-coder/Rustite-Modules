package dev.rustite.companion.voicenotes
import android.app.Activity
import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.media.MediaPlayer
import android.widget.*
import androidx.core.content.FileProvider
import dev.rustite.companion.sdk.RustiteLocalApiClient
import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executors
class MainActivity:Activity(){
 private var recorder:MediaRecorder?=null;private var player:MediaPlayer?=null;private var file:File?=null;private lateinit var status:TextView
 private val worker=Executors.newSingleThreadExecutor()
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val root=LinearLayout(this).apply{orientation=1;setPadding(22,30,22,22)}
 root.addView(TextView(this).apply{text="Voice Notes";textSize=26f})
 status=TextView(this).apply{text="Recordings stay in this app's private storage.";textSize=16f};root.addView(status)
 root.addView(Button(this).apply{text="Start recording";setOnClickListener{startRecording()}})
 root.addView(Button(this).apply{text="Stop recording";setOnClickListener{stopRecording()}})
 root.addView(Button(this).apply{text="Play latest recording";setOnClickListener{playRecording()}})
 root.addView(Button(this).apply{text="Send latest recording through Rustite";setOnClickListener{shareThroughRustite()}})
 setContentView(root)}
 private fun startRecording(){if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO),7);return};try{stopRecording();val recordingDir=File(filesDir,"voice-notes").apply{mkdirs()};file=File(recordingDir,"voice-note-${System.currentTimeMillis()}.m4a");recorder=MediaRecorder().apply{setAudioSource(MediaRecorder.AudioSource.MIC);setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);setAudioEncoder(MediaRecorder.AudioEncoder.AAC);setOutputFile(file!!.absolutePath);prepare();start()};status.text="Recording..."}catch(e:Exception){status.text="Recording unavailable: ${e.message}";recorder?.release();recorder=null}}
 private fun stopRecording(){try{recorder?.stop();if(file!=null)status.text="Saved: ${file!!.name}"}catch(_:Exception){}finally{recorder?.release();recorder=null}}
 private fun playRecording(){val f=file;if(f==null||!f.exists()){status.text="No recording yet.";return};try{player?.release();player=MediaPlayer().apply{setDataSource(f.absolutePath);prepare();start()};status.text="Playing latest note."}catch(e:Exception){status.text="Playback failed: ${e.message}"}}
 private fun shareThroughRustite(){val f=file;if(f==null||!f.isFile){status.text="Record a note first.";return};val uri=FileProvider.getUriForFile(this,"${packageName}.files",f);status.text="Requesting Rustite permission to share this recording…";worker.execute{val r=runCatching{RustiteLocalApiClient(this).shareUri(uri,"Voice Notes recording")}.getOrElse{JSONObject().put("ok",false).put("error",it.message)};runOnUiThread{status.text=if(r.optBoolean("ok"))"Rustite opened its share sheet for the recording." else "Rustite: ${r.optJSONObject("error")?.optString("code") ?: r.optString("error")}"}}}
 override fun onDestroy(){stopRecording();player?.release();worker.shutdownNow();super.onDestroy()}
}