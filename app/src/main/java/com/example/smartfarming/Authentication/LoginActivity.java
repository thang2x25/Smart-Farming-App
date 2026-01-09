package com.example.smartfarming.Authentication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.smartfarming.MainDashboard.MainActivity;
import com.example.smartfarming.R;
import com.example.smartfarming.WarningThreshold.MyApplication;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private EditText signInMail, signInPassword;
    private Button signInButton;
    private TextView notSignUp, forgotPassword;
    private CheckBox checkBox;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        auth = FirebaseAuth.getInstance();
        signInMail = findViewById(R.id.signInMail);
        signInPassword = findViewById(R.id.signInPassword);
        signInButton = findViewById(R.id.buttonSignIn);
        checkBox = findViewById(R.id.checkBox);
        notSignUp = findViewById(R.id.textviewSignUp);
        forgotPassword = findViewById(R.id.textViewForgotPass);
        signInPassword.setTransformationMethod(new PasswordTransformationMethod());
        restorePreferences();
        signIn();
        directToSignUp();
        forgotPassword();
    }
    private void signIn(){
                signInButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                String mail = signInMail.getText().toString();
                String password = signInPassword.getText().toString();
                if(mail.isEmpty() && password.isEmpty()){
                    Toast.makeText(LoginActivity.this, "Vui lòng nhập đầy đủ mail và mật khẩu vào ô trống!", Toast.LENGTH_LONG).show();
                    return;
                }
                else if(mail.isEmpty()){
                    Toast.makeText(LoginActivity.this, "Bạn chưa nhập Gmail!", Toast.LENGTH_SHORT).show();
                    return;
                }
                else if(password.isEmpty()){
                    Toast.makeText(LoginActivity.this, "Bạn chưa nhập mật khẩu", Toast.LENGTH_SHORT).show();
                    return;
                }
                else if(!mail.endsWith("@gmail.com") && !mail.endsWith("@yopmail.com")){
                    Toast.makeText(LoginActivity.this, "Bạn chưa nhập đúng định dạng Mail, hãy nhập lại!", Toast.LENGTH_LONG).show();
                    return;
                }
                else{
                    auth.signInWithEmailAndPassword(mail, password)
                            .addOnCompleteListener(LoginActivity.this, new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    if(task.isSuccessful()){
                                        Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                                        savePreferences(mail, password);
                                        MyApplication.startGlobalDialog();
                                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                                        finish();
                                    }
                                    else{
                                        try{
                                            throw task.getException();
                                        }
                                        catch (FirebaseAuthInvalidUserException e) {
                                            signInMail.setError("Tài khoản này đã bị cấm đăng nhập, hãy liên hệ quản trị viên!");
                                            signInMail.requestFocus();
                                        }
                                        catch (FirebaseAuthInvalidCredentialsException  e){
                                            signInPassword.setError("Mật khẩu không đúng, hãy kiểm tra lại!");
                                            signInPassword.requestFocus();
                                        }
                                        catch (Exception e) {
                                            Toast.makeText(LoginActivity.this, "Đăng nhập thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                }
                            });
                }
            }
        });
    }

    private void directToSignUp(){
        notSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
            }
        });
    }

    private void directToRestorePass(){
        forgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, ForgotPassword.class));
            }
        });
    }
    private void savePreferences(String username, String password) {
        SharedPreferences prefs = getSharedPreferences("Save", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("user1", username);
        editor.putString("pass1", password);
        editor.putBoolean("checked", checkBox.isChecked());
        editor.apply();
    }

    private void restorePreferences() {
        SharedPreferences prefs = getSharedPreferences("Save", MODE_PRIVATE);
        boolean checked = prefs.getBoolean("checked", false);
        if (checked) {
            signInMail.setText(prefs.getString("user1", ""));
            signInPassword.setText(prefs.getString("pass1", ""));
        }
        checkBox.setChecked(checked);
    }

    private void forgotPassword(){
        forgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, ForgotPassword.class));
            }
        });
    }
}