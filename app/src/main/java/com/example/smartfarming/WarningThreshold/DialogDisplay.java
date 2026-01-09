package com.example.smartfarming.WarningThreshold;

import android.app.Activity;
import android.app.AlertDialog;

public class DialogDisplay {

    private static AlertDialog currentDialog = null;

    public static void showGlobalDialog(String message) {
        Activity activity = MyApplication.getCurrentActivity();
        if (activity == null) return;

        // Nếu activity đã chết → không hiển thị dialog
        if (activity.isFinishing() || activity.isDestroyed()) return;

        if (currentDialog != null && currentDialog.isShowing()) return;

        activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;

            AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                    .setTitle("                  CẢNH BÁO")
                    .setMessage(message)
                    .setPositiveButton("OK", (dialog, which) -> {
                        currentDialog = null;
                    });

            currentDialog = builder.show();
        });
    }

    // Gọi hàm này nếu muốn đóng dialog thủ công khi Activity thay đổi
    public static void dismissCurrentDialog() {
        if (currentDialog != null && currentDialog.isShowing()) {
            currentDialog.dismiss();
        }
        currentDialog = null;
    }
}
