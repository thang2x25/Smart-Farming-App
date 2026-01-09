package com.example.smartfarming.Chart;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import com.example.smartfarming.MainDashboard.BaseMenuActivity;
import com.example.smartfarming.R;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Map;

public class StatusActivity extends BaseMenuActivity {
    BarChart barChart;
    Spinner spinnerChart;
    final ArrayList<String> sensor_items = new ArrayList<>();
    DatabaseReference myRef, currentRef, yThresholdRef;
    FirebaseDatabase database;
    ValueEventListener valueEventListener;
    final ArrayList<BarEntry> entriesDown = new ArrayList<>();
    final ArrayList<BarEntry> entriesUp = new ArrayList<>();
    final ArrayList<BarEntry> entriesValues = new ArrayList<>();
    BarDataSet dataSetA, dataSetB, dataSetValues;
    BarData barData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        barChart = findViewById(R.id.barChartDisplay);
        spinnerChart = findViewById(R.id.spinnerChart);

        sensor_items.add("Nhiệt độ");sensor_items.add("Độ ẩm"); sensor_items.add("Độ ẩm đất"); sensor_items.add("Cường độ ánh sáng");
        ArrayAdapter<String> adapter_node = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sensor_items);
        spinnerChart.setAdapter(adapter_node);

        database = FirebaseDatabase.getInstance();
        myRef = database.getReference("parameters").child("threshold");

        dataSetA = new BarDataSet(entriesDown, "Ngưỡng dưới");
        dataSetA.setColor(Color.RED);
        dataSetA.setValueTextColor(Color.BLACK);
        dataSetA.setValueTextSize(12f);

        dataSetValues = new BarDataSet(entriesValues, "Giá trị hiện tại");
        dataSetValues.setColor(Color.GREEN);
        dataSetValues.setValueTextColor(Color.BLACK);
        dataSetValues.setValueTextSize(12f);

        dataSetB = new BarDataSet(entriesUp, "Ngưỡng trên");
        dataSetB.setColor(Color.BLUE);
        dataSetB.setValueTextColor(Color.BLACK);
        dataSetB.setValueTextSize(12f);

        dataSetA.setDrawValues(true);
        dataSetB.setDrawValues(true);

        spinnerChart.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedSensor;
                Description description = new Description();
                description.setTextColor(Color.BLACK);
                description.setTextSize(18f);

                float chartWidth = barChart.getWidth();
                float xPosition = chartWidth / 2;

                description.setPosition(xPosition + 200, 100);
                description.setEnabled(true);
                barChart.setDescription(description);
                switch(position){
                    case 0:
                        selectedSensor = "tmp";
                        description.setText("Nhiệt độ (°C)");
                        break;
                    case 1:
                        selectedSensor = "hum";
                        description.setText("Độ ẩm (%)");
                        break;
                    case 2:
                        selectedSensor = "som";
                        description.setText("Độ ẩm đất (%)");
                        break;
                    case 3:
                        selectedSensor = "lux";
                        description.setText("Cường độ ánh sáng (%)");
                        break;
                    default:
                        selectedSensor = "tmp";
                }
                loadValueSensor(selectedSensor);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void setupBarChart() {
        barChart.setDrawGridBackground(false);
        barChart.setDrawBorders(false);
        barChart.getDescription().setEnabled(false);
        barChart.setTouchEnabled(true);
        barChart.setPinchZoom(true);
        barChart.setScaleEnabled(true);
        barChart.getLegend().setEnabled(true);
        barChart.setExtraOffsets(10, 30, 10, 10);
        barChart.setAutoScaleMinMaxEnabled(false);
        barChart.animateY(800);
        barChart.setDrawValueAboveBar(true);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(true);
        xAxis.setAxisLineColor(Color.BLACK);
        xAxis.setTextColor(Color.BLACK);
        xAxis.setGranularity(1f);
        xAxis.setCenterAxisLabels(false);

        YAxis yAxisLeft = barChart.getAxisLeft();
        yAxisLeft.setDrawGridLines(true);
        yAxisLeft.setGridColor(Color.LTGRAY);
        yAxisLeft.setDrawAxisLine(true);
        yAxisLeft.setAxisLineColor(Color.BLACK);
        yAxisLeft.setTextColor(Color.BLACK);
        yAxisLeft.setGranularity(5f);
        yAxisLeft.setAxisMinimum(0f);
        yAxisLeft.setAxisMaximum(100f);
        yThresholdRef = database.getReference("parameters").child("threshold");
        //yAxisLeft.setSpaceTop(20f);

        barChart.getAxisRight().setEnabled(false);
        barChart.setBackgroundColor(Color.WHITE);
        barChart.setDrawGridBackground(false);
        barChart.getXAxis().setAxisMinimum(-0.5f);

    }
    private void loadValueSensor(String sensorId) {

        entriesDown.clear();
        entriesUp.clear();
        entriesValues.clear();

        if (myRef != null && valueEventListener != null) {
            myRef.removeEventListener(valueEventListener);
        }

        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;

                Map<String, Object> map = (Map<String, Object>) snapshot.getValue();
                if (map == null) return;
                Number downValueNum = (Number) map.get("down");
                Number upValueNum = (Number) map.get("up");
                if (downValueNum == null || upValueNum == null) return;
                float downValue = downValueNum.floatValue();
                float upValue = upValueNum.floatValue();
                setupBarChart();

                ArrayList<BarEntry> allEntries = new ArrayList<>();
                allEntries.add(new BarEntry(0f, downValue));
                DatabaseReference sensorRef = database.getReference("data");
                sensorRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot sensorSnapshot) {

                        float index = 1f;

                        for (int i = 1; i <= 3; i++) {
                            DataSnapshot sensorX = sensorSnapshot.child("SENSOR" + i);

                            Object raw = sensorX.child(sensorId).getValue();
                            float value = 0f;

                            if (raw instanceof Number) {
                                value = ((Number) raw).floatValue();
                            } else if (raw instanceof String) {
                                try {
                                    value = Float.parseFloat((String) raw);
                                } catch (Exception e) {
                                    value = 0f;
                                }
                            }
                            allEntries.add(new BarEntry(index, value));
                            index += 1f;
                        }
                        allEntries.add(new BarEntry(4f, upValue));

                        ArrayList<String> xLabels = new ArrayList<>();
                        xLabels.add("Dưới");
                        xLabels.add("Cảm biến 1");
                        xLabels.add("Cảm biến 2");
                        xLabels.add("Cảm biến 3");
                        xLabels.add("Trên");

                        barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(xLabels));
                        barChart.getXAxis().setLabelCount(5, false);

                        BarDataSet singleSet = new BarDataSet(allEntries, "Giá trị");
                        singleSet.setColors(
                                Color.RED,
                                Color.GREEN,
                                Color.MAGENTA,
                                Color.YELLOW,
                                Color.BLUE
                        );
                        singleSet.setValueTextColor(Color.BLACK);
                        singleSet.setValueTextSize(12f);

                        BarData barDataNew = new BarData(singleSet);
                        barDataNew.setBarWidth(0.6f);
                        barChart.setData(barDataNew);
                        barChart.getXAxis().setAxisMinimum(-0.5f);
                        barChart.getXAxis().setAxisMaximum(4.5f);
                        barChart.invalidate();
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };
        myRef.child(sensorId).addValueEventListener(valueEventListener);
    }
}
