package com.mail.clabrobotcoding;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class TutorialActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutorial);

        Button btnStartGame = findViewById(R.id.btnStartGame);

        btnStartGame.setOnClickListener(v -> {
            // ไปหน้าเลือกด่าน
            Intent intent = new Intent(TutorialActivity.this, LevelSelectionActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
