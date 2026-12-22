package com.aigotyou.keyboard
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID
data class ClipItem(val id:String,val folder:String,val name:String,val kind:String,val body:String,val updated:Long)
class ClipboardStore(ctx:Context){
 private val file=File(ctx.filesDir,"clipboard_vault.json")
 @Synchronized fun all():List<ClipItem>{ if(!file.exists())return emptyList(); return try{val a=JSONArray(file.readText());List(a.length()){i->val o=a.getJSONObject(i);ClipItem(o.getString("id"),o.getString("folder"),o.getString("name"),o.getString("kind"),o.getString("body"),o.getLong("updated"))}}catch(e:Exception){emptyList()} }
 @Synchronized fun folders():List<String> =(listOf("Inbox")+all().map{it.folder}).distinct().sorted()
 @Synchronized fun add(folder:String,name:String,kind:String,body:String):ClipItem{val item=ClipItem(UUID.randomUUID().toString(),folder.ifBlank{"Inbox"},name.ifBlank{"Untitled"},kind,body,System.currentTimeMillis());save(all()+item);return item}
 @Synchronized fun delete(id:String){save(all().filter{it.id!=id})}
 @Synchronized fun search(q:String)=all().filter{it.name.contains(q,true)||it.body.contains(q,true)||it.folder.contains(q,true)}
 private fun save(items:List<ClipItem>){val a=JSONArray();items.forEach{a.put(JSONObject().put("id",it.id).put("folder",it.folder).put("name",it.name).put("kind",it.kind).put("body",it.body).put("updated",it.updated))};val tmp=File(file.parent,"clipboard_vault.tmp");tmp.writeText(a.toString());tmp.renameTo(file)}
}
