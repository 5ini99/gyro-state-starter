package com.example.gyrostate;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private SensorCollector collector;
    private TextView statusText;
    private TextView countText;
    private Spinner labelSpinner;

    private final List<String> labels = Arrays.asList("standing", "walking", "running", "in_vehicle", "sitting");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        collector = new SensorCollector(this);

        statusText = findViewById(R.id.statusText);
        countText = findViewById(R.id.countText);
        labelSpinner = findViewById(R.id.labelSpinner);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels);
        labelSpinner.setAdapter(adapter);

        Button startBtn = findViewById(R.id.startBtn);
        Button stopBtn = findViewById(R.id.stopBtn);
        Button exportBtn = findViewById(R.id.exportBtn);

        startBtn.setOnClickListener(v -> {
            collector.label = labels.get(labelSpinner.getSelectedItemPosition());
            collector.start();
            statusText.setText("Collecting...");
        });

        stopBtn.setOnClickListener(v -> {
            collector.stop();
            countText.setText("Samples: " + collector.samples.size());
            statusText.setText("Stopped");
        });

        exportBtn.setOnClickListener(v -> {
            try {
                java.io.File file = CsvUtils.export(this, collector.samples);
                statusText.setText("Exported: " + file.getName());
            } catch (Exception e) {
                statusText.setText("Export failed: " + e.getMessage());
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        collector.stop();
    }
}
