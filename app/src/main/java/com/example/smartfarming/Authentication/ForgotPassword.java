package com.example.smartfarming.Authentication;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.smartfarming.API.APIClient;
import com.example.smartfarming.API.RestAPI;
import com.example.smartfarming.Model.s.ApiResponse;
import com.example.smartfarming.Model.s.SendOtpRequest;
import com.example.smartfarming.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPassword extends AppCompatActivity {
    FirebaseAuth auth;
    TextView textViewReturnLogin;
    EditText editTextMail;
    Button buttonResetPassword;
    private RestAPI apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.fragment_forgot_password);
        auth = FirebaseAuth.getInstance();
        textViewReturnLogin = (TextView) findViewById(R.id.textViewReturnLogin);
        editTextMail = (EditText) findViewById(R.id.editTextMail);
        buttonResetPassword = (Button) findViewById(R.id.buttonResetPassword);
        btnResetPassword();
        returnTologin();
    }

    private void btnResetPassword(){
        buttonResetPassword.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                String mail = editTextMail.getText().toString();
                apiService = APIClient.getApiService();
                if(mail.isEmpty()){
                    Toast.makeText(ForgotPassword.this, "Hãy nhập Mail của bạn!", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!Patterns.EMAIL_ADDRESS.matcher(mail).matches()){
                    editTextMail.setError("Mail không hợp lệ");
                    editTextMail.requestFocus();
                    return;
                }
                buttonResetPassword.setEnabled(false);
                SendOtpRequest request = new SendOtpRequest(mail);
                Call<ApiResponse> call = apiService.sendOtp(request);
                call.enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        buttonResetPassword.setEnabled(true);
                        buttonResetPassword.setText("Gửi mã xác thực");
                        if (response.isSuccessful() && response.body() != null) {
                            ApiResponse apiResponse = response.body();

                            if(apiResponse.isSuccess()){
                                Toast.makeText(ForgotPassword.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                                Log.d("API", "Response body: " + new Gson().toJson(response.body()));
                                Intent intent = new Intent(ForgotPassword.this, ResetPasswordActivity.class);
                                intent.putExtra("Mail", mail);
                                startActivity(intent);
                                finish();
                            }
                            else{
                                Toast.makeText(ForgotPassword.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        }
                        else{
                            Toast.makeText(ForgotPassword.this, "Lỗi: " + response.message(), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        buttonResetPassword.setEnabled(true);
                        Toast.makeText(ForgotPassword.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
                APIClient.getApiService().healthCheck().enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        Log.d("API", "Phản hồi: " + response.code());
                    }
                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Log.e("API", "Lỗi: " + t.getMessage(), t);
                    }
                });

            }
        });
    }
    private void returnTologin(){
        textViewReturnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ForgotPassword.this, LoginActivity.class));
            }
        });
    }
}