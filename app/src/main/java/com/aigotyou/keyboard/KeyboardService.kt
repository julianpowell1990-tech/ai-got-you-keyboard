package com.aigotyou.keyboard
import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.*
class KeyboardService:InputMethodService(){
 private lateinit var store:ClipboardStore;private lateinit var status:TextView;private lateinit var panel:LinearLayout
 private var shift=false;private var voice:VoiceEngine?=null
 override fun onCreate(){super.onCreate();store=ClipboardStore(this);voice=VoiceEngine(this,{text->commit(text+" ")},{s->if(::status.isInitialized)status.text=s})}
 override fun onDestroy(){voice?.destroy();super.onDestroy()}
 override fun onCreateInputView():View{
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(Color.rgb(11,11,15));setPadding(12,10,12,12)}
  status=TextView(this).apply{text="AI Got You — aye, I got you";setTextColor(Color.rgb(190,170,255));textSize=13f}
  root.addView(status)
  val tools=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  listOf("🎙 Voice" to {voice?.start(this)},"📋 Clipboard" to {showClipboard()},"💬 Live" to {showLive()},"🖱 Trackpad" to {showTrackpad()},"⌨ Keys" to {showKeys()},"✨ AI Tools" to {showAiTools()}).forEach{(label,fn)->tools.addView(btn(label){fn()},LinearLayout.LayoutParams(0,120,1f))}
  root.addView(tools)
  panel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
  root.addView(panel);showKeys();return root}
 private fun btn(label:String,fn:()->Unit)=Button(this).apply{text=label;textSize=15f;setTextColor(Color.WHITE);setBackgroundColor(Color.rgb(34,34,48));setOnClickListener{fn()}}
 private fun row(keys:String){val r=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL};keys.forEach{ch->r.addView(btn(if(shift)ch.uppercase() else ch.toString()){commit(if(shift)ch.uppercase() else ch.toString());if(shift){shift=false;showKeys()}},LinearLayout.LayoutParams(0,130,1f))};panel.addView(r)}
 private fun showKeys(){panel.removeAllViews();row("1234567890");row("qwertyuiop");row("asdfghjkl");val r=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  r.addView(btn("⇧"){shift=!shift;showKeys()},LinearLayout.LayoutParams(0,130,1.4f));"zxcvbnm".forEach{ch->r.addView(btn(if(shift)ch.uppercase() else ch.toString()){commit(if(shift)ch.uppercase() else ch.toString())},LinearLayout.LayoutParams(0,130,1f))}
  r.addView(btn("⌫"){backspace()},LinearLayout.LayoutParams(0,130,1.4f));panel.addView(r)
  val b=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  b.addView(btn(","){commit(",")},LinearLayout.LayoutParams(0,130,1f));b.addView(btn("SPACE"){commit(" ")},LinearLayout.LayoutParams(0,130,4f));b.addView(btn("."){commit(".")},LinearLayout.LayoutParams(0,130,1f));b.addView(btn("⏎"){commit("\n")},LinearLayout.LayoutParams(0,130,1.4f));panel.addView(b)}
 private fun showClipboard(){panel.removeAllViews();status.text="Clipboard vault — local only, no cloud"
  val folder=EditText(this).apply{hint="Folder";setTextColor(Color.WHITE);setHintTextColor(Color.GRAY)}
  val name=EditText(this).apply{hint="File / doc name";setTextColor(Color.WHITE);setHintTextColor(Color.GRAY)}
  val body=EditText(this).apply{hint="Text to save";setTextColor(Color.WHITE);setHintTextColor(Color.GRAY);minLines=2}
  val actions=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  actions.addView(btn("+Folder"){store.add(folder.text.toString(),"Folder marker","folder","");showClipboard()},LinearLayout.LayoutParams(0,120,1f))
  actions.addView(btn("+File"){store.add(folder.text.toString(),name.text.toString(),"file",body.text.toString());showClipboard()},LinearLayout.LayoutParams(0,120,1f))
  actions.addView(btn("+Doc"){store.add(folder.text.toString(),name.text.toString(),"doc",body.text.toString());showClipboard()},LinearLayout.LayoutParams(0,120,1f))
  actions.addView(btn("Paste system"){val cm=getSystemService(ClipboardManager::class.java);commit(cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()?:"")},LinearLayout.LayoutParams(0,120,1f))
  panel.addView(folder);panel.addView(name);panel.addView(body);panel.addView(actions)
  val scroll=ScrollView(this);val list=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
  store.all().sortedByDescending{it.updated}.forEach{item->val r=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
   r.addView(btn("📁${item.folder}/${item.name} [${item.kind}]"){commit(item.body);val cm=getSystemService(ClipboardManager::class.java);cm.setPrimaryClip(ClipData.newPlainText(item.name,item.body))},LinearLayout.LayoutParams(0,110,4f))
   r.addView(btn("🗑"){store.delete(item.id);showClipboard()},LinearLayout.LayoutParams(0,110,1f));list.addView(r)}
  scroll.addView(list);panel.addView(scroll,LinearLayout.LayoutParams(-1,520))}
 private fun showLive(){panel.removeAllViews();status.text="Live command — tap/scroll/type/navigate, voice interruption on"
  val input=EditText(this).apply{hint="Command: tap 0.5 0.5 | swipe .5 .8 .5 .3 | type hello | back | home | screenshot | open com.pkg";setTextColor(Color.WHITE);setHintTextColor(Color.GRAY)}
  val out=TextView(this).apply{setTextColor(Color.rgb(170,255,190));text="Controller: "+if(ControllerService.instance!=null)"connected" else "NOT enabled — open app setup"}
  val r=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  r.addView(btn("Run"){val c=CommandParser.parse(input.text.toString());out.text=ControllerService.instance?.execute(c)?:"BLOCK controller not enabled"},LinearLayout.LayoutParams(0,120,1f))
  r.addView(btn("Read screen"){out.text=ControllerService.instance?.screenText()?.take(3000)?:"BLOCK controller not enabled"},LinearLayout.LayoutParams(0,120,1f))
  r.addView(btn("🎙 Talk"){voice?.start(this)},LinearLayout.LayoutParams(0,120,1f))
  r.addView(btn("■ Stop voice"){voice?.stopSpeaking()},LinearLayout.LayoutParams(0,120,1f))
  panel.addView(input);panel.addView(r);val sc=ScrollView(this);sc.addView(out);panel.addView(sc,LinearLayout.LayoutParams(-1,520))}
 private fun showTrackpad(){panel.removeAllViews();status.text="Trackpad — drag = swipe on phone screen, tap = tap"
  val pad=TrackpadView(this){kind,x1,y1,x2,y2->val svc=ControllerService.instance;status.text=when(kind){"tap"->svc?.execute(Command.Tap(x1,y1))?:"BLOCK controller not enabled";else->svc?.execute(Command.Swipe(x1,y1,x2,y2))?:"BLOCK controller not enabled"}}
  panel.addView(pad,LinearLayout.LayoutParams(-1,760))}
 private fun showAiTools(){panel.removeAllViews();status.text="AI Tools — clean/formal/short/bullets/macros, local, no key"
  val input=EditText(this).apply{hint="Paste or type text, tap transform, result types into app";setTextColor(Color.WHITE);setHintTextColor(Color.GRAY);minLines=3}
  panel.addView(input)
  val transforms=listOf<Pair<String,(String)->String>>("Clean" to {TextTools.clean(it)},"Formal" to {TextTools.formal(it)},"Short" to {TextTools.short(it)},"Bullets" to {TextTools.bullets(it)},"Numbered" to {TextTools.numbered(it)},"Macros" to {MacroEngine.expand(it)},"UPPER" to {TextTools.shout(it)},"lower" to {TextTools.whisper(it)})
  transforms.chunked(4).forEach{chunk->val r=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL};chunk.forEach{(label,fn)->r.addView(btn(label){commit(fn(input.text.toString()))},LinearLayout.LayoutParams(0,120,1f))};panel.addView(r)}
  panel.addView(btn("Symbols !@# $% ^&* () -_=+ []{} ;:' \" ,.<>/?"){commit("!@#$%^&*()-_=+[]{};:'\",.<>/?")})}
 private fun commit(s:String){currentInputConnection?.commitText(s,1)}
 private fun backspace(){val ic=currentInputConnection?:return;val sel=ic.getSelectedText(0);if(!sel.isNullOrEmpty())ic.commitText("",1)else ic.deleteSurroundingText(1,0)}
 override fun onStartInput(info:EditorInfo?,restarting:Boolean){super.onStartInput(info,restarting);if(::status.isInitialized)status.text="AI Got You • ${info?.packageName?:""}"}
}
