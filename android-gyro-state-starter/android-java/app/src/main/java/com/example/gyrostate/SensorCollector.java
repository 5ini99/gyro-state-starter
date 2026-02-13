package com.example.gyrostate;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

import java.util.ArrayList;
import java.util.List;

public class SensorCollector implements SensorEventListener {
    private final SensorManager sensorManager;
    private final Sensor accSensor;
    private final Sensor gyroSensor;

    public String label = "standing";

    private float ax = 0f, ay = 0f, az = 0f;
    private float gx = 0f, gy = 0f, gz = 0f;

    public final List<MotionSample> samples = new ArrayList<>();

    public SensorCollector(Context context) {
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        accSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION);
        gyroSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
    }

    public void start() {
        int rate = SensorManager.SENSOR_DELAY_GAME; // ~50Hz
        if (accSensor != null) sensorManager.registerListener(this, accSensor, rate);
        if (gyroSensor != null) sensorManager.registerListener(this, gyroSensor, rate);
    }

    public void stop() {
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_LINEAR_ACCELERATION) {
            ax = event.values[0];
            ay = event.values[1];
            az = event.values[2];
        } else if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            gx = event.values[0];
            gy = event.values[1];
            gz = event.values[2];
        }

        samples.add(new MotionSample(
                System.currentTimeMillis(),
                ax, ay, az,
                gx, gy, gz,
                label
        ));
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // no-op
    }
}
