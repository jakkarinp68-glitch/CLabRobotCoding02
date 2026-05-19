package com.mail.clabrobotcoding;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername;
    private Button btnLogin;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etLoginUsername);
        btnLogin = findViewById(R.id.btnLogin);
        prefs = getSharedPreferences("PlayerStats", MODE_PRIVATE);

        // เช็คว่าเคยล็อกอินหรือยัง
        String savedName = prefs.getString("name", "");
        if (!savedName.isEmpty()) {
            etUsername.setText(savedName);
        }

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();

            if (username.isEmpty()) {
                Toast.makeText(this, "กรุณาใส่ชื่อของคุณ", Toast.LENGTH_SHORT).show();
                return;
            }

            // บันทึกชื่อไว้
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("name", username);
            editor.apply();

            Intent intent = new Intent(LoginActivity.this, TutorialActivity.class);
            startActivity(intent);
            finish(); // ปิดหน้าล็อกอิน
        });
    }
}
