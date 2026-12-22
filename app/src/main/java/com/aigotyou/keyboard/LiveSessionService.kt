package com.aigotyou.keyboard
import android.app.*
import android.content.Intent
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.IBinder
import android.util.DisplayMetrics
class LiveSessionService:Service(){
 private var projection:MediaProjection?=null;private var display:VirtualDisplay?=null;private var reader:ImageReader?=null
 override fun onBind(i:Intent?):IBinder?=null
 override fun onStartCommand(i:Intent?,flags:Int,startId:Int):Int{
  val ch=NotificationChannel("live","AI Got You Live",NotificationManager.IMPORTANCE_LOW);getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
  startForeground(1,Notification.Builder(this,"live").setContentTitle("AI Got You Live").setContentText("Screen-share session active").setSmallIcon(android.R.drawable.ic_dialog_info).build())
  val code=i?.getIntExtra("code",0)?:0;val data:Intent?=i?.getParcelableExtra("data")
  if(code!=0&&data!=null){val m=getSystemService(MediaProjectionManager::class.java);projection=m.getMediaProjection(code,data)
   val dm=resources.displayMetrics;reader=ImageReader.newInstance(dm.widthPixels/2,dm.heightPixels/2,android.graphics.PixelFormat.RGBA_8888,2)
   reader?.setOnImageAvailableListener({r->val img=r.acquireLatestImage();ScreenState.lastEvent=img?.width?:0;img?.close()},null)
   display=projection?.createVirtualDisplay("AIGotYou",dm.widthPixels/2,dm.heightPixels/2,dm.densityDpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader?.surface,null,null)}
  return START_STICKY}
 override fun onDestroy(){display?.release();reader?.close();projection?.stop();super.onDestroy()}
}
