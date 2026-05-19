package com.mail.clabrobotcoding;

import android.content.Context;
import android.widget.Toast;

public class UIManager {
    private Context context;

    public UIManager(Context context) {
        this.context = context;
    }

    public void showToast(String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    public void showLongToast(String message) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }

    // Additional UI management methods can be added here
}
