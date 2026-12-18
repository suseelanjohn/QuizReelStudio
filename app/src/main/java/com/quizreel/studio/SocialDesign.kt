package com.quizreel.studio
import android.graphics.*
import android.content.*
import android.provider.MediaStore
object SocialDesign {
 val names=listOf("Royal Judiciary","Midnight Minimal","Purple Studio","Ocean","Forest","Editorial","Neon Challenge","Crimson Quiz","Exam Master","Sunset Pop","Academic Notes","Electric Blue")
 val backgrounds=listOf(0xff101827,0xff080808,0xff24163d,0xff082f49,0xff052e16,0xff34303b,0xff190d35,0xff350e1a,0xff12352e,0xff48251d,0xff30291e,0xff101f52).map{it.toInt()}
 val accents=listOf(0xffeabf73,0xffffffff,0xffc4b5fd,0xff38bdf8,0xff86efac,0xfff1f5f9,0xffe879f9,0xfffb7185,0xffbef264,0xfffdba74,0xfffcd9a0,0xff67e8f9).map{it.toInt()}
 fun caption(subject:String,qs:List<Question>):String {val words=subject.split(Regex("[^\\p{L}\\p{N}]+")).filter{it.isNotBlank()&&it!="default"};val topic=words.joinToString(""){it.replaceFirstChar{c->c.uppercase()}};return "${if(subject=="default")"Daily Quiz" else subject} | ${qs.size} MCQ${if(qs.size==1)"" else "s"}\n${qs.first().text}\nTest your knowledge and share with a friend.\n"+listOf("#DailyQuiz","#MCQ","#FreeEducation","#StudyWithMe","#ExamPreparation",if(topic.isNotEmpty())"#$topic" else "#QuizTime").distinct().joinToString(" ")}
 fun cover(context:Context,q:Question,w:Int,h:Int,style:Int,brand:String,count:Int,id:String):String {val b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);try{Renderer.draw(Canvas(b),w,h,Scene(q,3,10.0,null,1,count),0.0,style,brand);val uri=context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,ContentValues().apply{put(MediaStore.Images.Media.DISPLAY_NAME,"Quiz_${id}_cover.png");put(MediaStore.Images.Media.MIME_TYPE,"image/png");put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/QuizReelStudio");put(MediaStore.Images.Media.IS_PENDING,1)})?:error("Cover storage unavailable");try{context.contentResolver.openOutputStream(uri)!!.use{check(b.compress(Bitmap.CompressFormat.PNG,100,it))};context.contentResolver.update(uri,ContentValues().apply{put(MediaStore.Images.Media.IS_PENDING,0)},null,null);return uri.toString()}catch(e:Exception){context.contentResolver.delete(uri,null,null);throw e}}finally{b.recycle()}}
}
