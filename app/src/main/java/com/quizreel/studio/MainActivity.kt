package com.quizreel.studio

import android.app.Activity
import android.os.Bundle
import android.content.ContentValues
import android.provider.MediaStore
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.*
import android.view.View
import android.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

 data class Question(val text:String,val choices:List<String>,val answer:Int,val explanation:String)
class MainActivity: Activity() {
 private lateinit var tts:TextToSpeech
 @Volatile private var ready=false
 private val questions=mutableListOf<Question>()
 private lateinit var status:TextView
 private lateinit var root:LinearLayout
 private lateinit var bank:TextView
 private var busy=false
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState)
  tts=TextToSpeech(this){ready=it==TextToSpeech.SUCCESS}
  val prefs=getSharedPreferences("bank",0)
  runCatching { val a=JSONArray(prefs.getString("questions","[]")); for(i in 0 until a.length()){val o=a.getJSONObject(i);val c=o.getJSONArray("choices");questions.add(Question(o.getString("text"),(0 until c.length()).map{c.getString(it)},o.getInt("answer"),o.getString("explanation")))}}
  root=LinearLayout(this).apply{orientation = LinearLayout.VERTICAL;setPadding(32,48,32,48);setBackgroundColor(Color.rgb(15,23,42))}
  setContentView(ScrollView(this).apply{addView(root)})
  fun label(s:String)=TextView(this).apply{text=s;textSize=18f;setTextColor(Color.WHITE);root.addView(this)}
  fun field(s:String)=EditText(this).apply{hint=s;setTextColor(Color.WHITE);setHintTextColor(Color.LTGRAY);root.addView(this)}
  fun button(s:String,action:()->Unit)=Button(this).apply{text=s;setOnClickListener{action()};root.addView(this)}
  fun spinner(items:List<String>)=Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,items);root.addView(this)}
  fun check(s:String,initial:Boolean)=CheckBox(this).apply{text=s;isChecked=initial;setTextColor(Color.WHITE);root.addView(this)}
  label("QUIZREEL STUDIO");label("Question editor")
  val q=field("Question");val choices=(1..4).map{field("Choice $it")};label("Correct answer");val answer=spinner(listOf("A","B","C","D"));val explanation=field("Explanation (recommended for 60-second videos)")
  bank=label("");refresh()
  button("Save question") { if(busy)return@button; if(q.text.isBlank()||choices.any{it.text.isBlank()}){status.text="Enter question and all choices";return@button};questions.add(Question(q.text.toString(),choices.map{it.text.toString()},answer.selectedItemPosition,explanation.text.toString()));save();refresh();q.text.clear();choices.forEach{it.text.clear()};explanation.text.clear() }
  button("Remove last saved question"){if(!busy&&questions.isNotEmpty()){questions.removeAt(questions.lastIndex);save();refresh()}}
  label("Export settings");val vertical=check("Vertical 9:16",true);val horizontal=check("Horizontal 16:9",true);val square=check("Square 1:1",false)
  val mode=spinner(listOf("All questions in one video","One video per question","Latest question only"));val language=spinner(listOf("English","Tamil","No narration"));val duration=spinner(listOf("60","90","45"));val theme=spinner(listOf("Navy / Gold","Black / White","Purple"));val brand=field("Channel branding").apply{setText("DAILY QUIZ")}
  status=label("Ready")
  button("Generate MP4 videos") { if(busy)return@button; if(questions.isEmpty()){status.text="Save a question first";return@button};val sizes=mutableListOf<Pair<Int,Int>>();if(vertical.isChecked)sizes.add(1080 to 1920);if(horizontal.isChecked)sizes.add(1920 to 1080);if(square.isChecked)sizes.add(1080 to 1080);if(sizes.isEmpty()){status.text="Select an orientation";return@button};val lang=language.selectedItemPosition;if(lang!=2&&!ready){status.text="Text-to-speech not ready";return@button};val groups=when(mode.selectedItemPosition){1->questions.map{listOf(it)};2->listOf(listOf(questions.last()));else->listOf(questions.toList())};val seconds=duration.selectedItem.toString().toInt();val style=theme.selectedItemPosition;val branding=brand.text.toString();busy=true;status.text="Rendering — keep app open";Thread{try{for((index,group) in groups.withIndex()){val scenes=Timeline.create(group,seconds,lang,branding){speech,id->speak(speech,id,lang)};try{for((w,h) in sizes){val file=File(cacheDir,"quiz_${System.currentTimeMillis()}_${w}x$h.mp4");try{Renderer.render(file,w,h,scenes,style,branding){p->runOnUiThread{status.text="Video ${index+1}/${groups.size} • ${w}x$h • $p%"}};publish(file)}finally{file.delete()}}}finally{scenes.forEach{it.audio?.delete()}}};runOnUiThread{status.text="Export complete. Find videos in Movies/QuizReelStudio."}}catch(e:Exception){runOnUiThread{status.text="Export failed: ${e.message}"}}finally{runOnUiThread{busy=false}}}.start() }
 }
 private fun refresh(){bank.text="Saved questions: ${questions.size}\n"+questions.mapIndexed{i,q->"${i+1}. ${q.text}"}.joinToString("\n")}
 private fun save(){val a=JSONArray();questions.forEach{q->a.put(JSONObject().put("text",q.text).put("choices",JSONArray(q.choices)).put("answer",q.answer).put("explanation",q.explanation))};getSharedPreferences("bank",0).edit().putString("questions",a.toString()).apply()}
 private fun speak(text:String,id:String,lang:Int):File { val locale=if(lang==1)Locale("ta","IN") else Locale("en","IN");require(tts.setLanguage(locale)>=0){"Selected voice is unavailable"};tts.setSpeechRate(0.95f);val f=File.createTempFile("voice_",".wav",cacheDir);val latch=CountDownLatch(1);var ok=false;tts.setOnUtteranceProgressListener(object:UtteranceProgressListener(){override fun onStart(s:String?){};override fun onDone(s:String?){if(s==id){ok=true;latch.countDown()}};override fun onError(s:String?){latch.countDown()}});require(tts.synthesizeToFile(text,Bundle(),f,id)==TextToSpeech.SUCCESS && latch.await(90,TimeUnit.SECONDS)&&ok){"Voice synthesis failed"};return f }
 private fun publish(f:File){val uri=contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,ContentValues().apply{put(MediaStore.Video.Media.DISPLAY_NAME,f.name);put(MediaStore.Video.Media.MIME_TYPE,"video/mp4");put(MediaStore.Video.Media.RELATIVE_PATH,"Movies/QuizReelStudio");put(MediaStore.Video.Media.IS_PENDING,1)})?:error("Cannot create output");try{contentResolver.openOutputStream(uri)!!.use{out->f.inputStream().use{it.copyTo(out)}};contentResolver.update(uri,ContentValues().apply{put(MediaStore.Video.Media.IS_PENDING,0)},null,null)}catch(e:Exception){contentResolver.delete(uri,null,null);throw e}}
}
