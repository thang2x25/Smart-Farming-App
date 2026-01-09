package com.example.smartfarming.Authentication;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartfarming.API.APIClient;
import com.example.smartfarming.API.RestAPI;
import com.example.smartfarming.Model.s.ApiResponse;
import com.example.smartfarming.Model.s.SendOtpRequest;
import com.example.smartfarming.Model.s.VerifyOtpRequest;
import com.example.smartfarming.R;
import com.google.firebase.auth.FirebaseAuth;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetPasswordActivity extends AppCompatActivity {

    private EditText editTexOTP, editTextPass, editTextConfirmPass;
    private Button buttonConfirmPassword;
    private TextView textViewResendOTP;
    private FirebaseAuth auth;
    private String mail;
    private RestAPI apiService;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();
        apiService = APIClient.getApiService();
        setContentView(R.layout.acitvity_reset_password);
        textViewResendOTP = (TextView) findViewById(R.id.textViewResendOTP);
        editTextPass = (EditText) findViewById(R.id.editTextPass);
        editTextConfirmPass = (EditText) findViewById(R.id.editTextConfirmPass);
        editTexOTP = (EditText) findViewById(R.id.editTexOTP);
        buttonConfirmPassword = (Button) findViewById(R.id.buttonConfirmPassword);
        editTextPass.setTransformationMethod(new PasswordTransformationMethod());
        editTextConfirmPass.setTransformationMethod(new PasswordTransformationMethod());
        mail = getIntent().getStringExtra("Mail");
        btnConfirmPassword();
        resendOTP();
    }

    private void btnConfirmPassword(){
        buttonConfirmPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String otp = editTexOTP.getText().toString();
                String pass = editTextPass.getText().toString();
                String confirmPass = editTextConfirmPass.getText().toString();

                if(otp.isEmpty()){
                    editTexOTP.setError("Bạn chưa nhập mã OTP!");
                    editTexOTP.requestFocus();
                    return;
                }
                if (otp.length() != 6) {
                    editTexOTP.setError("Mã OTP phải có 6 số");
                    editTexOTP.requestFocus();
                    return;
                }
                if(pass.isEmpty()){
                    editTextPass.setError("Bạn chưa nhập mật khẩu mới");
                    editTextPass.requestFocus();
                    return;
                }
                if(confirmPass.isEmpty()){
                    editTextConfirmPass.setError("Bạn chưa xác nhận lại mật khẩu");
                    editTextConfirmPass.requestFocus();
                    return;
                }
               if(pass.isEmpty() && confirmPass.isEmpty()){
                    Toast.makeText(ResetPasswordActivity.this, "Vui lòng không để trống ô nào!", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (pass.length() < 6) {
                    editTextPass.setError("Mật khẩu phải có ít nhất 6 ký tự");
                    editTextPass.requestFocus();
                    return;
                }
                if(!pass.equals(confirmPass)){
                    Toast.makeText(ResetPasswordActivity.this, "Mật khẩu không trùng khớp, xin kiểm tra lại!", Toast.LENGTH_SHORT).show();
                    return;
                }

                buttonConfirmPassword.setEnabled(false);
                VerifyOtpRequest request = new VerifyOtpRequest(mail, otp, pass);
                Call<ApiResponse> call = apiService.verifyOtpAndResetPassword(request);

                call.enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        buttonConfirmPassword.setEnabled(true);
                        if(response.isSuccessful() && response.body() != null){
                            ApiResponse apiResponse = response.body();
                            if(apiResponse.isSuccess()){
                                Toast.makeText(ResetPasswordActivity.this, apiResponse.getMessage(), Toast.LENGTH_LONG).show();
                                startActivity(new Intent(ResetPasswordActivity.this, UpdatedPassword.class));
                            }
                            else{
                                Toast.makeText(ResetPasswordActivity.this, "Lỗi: " + response.message(), Toast.LENGTH_LONG).show();
                            }
                        }
                        else{
                            Toast.makeText(ResetPasswordActivity.this, "Lỗi: " + response.message(), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        buttonConfirmPassword.setEnabled(true);
                        Toast.makeText(ResetPasswordActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }
    private void resendOTP(){
        textViewResendOTP.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                textViewResendOTP.setEnabled(false);
                textViewResendOTP.setText("Đang gửi lại mã OTP");
                SendOtpRequest request = new SendOtpRequest(mail);
                Call<ApiResponse> call = apiService.sendOtp(request);
                call.enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        textViewResendOTP.setEnabled(true);
                        if(response.isSuccessful() && response.body() != null){
                            if(response.body().isSuccess()){
                                Toast.makeText(ResetPasswordActivity.this, "Mã OTP mới được gửi", Toast.LENGTH_SHORT).show();
                            }
                            else{
                                Toast.makeText(ResetPasswordActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        }
                        else{
                            Toast.makeText(ResetPasswordActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        textViewResendOTP.setEnabled(true);
                        textViewResendOTP.setText("Gửi lại mã OTP!");
                        Toast.makeText(ResetPasswordActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }
}
