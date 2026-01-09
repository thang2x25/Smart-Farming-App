package com.example.smartfarming.Setting.ControlActuators;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.core.widget.NestedScrollView;

import com.example.smartfarming.API.APIClient;
import com.example.smartfarming.API.RestAPI;
import com.example.smartfarming.Model.s.ApiResponse;
import com.example.smartfarming.Model.s.StatusUserCheck;
import com.example.smartfarming.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.slider.LabelFormatter;
import com.google.android.material.slider.RangeSlider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ControlActuators extends Fragment {
    List<Object> listAllActuators = new ArrayList<>();
    DatabaseReference myRef, thresholdRef;
    FirebaseDatabase database;
    ValueEventListener valueEventListener, thresholdEventListener;
    ListView listViewNodeActuators;
    CustomControlActuators adapter;
    RangeSlider sliderTmp, sliderHum, sliderSoil, sliderLux;
    Button buttonSaveTmp, buttonSaveHum, buttonSaveSoil, buttonSaveLux;
    FloatingActionButton fabThreshold;
    LinearLayout layoutThreshold;
    private RestAPI apiService;
    boolean canEditThreshold = false;


    float minValueTmp, minValueHum, minValueSoil, minValueLux, maxValueTmp, maxValueHum, maxValueSoil, maxValueLux;
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_auto_actuators, container, false);
        listViewNodeActuators = view.findViewById(R.id.listViewNodeActuators);
        fabThreshold = view.findViewById(R.id.fabThreshold);
        sliderTmp = view.findViewById(R.id.sliderTemp);
        sliderHum = view.findViewById(R.id.sliderHum);
        sliderSoil = view.findViewById(R.id.sliderSoil);
        sliderLux = view.findViewById(R.id.sliderLux);
        buttonSaveTmp = view.findViewById(R.id.buttonSaveTemp);
        buttonSaveHum = view.findViewById(R.id.buttonSaveHum);
        buttonSaveSoil = view.findViewById(R.id.buttonSaveSoil);
        buttonSaveLux = view.findViewById(R.id.buttonSaveLux);
        layoutThreshold = view.findViewById(R.id.layoutThreshold);
        database = FirebaseDatabase.getInstance();

        sliderTmp.setValueFrom(0f);
        sliderTmp.setValueTo(100f);

        sliderHum.setValueFrom(0f);
        sliderHum.setValueTo(100f);

        sliderSoil.setValueFrom(0f);
        sliderSoil.setValueTo(100f);

        sliderLux.setValueFrom(0f);
        sliderLux.setValueTo(100f);

        if(myRef != null && valueEventListener != null) {
            myRef.removeEventListener(valueEventListener);
        }

        fabThreshold.setOnClickListener(v -> {
            NestedScrollView scrollViewThreshold = view.findViewById(R.id.scrollViewThreshold);

            if (scrollViewThreshold.getVisibility() == View.VISIBLE) {
                scrollViewThreshold.setVisibility(View.GONE);
                canEditThreshold = false;
                hideAllSliderLabels();
                return;
            }

            apiService = APIClient.getApiService();
            FirebaseAuth.getInstance().getCurrentUser().getIdToken(true).addOnSuccessListener(result -> {
                String idToken = result.getToken();
                StatusUserCheck request = new StatusUserCheck(idToken);
                Call<ApiResponse> call = apiService.checkRoleThreshold(request);
                call.enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(requireContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                            scrollViewThreshold.setVisibility(View.VISIBLE);
                            canEditThreshold = true;
                            showAllSliderLabels();
                        }
                        else {
                            try {
                                String errorJson = response.errorBody().string();
                                JSONObject obj = new JSONObject(errorJson);
                                String message = obj.getString("message");

                                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();

                                canEditThreshold = false;
                                hideAllSliderLabels();
                            }
                            catch (Exception e) {
                                Toast.makeText(requireContext(), "Bạn không có quyền truy cập", Toast.LENGTH_LONG).show();
                            }
                        }
                    }
                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Toast.makeText(requireContext(), "Không kết nối được server: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            });
        });

        thresholdRef = database.getReference("parameters/threshold");
        thresholdEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;
                setSliderFromFirebase(snapshot, "tmp", sliderTmp);
                setSliderFromFirebase(snapshot, "hum", sliderHum);
                setSliderFromFirebase(snapshot, "som", sliderSoil);
                setSliderFromFirebase(snapshot, "lux", sliderLux);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
            private void setSliderFromFirebase(DataSnapshot snapshot, String key, RangeSlider slider) {
                DataSnapshot node = snapshot.child(key);
                if (!node.exists()) return;
                Double downDouble = node.child("down").getValue(Double.class);
                Double upDouble   = node.child("up").getValue(Double.class);
                if (downDouble == null || upDouble == null) return;

                float down = downDouble.floatValue();
                float up   = upDouble.floatValue();
                slider.setValues(down, up);
                slider.setLabelBehavior(canEditThreshold ? LabelFormatter.LABEL_VISIBLE : LabelFormatter.LABEL_GONE);
                slider.invalidate();
            }
        };
        buttonSaveTmp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialogDisplay("Thay đổi ngưỡng nhiệt độ ?", "parameters/threshold/tmp", sliderTmp, "Đã thay đổi giá trị ngưỡng nhiệt độ");
            }
        });
        buttonSaveHum.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialogDisplay("Thay đổi ngưỡng độ ẩm không khí ?", "parameters/threshold/hum", sliderHum, "Đã thay đổi giá trị ngưỡng độ ẩm không khí");
            }
        });
        buttonSaveSoil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialogDisplay("Thay đổi ngưỡng độ ẩm đất ?", "parameters/threshold/som", sliderSoil, "Đã thay đổi giá trị ngưỡng độ ẩm đất");
            }
        });
        buttonSaveLux.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialogDisplay("Thay đổi ngưỡng cường độ ánh sáng ?", "parameters/threshold/lux", sliderLux, "Đã thay đổi giá trị ngưỡng cường độ ánh sáng");
            }
        });
        thresholdRef.addValueEventListener(thresholdEventListener);

        myRef = database.getReference("parameters/control_mode");
        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listAllActuators.clear();
                for (DataSnapshot actuatorSnap : snapshot.getChildren()){
                    String actuatorName = actuatorSnap.getKey();
                    if(actuatorName != null && actuatorName.startsWith("pump")){
                        listAllActuators.add(actuatorName);
                    }
                }
                if (adapter == null) {
                    adapter = new CustomControlActuators(requireContext(), R.layout.activity_control_actuators, listAllActuators);
                    listViewNodeActuators.setAdapter(adapter);
                } else {
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        };

        myRef.addValueEventListener(valueEventListener);
        return view;
    }
    private void dialogDisplay(String title, String path, RangeSlider slider, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(title);

        builder.setPositiveButton("Có", (dialog, which) -> {
            List<Float> values = slider.getValues();
            float down = values.get(0);
            float up = values.get(1);

            DatabaseReference sensorRef = database.getReference(path);

            sensorRef.child("down").setValue(down);
            sensorRef.child("up").setValue(up);
            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
        });
        builder.setNegativeButton("Không", (dialog, which) -> {
            return;
        });

        builder.show();
    }

    private void showAllSliderLabels() {
        sliderTmp.setLabelBehavior(LabelFormatter.LABEL_VISIBLE);
        sliderHum.setLabelBehavior(LabelFormatter.LABEL_VISIBLE);
        sliderSoil.setLabelBehavior(LabelFormatter.LABEL_VISIBLE);
        sliderLux.setLabelBehavior(LabelFormatter.LABEL_VISIBLE);

        toggleSlider(sliderTmp);
        toggleSlider(sliderHum);
        toggleSlider(sliderSoil);
        toggleSlider(sliderLux);
    }

    private void hideAllSliderLabels() {
        sliderTmp.setLabelBehavior(LabelFormatter.LABEL_GONE);
        sliderHum.setLabelBehavior(LabelFormatter.LABEL_GONE);
        sliderSoil.setLabelBehavior(LabelFormatter.LABEL_GONE);
        sliderLux.setLabelBehavior(LabelFormatter.LABEL_GONE);

        toggleSlider(sliderTmp);
        toggleSlider(sliderHum);
        toggleSlider(sliderSoil);
        toggleSlider(sliderLux);
    }

    private void toggleSlider(RangeSlider slider) {
        slider.setEnabled(false);
        slider.setEnabled(true);
    }
}
