package com.swin.espflash

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class FlashService : Service() {

    private lateinit var proj: MediaProjection
    private lateinit var vd: VirtualDisplay
    private lateinit var reader: ImageReader
    private lateinit var view: FlashView
    private lateinit var detector: Detector

    private val handler = Handler(Looper.getMainLooper())

    private val grab = object : Runnable {
        override fun run() {
            val img = reader.acquireLatestImage()
            if (img != null) {
                try {
                    val plane = img.planes[0]
                    val bmp = Bitmap.createBitmap(img.width, img.height, Bitmap.Config.ARGB_8888)
                    plane.buffer.rewind()
                    bmp.copyPixelsFromBuffer(plane.buffer)
                    val hit = detector.hasFigure(bmp)
                    view.setHit(hit)
                    bmp.recycle()
                } finally {
                    img.close()
                }
            }
            handler.postDelayed(this, 250)
        }
    }

    override fun onCreate() {
        super.onCreate()

        val ch = NotificationChannel("flash", "flash", NotificationManager.IMPORTANCE_LOW)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)

        val n = Notification.Builder(this, "flash")
            .setContentTitle("espflash")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build()
        startForeground(1, n)

        detector = Detector()
        view = FlashView(this)
        view.attach()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val code = intent?.getIntExtra("code", 0) ?: 0
        @Suppress("DEPRECATION")
        val data = intent?.getParcelableExtra<Intent>("data") ?: return START_NOT_STICKY

        val mpm = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        proj = mpm.getMediaProjection(code, data)

        val dm = resources.displayMetrics
        val w = dm.widthPixels
        val h = dm.heightPixels

        reader = ImageReader.newInstance(w, h, PixelFormat.RGBA_8888, 2)
        vd = proj.createVirtualDisplay(
            "cap", w, h, dm.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface, null, null
        )

        handler.post(grab)
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(grab)
        runCatching { vd.release() }
        runCatching { reader.close() }
        runCatching { proj.stop() }
        view.detach()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
} 
