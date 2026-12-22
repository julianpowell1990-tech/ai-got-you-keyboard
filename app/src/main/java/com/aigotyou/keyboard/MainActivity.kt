package com.aigotyou.keyboard
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.*
class MainActivity:Activity(){
 private lateinit var status:TextView;private var voice:VoiceEngine?=null
 override fun onCreate(b:Bundle?){super.onCreate(b)
  val root=ScrollView(this);val col=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(36,36,36,36);setBackgroundColor(Color.rgb(11,11,15))}
  fun title(s:String,size:Float,color:Int)=TextView(this).apply{text=s;textSize=size;setTextColor(color)}
  fun btn(s:String,fn:()->Unit)=Button(this).apply{text=s;textSize=17f;setOnClickListener{fn()}}
  col.addView(title("AI Got You Keyboard",30f,Color.WHITE));col.addView(title("Aye, I got you. Controller + AI keyboard + live voice + clipboard vault.",16f,Color.rgb(190,170,255)))
  status=title("",15f,Color.rgb(170,255,190));col.addView(status)
  col.addView(btn("1. Enable AI Got You Keyboard"){startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))})
  col.addView(btn("2. Switch to AI Got You Keyboard"){getSystemService(InputMethodManager::class.java).showInputMethodPicker()})
  col.addView(btn("3. Enable Controller (Accessibility)"){startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))})
  col.addView(btn("4. Grant microphone"){requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO,Manifest.permission.POST_NOTIFICATIONS),7)})
  col.addView(btn("5. Start screen-share live session"){val m=getSystemService(MediaProjectionManager::class.java);startActivityForResult(m.createScreenCaptureIntent(),42)})
  col.addView(btn("Test controller: read screen"){status.text=ControllerService.instance?.screenText()?.take(2500)?:"BLOCK: controller not enabled yet"})
  col.addView(btn("Test voice-to-voice (interrupt by speaking)"){voice=VoiceEngine(this,{t->status.text="Heard: $t";voice?.speak("Aye, I got you. You said $t")},{s->status.text=s});voice?.start(this)})
  val test=EditText(this).apply{hint="Tap here and type with AI Got You Keyboard";setTextColor(Color.WHITE);setHintTextColor(Color.GRAY);minLines=4};col.addView(test)
  root.addView(col);setContentView(root);refresh()}
 override fun onResume(){super.onResume();if(::status.isInitialized)refresh()}
 private fun refresh(){val ime=Settings.Secure.getString(contentResolver,Settings.Secure.DEFAULT_INPUT_METHOD)?:"";status.text="Keyboard active: ${ime.contains(packageName)}\nController connected: ${ControllerService.instance!=null}\nMic granted: ${checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED}"}
 @Deprecated("projection") override fun onActivityResult(req:Int,res:Int,data:Intent?){super.onActivityResult(req,res,data);if(req==42&&res==RESULT_OK&&data!=null){val i=Intent(this,LiveSessionService::class.java).putExtra("code",res).putExtra("data",data);startForegroundService(i);status.text="Screen-share live session started"}else if(req==42)status.text="Screen-share denied by user"}
 override fun onDestroy(){voice?.destroy();super.onDestroy()}
}
