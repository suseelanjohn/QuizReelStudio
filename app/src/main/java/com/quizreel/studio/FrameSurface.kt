package com.quizreel.studio
import android.graphics.Bitmap
import android.opengl.EGL14.*
import android.opengl.EGLExt
import android.opengl.GLES20.*
import android.opengl.GLUtils
import android.opengl.EGLConfig
import android.view.Surface
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Uploads Canvas bitmap to an EGL encoder surface with explicit presentation timestamps. */
class FrameSurface(surface:Surface,private val w:Int,private val h:Int){
 private val display=eglGetDisplay(EGL_DEFAULT_DISPLAY)
 private val context:android.opengl.EGLContext
 private val window:android.opengl.EGLSurface
 private val program:Int
 private val texture=IntArray(1)
 private val vertices=ByteBuffer.allocateDirect(16*4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply{put(floatArrayOf(-1f,-1f,0f,1f,1f,-1f,1f,1f,-1f,1f,0f,0f,1f,1f,1f,0f));position(0)}
 init{check(eglInitialize(display,IntArray(1),0,IntArray(1),0));val configs=arrayOfNulls<EGLConfig>(1);val count=IntArray(1);check(eglChooseConfig(display,intArrayOf(EGL_RED_SIZE,8,EGL_GREEN_SIZE,8,EGL_BLUE_SIZE,8,EGL_RENDERABLE_TYPE,EGL_OPENGL_ES2_BIT,EGL_SURFACE_TYPE,EGL_WINDOW_BIT,0x3142,1,EGL_NONE),0,configs,0,1,count,0)&&count[0]>0);context=eglCreateContext(display,configs[0],EGL_NO_CONTEXT,intArrayOf(EGL_CONTEXT_CLIENT_VERSION,2,EGL_NONE),0);window=eglCreateWindowSurface(display,configs[0],surface,intArrayOf(EGL_NONE),0);check(eglMakeCurrent(display,window,window,context));fun shader(type:Int,source:String):Int{val id=glCreateShader(type);glShaderSource(id,source);glCompileShader(id);val ok=IntArray(1);glGetShaderiv(id,GL_COMPILE_STATUS,ok,0);check(ok[0]!=0){glGetShaderInfoLog(id)};return id};val vs=shader(GL_VERTEX_SHADER,"attribute vec2 p; attribute vec2 uv; varying vec2 v; void main(){gl_Position=vec4(p,0.,1.);v=uv;}");val fs=shader(GL_FRAGMENT_SHADER,"precision mediump float; varying vec2 v; uniform sampler2D tex; void main(){gl_FragColor=texture2D(tex,v);}");program=glCreateProgram();glAttachShader(program,vs);glAttachShader(program,fs);glLinkProgram(program);val ok=IntArray(1);glGetProgramiv(program,GL_LINK_STATUS,ok,0);check(ok[0]!=0){glGetProgramInfoLog(program)};glDeleteShader(vs);glDeleteShader(fs);glGenTextures(1,texture,0);glBindTexture(GL_TEXTURE_2D,texture[0]);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_LINEAR);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_LINEAR);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_S,GL_CLAMP_TO_EDGE);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_T,GL_CLAMP_TO_EDGE);glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA,w,h,0,GL_RGBA,GL_UNSIGNED_BYTE,null)}
 fun submit(bitmap:Bitmap,ns:Long){glViewport(0,0,w,h);glUseProgram(program);glActiveTexture(GL_TEXTURE0);glBindTexture(GL_TEXTURE_2D,texture[0]);GLUtils.texSubImage2D(GL_TEXTURE_2D,0,0,0,bitmap);glUniform1i(glGetUniformLocation(program,"tex"),0);val p=glGetAttribLocation(program,"p");val uv=glGetAttribLocation(program,"uv");vertices.position(0);glVertexAttribPointer(p,2,GL_FLOAT,false,16,vertices);vertices.position(2);glVertexAttribPointer(uv,2,GL_FLOAT,false,16,vertices);glEnableVertexAttribArray(p);glEnableVertexAttribArray(uv);glDrawArrays(GL_TRIANGLE_STRIP,0,4);check(glGetError()==GL_NO_ERROR){"OpenGL frame upload failed"};check(EGLExt.eglPresentationTimeANDROID(display,window,ns));check(eglSwapBuffers(display,window)){"Encoder surface swap failed"}}
 fun close(){glDeleteTextures(1,texture,0);glDeleteProgram(program);eglMakeCurrent(display,EGL_NO_SURFACE,EGL_NO_SURFACE,EGL_NO_CONTEXT);eglDestroySurface(display,window);eglDestroyContext(display,context);eglReleaseThread();eglTerminate(display)}
}
