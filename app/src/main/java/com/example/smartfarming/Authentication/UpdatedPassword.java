package com.example.smartfarming.Authentication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartfarming.R;

public class UpdatedPassword extends AppCompatActivity {

    private Button buttonDirectToLogin;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_updated_password);
        buttonDirectToLogin = (Button) findViewById(R.id.buttonDirectToLogin);
        buttonDirectToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(UpdatedPassword.this, LoginActivity.class));
            }
        });
    }
}
