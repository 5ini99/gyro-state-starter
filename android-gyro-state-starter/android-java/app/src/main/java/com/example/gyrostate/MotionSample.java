package com.example.gyrostate;

public class MotionSample {
    public final long timestamp;
    public final float ax, ay, az;
    public final float gx, gy, gz;
    public final String label;

    public MotionSample(long timestamp, float ax, float ay, float az,
                        float gx, float gy, float gz, String label) {
        this.timestamp = timestamp;
        this.ax = ax;
        this.ay = ay;
        this.az = az;
        this.gx = gx;
        this.gy = gy;
        this.gz = gz;
        this.label = label;
    }
}
