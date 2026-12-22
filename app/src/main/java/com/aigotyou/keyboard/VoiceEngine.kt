package com.aigotyou.keyboard
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.util.Locale
class VoiceEngine(ctx:Context,val onText:(String)->Unit,val onState:(String)->Unit){
 private var sr:SpeechRecognizer?=null;private var tts:TextToSpeech?=null;@Volatile var listening=false;@Volatile var speaking=false
 init{tts=TextToSpeech(ctx){if(it==TextToSpeech.SUCCESS)tts?.language=Locale.US}}
 fun start(ctx:Context){stopSpeaking();if(!SpeechRecognizer.isRecognitionAvailable(ctx)){onState("speech recognition unavailable");return}
  sr?.destroy();sr=SpeechRecognizer.createSpeechRecognizer(ctx).apply{setRecognitionListener(object:RecognitionListener{
   override fun onReadyForSpeech(p:Bundle?){listening=true;onState("listening")}
   override fun onBeginningOfSpeech(){stopSpeaking()} // barge-in interruption
   override fun onRmsChanged(v:Float){} override fun onBufferReceived(b:ByteArray?){}
   override fun onEndOfSpeech(){listening=false;onState("processing")}
   override fun onError(e:Int){listening=false;onState("speech error $e")}
   override fun onResults(b:Bundle?){b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.let(onText)}
   override fun onPartialResults(b:Bundle?){b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.let{onState("hearing: $it")}}
   override fun onEvent(t:Int,p:Bundle?){}})}
  sr?.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true))}
 fun speak(text:String){speaking=true;tts?.speak(text,TextToSpeech.QUEUE_FLUSH,null,"aigotyou")}
 fun stopSpeaking(){tts?.stop();speaking=false}
 fun destroy(){sr?.destroy();tts?.shutdown()}
}
