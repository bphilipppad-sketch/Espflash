package com.swin.espflash

import android.graphics.Bitmap
import android.graphics.Color

class Detector {

    fun hasFigure(bmp: Bitmap): Boolean {
        val w = bmp.width
        val h = bmp.height

        val block = minOf(64, w / 4, h / 4)
        val cx = w / 2 - block / 2
        val cy = h / 2 - block / 2

        var skin = 0
        var dark = 0
        var total = 0

        for (y in cy until cy + block step 2) {
            for (x in cx until cx + block step 4) {
                if (x < 0 || y < 0 || x >= w || y >= h) continue
                total++

                val c = bmp.getPixel(x, y)
                val r = Color.red(c)
                val g = Color.green(c)
                val b = Color.blue(c)

                val lum = (r * 299 + g * 587 + b * 114) / 1000

                if (r > 95 && g > 40 && b > 20 && r > g && r > b && (r - g) > 15) {
                    skin++
                }
                if (lum < 40) dark++
            }
        }

        if (total == 0) return false

        return skin > total * 0.18 || dark > total * 0.35
    }
} 
