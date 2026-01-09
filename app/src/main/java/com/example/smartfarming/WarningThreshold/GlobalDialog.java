package com.example.smartfarming.WarningThreshold;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.smartfarming.API.APIClient;
import com.example.smartfarming.API.RestAPI;
import com.example.smartfarming.Model.s.ApiResponse;
import com.example.smartfarming.Model.s.Gmail;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GlobalDialog {

    private boolean thresholdLoaded = false;

    private float downTmp, downHum, downMoist, downLux;
    private float upTmp, upHum, upMoist, upLux;
    private RestAPI apiService;
    Context context = MyApplication.getAppContext();
    public GlobalDialog(Context context) {
        this.context = context;
        this.apiService = APIClient.getApiService();
    }

    public void start() {
        loadThreshold(this::loadSensorData);
    }
    private void loadThreshold(Runnable onThresholdLoaded) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("parameters/threshold");

        ref.get().addOnSuccessListener(snapshot -> {
            if (!snapshot.exists()) {
                Log.e("GlobalDialog", "Threshold data not found");
                return;
            }

            try {
                Float tmpDown = snapshot.child("tmp/down").getValue(Float.class);
                Float tmpUp = snapshot.child("tmp/up").getValue(Float.class);
                Float humDown = snapshot.child("hum/down").getValue(Float.class);
                Float humUp = snapshot.child("hum/up").getValue(Float.class);
                Float moistDown = snapshot.child("som/down").getValue(Float.class);
                Float moistUp = snapshot.child("som/up").getValue(Float.class);
                Float luxDown = snapshot.child("lux/down").getValue(Float.class);
                Float luxUp = snapshot.child("lux/up").getValue(Float.class);

                if (tmpDown != null && tmpUp != null && humDown != null && humUp != null &&
                        moistDown != null && moistUp != null && luxDown != null && luxUp != null) {

                    downTmp = tmpDown;
                    upTmp = tmpUp;
                    downHum = humDown;
                    upHum = humUp;
                    downMoist = moistDown;
                    upMoist = moistUp;
                    downLux = luxDown;
                    upLux = luxUp;

                    thresholdLoaded = true;

                    if (onThresholdLoaded != null) {
                        onThresholdLoaded.run();
                    }
                } else {
                    Log.e("GlobalDialog", "Some threshold values are null");
                }
            } catch (Exception e) {
                Log.e("GlobalDialog", "Lỗi đọc giá trị ngưỡng", e);
            }

        }).addOnFailureListener(e -> {
            Log.e("GlobalDialog", "Không thể đọc giá trị ngưỡng", e);
        });
    }
    private void loadSensorData() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("data").child("ROOT");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;
                processSensorData(snapshot);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
    private void processSensorData(DataSnapshot snapshot) {

        if (!thresholdLoaded) return;

        if (!snapshot.exists()) return;
        Map<String, Object> map = (Map<String, Object>) snapshot.getValue();
        if (map == null) return;

        Number tempNumber = (Number) map.get("tmp");
        Number humNumber = (Number) map.get("hum");
        Number moistNumber = (Number) map.get("som");
        Number luxNumber = (Number) map.get("lux");

        if (tempNumber == null || humNumber == null || moistNumber == null || luxNumber == null) return;

        float tmp = tempNumber.floatValue();
        float hum = humNumber.floatValue();
        float som = moistNumber.floatValue();
        float lux = luxNumber.floatValue();

        checkThreshold(snapshot.getKey(), tmp, hum, som, lux);
    }


    private void checkThreshold(String sensor, float tmp, float hum, float moist, float lux) {

        List<String> conclusion = new ArrayList<>();

        if (tmp > upTmp) {
            conclusion.add(sensor + ": Nhiệt độ vượt ngưỡng! Giá trị: " + tmp);
            postWarningMail(sensor, "Nhiệt độ", tmp, upTmp);
        }
        if (tmp <= downTmp) {
            conclusion.add(sensor + ": Nhiệt độ thấp hơn ngưỡng! Giá trị: " + tmp);
            postWarningMail(sensor, "Nhiệt độ", tmp, downTmp);
        }

        if (hum > upHum) {
            conclusion.add(sensor + ": Độ ẩm không khí vượt ngưỡng! Giá trị: " + hum);
            postWarningMail(sensor, "Độ ẩm", hum, upHum);
        }
        if (hum <= downHum) {
            conclusion.add(sensor + ": Độ ẩm không khí thấp hơn ngưỡng! Giá trị: " + hum);
            postWarningMail(sensor, "Độ ẩm", hum, downHum);
        }

        if (lux > upLux) {
            conclusion.add(sensor + ": Ánh sáng vượt ngưỡng! Giá trị: " + lux);
            postWarningMail(sensor, "Cường độ ánh sáng", lux, upLux);
        }
        if (lux <= downLux) {
            conclusion.add(sensor + ": Ánh sáng thấp hơn ngưỡng! Giá trị: " + lux);
            postWarningMail(sensor, "Cường độ ánh sáng", lux, downLux);
        }

        if (moist > upMoist) {
            conclusion.add(sensor + ": Độ ẩm đất vượt ngưỡng! Giá trị: " + moist);
            postWarningMail(sensor, "Độ ẩm đất", moist, upMoist);
        }
        if (moist <= downMoist) {
            conclusion.add(sensor + ": Độ ẩm đất thấp hơn ngưỡng! Giá trị: " + moist);
            postWarningMail(sensor, "Độ ẩm đất", moist, downMoist);
        }

        if (!conclusion.isEmpty()) {
            DialogDisplay.showGlobalDialog(String.join("\n", conclusion));
        }

    }

    private void postWarningMail(String sensor, String type, float current, float threshold){
        String userEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        Gmail request = new Gmail(userEmail, sensor, type, current, threshold);
        Call<ApiResponse> call = apiService.sendWarningMail(request);
        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if(response.isSuccessful() && response.body() != null){
                    ApiResponse apiResponse = response.body();
                    if(apiResponse.isSuccess()){
                        Toast.makeText(context, "Mail cảnh báo đã được gửi", Toast.LENGTH_LONG).show();
                    }
                    else{
                        Toast.makeText(context, "Lỗi: " + response.message(), Toast.LENGTH_LONG).show();
                    }
                }
                else{
                    Toast.makeText(context, "Lỗi: " + response.message(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {

            }
        });
    }
}
