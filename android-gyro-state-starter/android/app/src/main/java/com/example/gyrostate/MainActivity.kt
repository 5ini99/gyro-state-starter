package com.example.gyrostate

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var collector: SensorCollector
    private lateinit var status: TextView
    private lateinit var counter: TextView
    private lateinit var labelSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        collector = SensorCollector(this)

        status = findViewById(R.id.statusText)
        counter = findViewById(R.id.countText)
        labelSpinner = findViewById(R.id.labelSpinner)

        val labels = listOf("standing", "walking", "running", "in_vehicle", "sitting")
        labelSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)

        findViewById<Button>(R.id.startBtn).setOnClickListener {
            collector.label = labels[labelSpinner.selectedItemPosition]
            collector.start()
            status.text = "Collecting..."
        }

        findViewById<Button>(R.id.stopBtn).setOnClickListener {
            collector.stop()
            counter.text = "Samples: ${collector.samples.size}"
            status.text = "Stopped"
        }

        findViewById<Button>(R.id.exportBtn).setOnClickListener {
            val file = CsvUtils.export(this, collector.samples)
            status.text = "Exported: ${file.name}"
        }
    }

    override fun onPause() {
        super.onPause()
        collector.stop()
    }
}
