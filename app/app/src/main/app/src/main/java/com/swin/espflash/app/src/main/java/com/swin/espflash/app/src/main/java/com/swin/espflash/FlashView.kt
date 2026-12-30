package com.swin.espflash

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.widget.FrameLayout

@SuppressLint("ClickableViewAccessibility")
class FlashView(private val ctx: Context) {

    private val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private lateinit var frame: FrameLayout
    private val handler = Handler(Looper.getMainLooper())
    private var lastHit = false

    fun attach() {
        frame = FrameLayout(ctx)
        frame.setBackgroundColor(Color.TRANSPARENT)
        frame.setOnTouchListener { _, _ -> true }

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        wm.addView(frame, lp)
    }

    fun setHit(hit: Boolean) {
        handler.post {
            if (hit == lastHit) return@post
            lastHit = hit
            frame.setBackgroundColor(
                if (hit) Color.argb(90, 255, 0, 0)
                else Color.TRANSPARENT
            )
        }
    }

    fun detach() {
        if (::frame.isInitialized) runCatching { wm.removeView(frame) }
    }
} 
