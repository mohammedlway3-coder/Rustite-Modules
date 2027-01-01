package dev.rustite.companion.voicenotes
import android.app.Activity
import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.media.MediaPlayer
import android.widget.*
import java.io.File
class MainActivity:Activity(){
 private var recorder:MediaRecorder?=null;private var player:MediaPlayer?=null;private var file:File?=null;private lateinit var status:TextView
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val root=LinearLayout(this).apply{orientation=1;setPadding(22,30,22,22)}
 root.addView(TextView(this).apply{text="Voice Notes";textSize=26f});
 root.addView(dev.rustite.companion.sdk.RustiteLocalApiPanel(this).create())
 status=TextView(this).apply{text="Recordings stay in this app's private storage.";textSize=16f};root.addView(status)
 root.addView(Button(this).apply{text="Start recording";setOnClickListener{startRecording()}})
 root.addView(Button(this).apply{text="Stop recording";setOnClickListener{stopRecording()}})
 root.addView(Button(this).apply{text="Play latest recording";setOnClickListener{playRecording()}})
 setContentView(root)}
 private fun startRecording(){if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO),7);return};try{stopRecording();file=File(filesDir,"voice-note-${System.currentTimeMillis()}.m4a");recorder=MediaRecorder().apply{setAudioSource(MediaRecorder.AudioSource.MIC);setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);setAudioEncoder(MediaRecorder.AudioEncoder.AAC);setOutputFile(file!!.absolutePath);prepare();start()};status.text="Recording..."}catch(e:Exception){status.text="Recording unavailable: ${e.message}";recorder?.release();recorder=null}}
 private fun stopRecording(){try{recorder?.stop();if(file!=null)status.text="Saved: ${file!!.name}"}catch(_:Exception){}finally{recorder?.release();recorder=null}}
 private fun playRecording(){val f=file;if(f==null||!f.exists()){status.text="No recording yet.";return};try{player?.release();player=MediaPlayer().apply{setDataSource(f.absolutePath);prepare();start()};status.text="Playing latest note."}catch(e:Exception){status.text="Playback failed: ${e.message}"}}
 override fun onDestroy(){stopRecording();player?.release();super.onDestroy()}
}