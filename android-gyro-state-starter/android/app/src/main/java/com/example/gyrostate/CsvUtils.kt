package com.example.gyrostate

import android.content.Context
import java.io.File

object CsvUtils {
    fun export(context: Context, samples: List<MotionSample>): File {
        val file = File(context.getExternalFilesDir(null), "sensor_${System.currentTimeMillis()}.csv")
        file.bufferedWriter().use { out ->
            out.appendLine("timestamp,ax,ay,az,gx,gy,gz,label")
            samples.forEach { s ->
                out.appendLine("${s.timestamp},${s.ax},${s.ay},${s.az},${s.gx},${s.gy},${s.gz},${s.label}")
            }
        }
        return file
    }
}
