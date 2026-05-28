package com.mail.clabrobotcoding;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class LevelSelectionActivity extends AppCompatActivity {

    private PlayerManager playerManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level_selection);

        playerManager = new PlayerManager(this);
        refreshUI();
    }

    private void refreshUI() {
        playerManager.loadPlayerData();
        int unlockedLevel = playerManager.getUnlockedLevel();

        setupLevelCard(R.id.cardLevel1, R.id.ivLock1, 1, unlockedLevel);
        setupLevelCard(R.id.cardLevel2, R.id.ivLock2, 2, unlockedLevel);
        setupLevelCard(R.id.cardLevel3, R.id.ivLock3, 3, unlockedLevel);
    }

    private void setupLevelCard(int cardId, int iconId, int levelNum, int unlockedLevel) {
        MaterialCardView card = findViewById(cardId);
        ImageView icon = findViewById(iconId);

        if (levelNum > unlockedLevel) {
            // ล็อกด่าน
            card.setAlpha(0.5f);
            icon.setImageResource(android.R.drawable.ic_lock_idle_lock);
            card.setOnClickListener(v -> 
                Toast.makeText(this, "🔒 ต้องผ่านด่าน " + (levelNum - 1) + " ก่อนนะ!", Toast.LENGTH_SHORT).show()
            );
        } else {
            // ปลดล็อกแล้ว
            card.setAlpha(1.0f);
            icon.setImageResource(android.R.drawable.ic_media_play);
            card.setOnClickListener(v -> startLevel(levelNum));
        }
    }

    private void startLevel(int levelNum) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("SELECTED_LEVEL", levelNum);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUI(); // รีเฟรชสถานะด่านเมื่อกลับมาจากหน้าเกม
    }
}
