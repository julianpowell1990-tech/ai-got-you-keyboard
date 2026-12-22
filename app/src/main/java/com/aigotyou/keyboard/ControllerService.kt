package com.aigotyou.keyboard
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
class ControllerService:AccessibilityService(){
 companion object{var instance:ControllerService?=null}
 override fun onServiceConnected(){instance=this}
 override fun onDestroy(){if(instance===this)instance=null;super.onDestroy()}
 override fun onInterrupt(){}
 override fun onAccessibilityEvent(e:AccessibilityEvent?){ScreenState.lastPackage=e?.packageName?.toString()?:"";ScreenState.lastEvent=e?.eventType?:0}
 fun screenText():String{val root=rootInActiveWindow?:return "";val out=StringBuilder();fun walk(n:AccessibilityNodeInfo?,d:Int){if(n==null||d>12||out.length>12000)return;n.text?.let{out.append(it).append('\n')};n.contentDescription?.let{out.append('[').append(it).append("]\n")};for(i in 0 until n.childCount)walk(n.getChild(i),d+1)};walk(root,0);return out.toString()}
 fun tap(nx:Float,ny:Float):Boolean{val m=resources.displayMetrics;return gesture(Path().apply{moveTo(nx*m.widthPixels,ny*m.heightPixels)},80)}
 fun swipe(x1:Float,y1:Float,x2:Float,y2:Float,ms:Long):Boolean{val m=resources.displayMetrics;return gesture(Path().apply{moveTo(x1*m.widthPixels,y1*m.heightPixels);lineTo(x2*m.widthPixels,y2*m.heightPixels)},ms)}
 private fun gesture(path:Path,ms:Long):Boolean{val g=GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path,0,ms)).build();return dispatchGesture(g,null,null)}
 fun typeFocused(text:String):Boolean{val n=findFocus(AccessibilityNodeInfo.FOCUS_INPUT)?:return false;val b=Bundle();b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,text);return n.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,b)}
 fun execute(c:Command):String{if(!CommandParser.valid(c))return "BLOCK invalid command";return when(c){
  is Command.Tap->"tap="+tap(c.x,c.y);is Command.Swipe->"swipe="+swipe(c.x1,c.y1,c.x2,c.y2,c.ms)
  is Command.Type->"type="+typeFocused(c.text);Command.Back->"back="+performGlobalAction(GLOBAL_ACTION_BACK)
  Command.Home->"home="+performGlobalAction(GLOBAL_ACTION_HOME);Command.Recents->"recents="+performGlobalAction(GLOBAL_ACTION_RECENTS)
  Command.Screenshot->"screenshot="+performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)
  is Command.OpenApp->{val i=packageManager.getLaunchIntentForPackage(c.pkg);if(i==null)"BLOCK app not found" else{i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);"open=true"}}
  is Command.Unknown->"BLOCK unknown: ${c.raw}"}}
}
object ScreenState{var lastPackage="";var lastEvent=0}
