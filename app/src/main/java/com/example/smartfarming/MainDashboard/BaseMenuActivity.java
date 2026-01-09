package com.example.smartfarming.MainDashboard;

import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.smartfarming.Authentication.LoginActivity;
import com.example.smartfarming.R;
import com.example.smartfarming.Setting.SettingActivity;
import com.example.smartfarming.Chart.StatusActivity;
import com.example.smartfarming.WarningThreshold.MyApplication;
import com.google.firebase.auth.FirebaseAuth;

import java.lang.reflect.Method;

public class BaseMenuActivity extends AppCompatActivity {
    FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_items, menu);
        return true;
    }

    @Override
    public boolean onMenuOpened(int featureId, Menu menu) {
        if (menu != null) {
            if ("MenuBuilder".equals(menu.getClass().getSimpleName())) {
                try {
                    Method m = menu.getClass().getDeclaredMethod(
                            "setOptionalIconsVisible", Boolean.TYPE);
                    m.setAccessible(true);
                    m.invoke(menu, true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return super.onMenuOpened(featureId, menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if(id == R.id.environment){
            if(!(this instanceof StatusActivity)){
                startActivity(new Intent(this, StatusActivity.class));
            }
            return true;
        }
        else if(id == R.id.plant){
            if(!(this instanceof MainActivity)){
                startActivity(new Intent(this, MainActivity.class));
            }
            return true;
        }
        else if(id == R.id.settings){
            if(!(this instanceof SettingActivity)){
                startActivity(new Intent(this, SettingActivity.class));
            }
            return true;
        }
        else if(id == R.id.logout){
            firebaseAuth.signOut();
            MyApplication.stopGlobalDialog();
            startActivity(new Intent(this, LoginActivity.class));
            Toast.makeText(this, "Đăng xuất thành công!", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
