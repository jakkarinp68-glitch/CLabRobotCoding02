package com.mail.clabrobotcoding;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class CertificateActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_certificate);

        PlayerManager playerManager = new PlayerManager(this);
        
        TextView tvName = findViewById(R.id.tvCertPlayerName);
        TextView tvScore = findViewById(R.id.tvCertScore);
        Button btnFinish = findViewById(R.id.btnFinish);

        tvName.setText(playerManager.getPlayerName());
        tvScore.setText("คะแนนรวม: " + playerManager.getPlayerXP() + " XP");

        btnFinish.setOnClickListener(v -> {
            // ล้างข้อมูลทั้งหมดเพื่อเตรียมพร้อมสำหรับคนใหม่
            playerManager.resetProgress();
            
            // กลับไปหน้า Login
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
