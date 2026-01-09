package com.example.smartfarming.Authentication;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.smartfarming.Model.s.User;
import com.example.smartfarming.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class SignUpActivity extends AppCompatActivity {
    private FirebaseAuth auth;
    private EditText signUpUsername, signUpMail, signUpPassword;
    private Button signUpButton;
    private TextView alreadyLogin;
    DatabaseReference myRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_sign_up);
        auth = FirebaseAuth.getInstance();
        signUpUsername = findViewById(R.id.signUpUsername);
        signUpMail = findViewById(R.id.signUpMail);
        signUpPassword = findViewById(R.id.signUpPassword);
        signUpButton = findViewById(R.id.buttonSignUp);
        alreadyLogin = findViewById(R.id.textviewAlreadySignIn);
        signUpPassword.setTransformationMethod(new PasswordTransformationMethod());
        signUp();
        directToLogin();
    }

    private void signUp(){
        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String mail = signUpMail.getText().toString();
                String password = signUpPassword.getText().toString();
                String username = signUpUsername.getText().toString();
                if(username.isEmpty() && mail.isEmpty() && password.isEmpty()){
                    Toast.makeText(SignUpActivity.this, "Vui lòng nhập đầy đủ mail và mật khẩu vào ô trống!", Toast.LENGTH_LONG).show();
                    return;
                }
                else if(mail.isEmpty()){
                    Toast.makeText(SignUpActivity.this, "Bạn chưa nhập Mail!", Toast.LENGTH_SHORT).show();
                    return;
                }
                else if(password.isEmpty()){
                    Toast.makeText(SignUpActivity.this, "Bạn chưa nhập mật khẩu", Toast.LENGTH_SHORT).show();
                    return;
                }
                else if(username.isEmpty()){
                    Toast.makeText(SignUpActivity.this, "Bạn chưa nhập tên của bạn", Toast.LENGTH_SHORT).show();
                }
//                else if(!mail.endsWith("@gmail.com")){
//                    Toast.makeText(SignUpActivity.this, "Bạn chưa nhập đúng định dạng GMail, hãy nhập lại!", Toast.LENGTH_LONG).show();
//                    return;
//                }
                else{
                    auth.createUserWithEmailAndPassword(mail, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if(task.isSuccessful()){
                                Toast.makeText(SignUpActivity.this, "Đăng ký tài khoản thành công!", Toast.LENGTH_SHORT).show();
                                FirebaseDatabase database = FirebaseDatabase.getInstance();
                                myRef = database.getReference("authUsers");
                                if(auth.getCurrentUser() != null){
                                    long creationTimeLong = auth.getCurrentUser().getMetadata().getCreationTimestamp();
                                    long lastSignInTimeLong = auth.getCurrentUser().getMetadata().getLastSignInTimestamp();
                                    Date creationDate = new Date(creationTimeLong);
                                    Date lastSignInDate = new Date(lastSignInTimeLong);
                                    SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.ENGLISH);
                                    sdf.setTimeZone(TimeZone.getTimeZone("GMT"));

                                    String creationTime = sdf.format(creationDate);
                                    String lastSignInTime = sdf.format(creationDate);
                                    Boolean isAdmin = false;
                                    Boolean status = true;
                                    User user = new User(
                                            username,
                                            auth.getCurrentUser().getEmail(),
                                            isAdmin,
                                            status,
                                            creationTime,
                                            lastSignInTime
                                    );
                                    myRef.child(auth.getCurrentUser().getUid()).setValue(user);
                                }
                                startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
                                finish();
                            }
                            else{
                                try{
                                    throw task.getException();
                                }
                                catch (FirebaseAuthUserCollisionException e) {
                                    signUpMail.setError("Mail đã tồn tại, hãy kiểm tra lại!");
                                    signUpMail.requestFocus();
                                }
                                catch (FirebaseAuthInvalidCredentialsException e){
                                    signUpMail.setError("Thông tin xác thực không đúng, hãy kiểm tra lại!");
                                    signUpMail.requestFocus();
                                }
                                catch (Exception e) {
                                    Toast.makeText(SignUpActivity.this, "Đăng ký thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            }
                        }
                    });
                }
            }
        });
    }

    private void directToLogin(){
        alreadyLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
            }
        });
    }
}