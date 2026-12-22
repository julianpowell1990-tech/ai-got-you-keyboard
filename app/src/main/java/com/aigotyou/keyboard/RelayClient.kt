package com.aigotyou.keyboard
import okhttp3.*
import java.util.concurrent.TimeUnit
class RelayClient(val onCommand:(String)->String,val onState:(String)->Unit){
 private var ws:WebSocket?=null;private val client=OkHttpClient.Builder().pingInterval(20,TimeUnit.SECONDS).build()
 fun connect(url:String,token:String){
  if(!url.startsWith("wss://")){onState("BLOCK relay must be wss://");return}
  val req=Request.Builder().url(url).header("Authorization","Bearer $token").build()
  ws=client.newWebSocket(req,object:WebSocketListener(){
   override fun onOpen(w:WebSocket,r:Response){onState("relay connected");w.send("{\"type\":\"hello\",\"device\":\"ai-got-you-keyboard\"}")}
   override fun onMessage(w:WebSocket,text:String){val result=onCommand(text);w.send("{\"type\":\"result\",\"result\":\""+result.replace("\"","'")+"\"}")}
   override fun onFailure(w:WebSocket,t:Throwable,r:Response?){onState("relay failure: ${t.message}")}
   override fun onClosed(w:WebSocket,code:Int,reason:String){onState("relay closed $code")}
  })}
 fun sendScreen(text:String){ws?.send("{\"type\":\"screen\",\"text\":\""+text.take(8000).replace("\\","\\\\").replace("\"","'").replace("\n","\\n")+"\"}")}
 fun close(){ws?.close(1000,"user stop")}
}
