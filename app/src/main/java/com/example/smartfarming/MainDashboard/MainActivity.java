package com.example.smartfarming.MainDashboard;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import com.example.smartfarming.R;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Date;

import android.content.SharedPreferences;

public class MainActivity extends BaseMenuActivity {

    Button buttonExtNode;
    TextView textViewAvgTemp, textViewAvgHum, textViewAvgSoil, textViewAvgLight, textViewTimeStamp, textViewStatusWatering;
    FirebaseDatabase database;
    DatabaseReference myRef;
    long lastUpdatedTime;
    ImageView imgWatering;
    MaterialSwitch swWatering;

    ValueEventListener valueEventListener;
    private Float lastTemp = null;
    private Float lastHum = null;
    private Float lastSoil = null;
    private Float lastLux = null;


    @Override
    protected void onCreate( Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        database = FirebaseDatabase.getInstance();
        textViewAvgTemp = findViewById(R.id.textViewAvgTemp);
        textViewAvgHum = findViewById(R.id.textViewAvgHum);
        textViewAvgSoil = findViewById(R.id.textViewAvgSoil);
        textViewAvgLight = findViewById(R.id.textViewAvgLight);
        buttonExtNode = findViewById(R.id.buttonExtNode);
        textViewTimeStamp = findViewById(R.id.textViewTimeStamp);

        displayAvgValues();
        buttonExtNode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ActivityNode.class));
            }
        });
    }

    private void displayAvgValues(){
        myRef = database.getReference("data").child("ROOT");
        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;

                Float temp = snapshot.child("tmp").getValue(Float.class);
                Float hum  = snapshot.child("hum").getValue(Float.class);
                Float soil = snapshot.child("som").getValue(Float.class);
                Float lux  = snapshot.child("lux").getValue(Float.class);

                if (temp == null || hum == null || soil == null || lux == null) return;

                textViewAvgTemp.setText(String.valueOf(temp));
                textViewAvgHum.setText(String.valueOf(hum));
                textViewAvgSoil.setText(String.valueOf(soil));
                textViewAvgLight.setText(String.valueOf(lux));

                if (lastTemp == null || !temp.equals(lastTemp) || !hum.equals(lastHum) || !soil.equals(lastSoil) || !lux.equals(lastLux)) {
                    lastTemp = temp;
                    lastHum  = hum;
                    lastSoil = soil;
                    lastLux  = lux;

                    long time = System.currentTimeMillis();
                    savePreferences(time);
                    textViewTimeStamp.setText("Cập nhật lần cuối vào: " + formatTime(time));
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {

            }
        };
        myRef.addValueEventListener(valueEventListener);
    }

    private String formatTime(long time) {
        return new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(new Date(time));
    }

    private void savePreferences(long time) {
        SharedPreferences prefs = getSharedPreferences("update_time", MODE_PRIVATE);
        prefs.edit().putLong("last_update", time).apply();
    }

    private void restorePreferences(){
        SharedPreferences prefs = getSharedPreferences("update_time", MODE_PRIVATE);
        long time = prefs.getLong("last_update", -1);

        if (time != -1) {
            textViewTimeStamp.setText("Cập nhật lần cuối vào: " + formatTime(time));
        }
    }

}