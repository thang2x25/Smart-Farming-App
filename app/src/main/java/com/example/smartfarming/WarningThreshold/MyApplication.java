package com.example.smartfarming.WarningThreshold;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import java.lang.ref.WeakReference;

public class MyApplication extends Application implements Application.ActivityLifecycleCallbacks {

    private static WeakReference<Activity> currentActivityRef;
    private static GlobalDialog globalDialog;
    private static boolean isDialogStarted = false;
    private static MyApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        registerActivityLifecycleCallbacks(this);
        instance = this;
        // KHÔNG khởi tạo GlobalDialog ở đây nữa
    }

    public static Context getAppContext() {
        return instance.getApplicationContext();
    }

    // Thêm method này để bật dialog sau khi đăng nhập
    public static void startGlobalDialog() {
        if (!isDialogStarted) {
            globalDialog = new GlobalDialog(MyApplication.getAppContext());
            globalDialog.start();
            isDialogStarted = true;
        }
    }

    // Thêm method này để tắt dialog khi đăng xuất
    public static void stopGlobalDialog() {
        if (globalDialog != null) {
            // Có thể thêm logic cleanup ở đây nếu cần
            isDialogStarted = false;
        }
    }

    public static Activity getCurrentActivity() {
        return currentActivityRef == null ? null : currentActivityRef.get();
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        currentActivityRef = new WeakReference<>(activity);
    }

    @Override
    public void onActivityResumed(Activity activity) {
        currentActivityRef = new WeakReference<>(activity);
    }

    @Override public void onActivityPaused(Activity activity) { }
    @Override public void onActivityStarted(Activity activity) { }
    @Override public void onActivityStopped(Activity activity) { }
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }
    @Override public void onActivityDestroyed(Activity activity) { }
}