package com.example.finalproject;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log; // ใช้สำหรับ Debug
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    // ตัวแปรสำหรับ Water Tracker
    private TextView waterCountTextView;
    private FrameLayout waterCircleFrame;
    private int currentWaterLevel = 5;
    private final int MAX_WATER_LEVEL = 10000;

    // ตัวแปรสำหรับ Step Counter
    private TextView stepCountTextView;
    private SensorManager sensorManager;
    private boolean isSensorPresent;
    private float initialSteps = 0;
    private int currentSteps = 0;
    private static final int PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Water Tracker Initialization
        waterCountTextView = findViewById(R.id.text_water_count);
        waterCircleFrame = findViewById(R.id.frame_water_circle);
        FloatingActionButton fabPlus = findViewById(R.id.fab_plus);
        FloatingActionButton fabMinus = findViewById(R.id.fab_minus);

        updateWaterUI(0);

        fabPlus.setOnClickListener(v -> updateWaterUI(1));
        fabMinus.setOnClickListener(v -> updateWaterUI(-1));

        // 2. Step Counter Initialization
        stepCountTextView = findViewById(R.id.text_step_count);
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        // ตรวจสอบสิทธิ์ก่อนการตั้งค่าเซนเซอร์
        checkAndRequestPermission();

        // 3. RecyclerViews
        setupRecyclerViews();
    }

    // ********************************************************
    // การจัดการ Runtime Permission
    // ********************************************************
    private void checkAndRequestPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACTIVITY_RECOGNITION}, PERMISSION_REQUEST_CODE);
        } else {
            initializeStepSensor();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                initializeStepSensor();
            } else {
                isSensorPresent = false;
                stepCountTextView.setText("Perm Denied");
            }
        }
    }

    // ********************************************************
    // ฟังก์ชันตั้งค่าเซนเซอร์
    // ********************************************************
    private void initializeStepSensor() {
        // ตรวจสอบ Sensor
        if (sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null) {
            isSensorPresent = true;
            Log.d("SENSOR_CHECK", "Step Counter SENSOR FOUND!"); // <-- เพิ่ม Log นี้
            stepCountTextView.setText(String.valueOf(currentSteps));
        } else {
            isSensorPresent = false;
            Log.e("SENSOR_CHECK", "Step Counter SENSOR NOT found. Using fallback."); // <-- เพิ่ม Log นี้
            stepCountTextView.setText("N/A"); // เปลี่ยนเป็น N/A เพื่อให้เห็นชัด
        }
    }

    // ********************************************************
    // SensorEventListener Methods (รับค่าจากเซนเซอร์)
    // ********************************************************
    @Override // ✅ แก้ไขแล้ว: เพิ่ม @Override เพื่อกำจัดสีแดง
    public void onSensorChanged(SensorEvent sensorEvent) {
        if (sensorEvent.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {

            // โค้ด DEBUG ที่รวมเข้ามาแล้ว
            Log.d("STEP_DEBUG", "Sensor Value: " + sensorEvent.values[0] +
                    ", Calculated Steps: " + (sensorEvent.values[0] - initialSteps));

            if (initialSteps == 0) {
                initialSteps = sensorEvent.values[0];
            }
            currentSteps = (int) (sensorEvent.values[0] - initialSteps);
            stepCountTextView.setText(String.valueOf(currentSteps));
        }
    }

    @Override // ✅ แก้ไขแล้ว: เพิ่ม @Override เพื่อกำจัดสีแดง
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // ไม่ต้องทำอะไร
    }

    // ********************************************************
    // Lifecycle Methods for Sensor Management
    // ********************************************************
    @Override
    protected void onResume() {
        super.onResume();
        if (isSensorPresent) {
            Sensor stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
            if (stepSensor != null) {
                sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI);
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isSensorPresent) {
            sensorManager.unregisterListener(this);
        }
    }

    // ********************************************************
    // Water Tracker Methods (โค้ดเดิม)
    // ********************************************************
    private void updateWaterUI(int change) {
        currentWaterLevel += change;

        if (currentWaterLevel < 0) {
            currentWaterLevel = 0;
        }

        waterCountTextView.setText(String.valueOf(currentWaterLevel));

        Drawable drawable = waterCircleFrame.getBackground();

        if (drawable instanceof LayerDrawable) {
            LayerDrawable layerDrawable = (LayerDrawable) drawable;
            ClipDrawable clipDrawable = (ClipDrawable) layerDrawable.findDrawableByLayerId(R.id.water_fill_clip);

            int calculatedLevel = (currentWaterLevel * MAX_WATER_LEVEL) / 10;

            if (calculatedLevel > MAX_WATER_LEVEL) {
                calculatedLevel = MAX_WATER_LEVEL;
            }

            if (clipDrawable != null) {
                clipDrawable.setLevel(calculatedLevel);
            }
        }
    }

    private void setupRecyclerViews() {
        RecyclerView workoutRecycler = findViewById(R.id.recycler_continue_workout);
        // ...

        RecyclerView recommendedRecycler = findViewById(R.id.recycler_recommended);
        // ...
    }
}