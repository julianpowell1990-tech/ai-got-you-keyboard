package com.aigotyou.keyboard
sealed class Command{data class Tap(val x:Float,val y:Float):Command();data class Swipe(val x1:Float,val y1:Float,val x2:Float,val y2:Float,val ms:Long=350):Command();data class Type(val text:String):Command();object Back:Command();object Home:Command();object Recents:Command();object Screenshot:Command();data class OpenApp(val pkg:String):Command();data class Unknown(val raw:String):Command()}
object CommandParser{
 fun parse(raw:String):Command{val s=raw.trim();val p=s.split(Regex("\\s+"))
  return when(p.firstOrNull()?.lowercase()){
   "tap","click"->if(p.size>=3)Command.Tap(p[1].toFloatOrNull()?:-1f,p[2].toFloatOrNull()?:-1f)else Command.Unknown(raw)
   "swipe","scroll"->if(p.size>=5)Command.Swipe(p[1].toFloat(),p[2].toFloat(),p[3].toFloat(),p[4].toFloat())else Command.Unknown(raw)
   "type"->Command.Type(s.removePrefix(p[0]).trim())
   "back"->Command.Back;"home"->Command.Home;"recents"->Command.Recents;"screenshot"->Command.Screenshot
   "open"->if(p.size>=2)Command.OpenApp(p[1])else Command.Unknown(raw)
   else->Command.Unknown(raw)}}
 fun valid(c:Command):Boolean=when(c){is Command.Tap->c.x in 0f..1f&&c.y in 0f..1f;is Command.Swipe->listOf(c.x1,c.y1,c.x2,c.y2).all{it in 0f..1f};is Command.Type->c.text.isNotEmpty();is Command.OpenApp->c.pkg.matches(Regex("[a-zA-Z0-9_.]+"));else->true}
}
