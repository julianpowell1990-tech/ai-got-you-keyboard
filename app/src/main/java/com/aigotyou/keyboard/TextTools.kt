package com.aigotyou.keyboard
object TextTools{
 fun clean(s:String):String{var t=s.trim().replace(Regex("\\s+")," ");t=t.replace(Regex("\\s+([,.!?;:])"),"$1");if(t.isNotEmpty())t=t[0].uppercase()+t.drop(1);if(t.isNotEmpty()&&t.last() !in ".!?")t+=".";return t}
 fun formal(s:String)=clean(s).replace(Regex("(?i)\\bgonna\\b"),"going to").replace(Regex("(?i)\\bwanna\\b"),"want to").replace(Regex("(?i)\\byeah\\b"),"yes")
 fun short(s:String)=clean(s).replace(Regex("(?i)\\b(please|kindly|just|really|very)\\s+"),"")
 fun shout(s:String)=s.uppercase();fun whisper(s:String)=s.lowercase()
 fun bullets(s:String)=s.split(Regex("[\\n;]+")).map{it.trim()}.filter{it.isNotEmpty()}.joinToString("\n"){"• $it"}
 fun numbered(s:String)=s.split(Regex("[\\n;]+")).map{it.trim()}.filter{it.isNotEmpty()}.mapIndexed{i,v->"${i+1}. $v"}.joinToString("\n")
 fun wordCount(s:String)=if(s.isBlank())0 else s.trim().split(Regex("\\s+")).size
}
object MacroEngine{
 val macros=mapOf("sig" to "— Julian P. Powell","aye" to "Aye, I got you.","ty" to "Thank you, I appreciate it.","addr" to "Paris, Illinois")
 fun expand(s:String):String{var out=s;macros.forEach{(k,v)->out=out.replace(Regex("(?i)\\b$k\\b"),v)};return out}
}
