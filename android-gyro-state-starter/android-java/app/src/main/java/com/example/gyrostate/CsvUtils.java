package com.example.gyrostate;

import android.content.Context;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.List;

public class CsvUtils {
    public static File export(Context context, List<MotionSample> samples) throws Exception {
        File file = new File(context.getExternalFilesDir(null), "sensor_" + System.currentTimeMillis() + ".csv");
        BufferedWriter out = new BufferedWriter(new FileWriter(file));
        out.write("timestamp,ax,ay,az,gx,gy,gz,label\n");
        for (MotionSample s : samples) {
            out.write(s.timestamp + "," + s.ax + "," + s.ay + "," + s.az + "," + s.gx + "," + s.gy + "," + s.gz + "," + s.label + "\n");
        }
        out.flush();
        out.close();
        return file;
    }
}
