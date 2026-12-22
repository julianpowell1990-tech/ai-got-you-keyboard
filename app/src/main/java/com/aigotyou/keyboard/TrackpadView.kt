package com.aigotyou.keyboard
import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
class TrackpadView(ctx:Context,val cb:(String,Float,Float,Float,Float)->Unit):View(ctx){
 private var sx=0f;private var sy=0f;private var cx=0f;private var cy=0f;private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
 override fun onDraw(c:Canvas){c.drawColor(Color.rgb(20,20,32));paint.color=Color.rgb(124,92,255);paint.style=Paint.Style.STROKE;paint.strokeWidth=3f;c.drawRoundRect(8f,8f,width-8f,height-8f,28f,28f,paint);paint.style=Paint.Style.FILL;c.drawCircle(cx,cy,26f,paint);paint.color=Color.WHITE;paint.textSize=34f;c.drawText("AI trackpad",36f,58f,paint)}
 override fun onTouchEvent(e:MotionEvent):Boolean{when(e.action){MotionEvent.ACTION_DOWN->{sx=e.x;sy=e.y;cx=e.x;cy=e.y}MotionEvent.ACTION_MOVE->{cx=e.x;cy=e.y}MotionEvent.ACTION_UP->{cx=e.x;cy=e.y;val dx=Math.abs(e.x-sx);val dy=Math.abs(e.y-sy);if(dx<24&&dy<24)cb("tap",e.x/width,e.y/height,e.x/width,e.y/height)else cb("swipe",sx/width,sy/height,e.x/width,e.y/height)}};invalidate();return true}
}
