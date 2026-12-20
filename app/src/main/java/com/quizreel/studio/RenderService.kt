package com.quizreel.studio

import android.app.*
import android.content.*
import android.Manifest
import android.os.*
import android.content.pm.PackageManager
import android.provider.MediaStore
import android.speech.tts.*
import org.json.*
import java.io.File
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class RenderService: Service() {
 companion object { @Volatile var running=false; @Volatile var percent=0; @Volatile var message="Ready"; @Volatile var cancelled=false }
 private lateinit var voice:TextToSpeech
 private val initialized=CountDownLatch(1)
 private var voiceReady=false
 private val jobFile get()=File(filesDir,"render-job.json")
 override fun onBind(intent:Intent?) : IBinder?=null
 override fun onCreate(){super.onCreate();voice=TextToSpeech(this){voiceReady=it==TextToSpeech.SUCCESS;initialized.countDown()};getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("render","Video rendering",NotificationManager.IMPORTANCE_LOW))}
 private fun notification():Notification=Notification.Builder(this,"render").setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("QuizReel Studio").setContentText(message).setProgress(100,percent,false).setOngoing(running).setContentIntent(PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE)).build()
 private fun update(p:Int,s:String){percent=p;message=s;if(Build.VERSION.SDK_INT<33||checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED)getSystemService(NotificationManager::class.java).notify(42,notification())}
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int {if(running)return START_STICKY;running=true;cancelled=false;if(Build.VERSION.SDK_INT>=35)startForeground(42,notification(),android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROCESSING) else startForeground(42,notification(),android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);Thread{try{runJob();update(100,"Export complete")}catch(e:Exception){update(percent,"Stopped: ${e.message}. Resume from queue.")}finally{running=false;stopForeground(STOP_FOREGROUND_DETACH);stopSelf()}}.start();return START_STICKY}
 private fun speak(text:String,id:String,lang:Int):File {check(initialized.await(30,TimeUnit.SECONDS)&&voiceReady){"Voice engine unavailable"};check(voice.setLanguage(if(lang==1)Locale("ta","IN") else Locale("en","IN"))>=0);val f=File.createTempFile("voice_",".wav",cacheDir);val latch=CountDownLatch(1);var ok=false;voice.setOnUtteranceProgressListener(object:UtteranceProgressListener(){override fun onStart(id:String?){};override fun onDone(id:String?){ok=true;latch.countDown()};override fun onError(id:String?){latch.countDown()}});check(voice.synthesizeToFile(text,Bundle(),f,id)==TextToSpeech.SUCCESS&&latch.await(90,TimeUnit.SECONDS)&&ok){"Voice synthesis failed"};return f}
 private fun runJob(){val j=JSONObject(jobFile.readText());val outputs=j.getJSONArray("outputs");val dir=File(filesDir,"render-${j.getString("id")}").apply{mkdirs()};val prefs=getSharedPreferences("studio",0);for(i in 0 until outputs.length()){val o=outputs.getJSONObject(i);if(o.optBoolean("done"))continue;val w=o.getInt("w");val h=o.getInt("h");val arr=o.getJSONArray("questions");val qs=(0 until arr.length()).map{val q=arr.getJSONObject(it);val a=q.getJSONArray("choices");Question(q.getString("text"),(0 until a.length()).map{a.getString(it)},q.getInt("answer"),q.getString("explanation"))};val parts=qs.mapIndexed{k,q->check(!cancelled){"Cancelled"};val part=File(dir,"${i}_${k}.mp4");if(!runCatching{Renderer.verify(part,w,h)}.isSuccess){part.delete();val temp=File(dir,"partial.mp4");temp.delete();val scenes=Timeline.create(listOf(q),j.getInt("seconds"),j.getInt("lang"),j.getString("brand")){t,id->speak(t,id,j.getInt("lang"))}.filter{(it.phase!=0||k==0)&&(it.phase!=6||k==qs.lastIndex)}.map{it.copy(index=k+1,count=qs.size)};try{Renderer.render(temp,w,h,scenes,j.getInt("style"),j.getString("brand")){p->check(!cancelled){"Cancelled"};update((i*100+(k*100+p)/qs.size)/outputs.length(),"Question ${k+1}/${qs.size} · output ${i+1}/${outputs.length()}")};check(temp.renameTo(part))}finally{scenes.forEach{it.audio?.delete()}}};part};val final=File(dir,"output_$i.mp4");final.delete();Renderer.join(parts,final);Renderer.verify(final,w,h);val uri=contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,ContentValues().apply{put(MediaStore.Video.Media.DISPLAY_NAME,"Quiz_${j.getString("id")}_$i.mp4");put(MediaStore.Video.Media.MIME_TYPE,"video/mp4");put(MediaStore.Video.Media.RELATIVE_PATH,"Movies/QuizReelStudio");put(MediaStore.Video.Media.IS_PENDING,1)})?:error("Storage unavailable");try{contentResolver.openOutputStream(uri)!!.use{out->final.inputStream().use{it.copyTo(out)}};contentResolver.update(uri,ContentValues().apply{put(MediaStore.Video.Media.IS_PENDING,0)},null,null)}catch(e:Exception){contentResolver.delete(uri,null,null);throw e};val cover=runCatching{SocialDesign.cover(this,qs.first(),w,h,j.getInt("style"),j.getString("brand"),qs.size,"${j.getString("id")}_$i")}.getOrNull();val history=JSONArray(prefs.getString("history","[]"));history.put(JSONObject().put("uri",uri.toString()).put("title",qs.first().text).put("size","${w}x$h").put("caption",SocialDesign.caption(j.optString("subject","default"),qs)).apply{if(cover!=null)put("cover",cover)});check(prefs.edit().putString("history",history.toString()).commit());o.put("done",true);val tmp=File(filesDir,"render-job.tmp");tmp.writeText(j.toString());check(tmp.renameTo(jobFile));parts.forEach{it.delete()};final.delete()};jobFile.delete();dir.deleteRecursively()}
 override fun onDestroy(){voice.shutdown();super.onDestroy()}
}
