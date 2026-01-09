package com.example.smartfarming.Setting;

import android.os.Bundle;

import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.smartfarming.MainDashboard.BaseMenuActivity;
import com.example.smartfarming.R;
import com.example.smartfarming.Setting.ControlActuators.ControlActuators;
import com.example.smartfarming.Setting.NodeInformation.NodeInformation;
import com.example.smartfarming.Setting.UserManagement.UserMangement;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class SettingActivity extends BaseMenuActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_Navigation);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment fragmentSetting;
            int id = item.getItemId();

            if (id == R.id.controlActuators) {
                fragmentSetting = new ControlActuators();
            } else if (id == R.id.nodeSettings) {
                fragmentSetting = new NodeInformation();
            } else if (id == R.id.userManagement) {
                fragmentSetting = new UserMangement();
            } else {
                return false;
            }

            selectFragment(fragmentSetting);
            return true;
        });
        if (savedInstanceState == null) {
            bottomNavigationView.setSelectedItemId(R.id.controlActuators);
        }
    }

    private void selectFragment(Fragment fragment){
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frameLayout, fragment);
        fragmentTransaction.commit();
    }

}
