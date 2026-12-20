package com.launcher.hitman

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.opengl.GLES20
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLContext

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 50, 50, 50)
        }

        val gpuInfo = getGpuInfo()
        val infoText = TextView(this).apply {
            text = "Hitman: Contracts Launcher\n\nGPU Detected: $gpuInfo\nTarget: hitmancontracts.exe"
            textSize = 18f
        }

        val launchBtn = Button(this).apply {
            text = "تشغيل اللعبة عبر Winlator"
            setOnClickListener {
                launchWinlator()
            }
        }

        layout.addView(infoText)
        layout.addView(launchBtn)
        setContentView(layout)
    }

    private fun getGpuInfo(): String {
        return try {
            val egl = EGLContext.getEGL() as EGL10
            val display = egl.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY)
            egl.eglInitialize(display, IntArray(2))
            val configSpec = intArrayOf(EGL10.EGL_RENDERABLE_TYPE, 4, EGL10.EGL_NONE)
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfig = IntArray(1)
            egl.eglChooseConfig(display, configSpec, configs, 1, numConfig)
            val context = egl.eglCreateContext(display, configs[0], EGL10.EGL_NO_CONTEXT, intArrayOf(0x3098, 2, EGL10.EGL_NONE))
            val surface = egl.eglCreatePbufferSurface(display, configs[0], intArrayOf(EGL10.EGL_WIDTH, 1, EGL10.EGL_HEIGHT, 1, EGL10.EGL_NONE))
            egl.eglMakeCurrent(display, surface, surface, context)
            val renderer = GLES20.glGetString(GLES20.GL_RENDERER) ?: "Unknown"
            egl.eglDestroySurface(display, surface)
            egl.eglDestroyContext(display, context)
            egl.eglTerminate(display)
            renderer
        } catch (e: Exception) {
            "Standard Android GPU"
        }
    }

    private fun launchWinlator() {
        val packages = listOf("com.winlator", "com.winlator.frost", "com.winlator.glibc")
        for (pkg in packages) {
            val intent = packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                startActivity(intent)
                return
            }
        }
        Toast.makeText(this, "تطبيق Winlator غير مثبت على هاتفك!", Toast.LENGTH_LONG).show()
    }
}
