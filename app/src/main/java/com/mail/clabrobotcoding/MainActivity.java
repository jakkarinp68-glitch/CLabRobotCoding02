package com.mail.clabrobotcoding;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.style.BackgroundColorSpan;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private EditText etCodeInput;
    private Button btnRun, btnHint, btnSelectLevel;
    private TextView tvLevelTitle, tvPlayerName, tvPlayerXP;
    private GameView gameView;
    private ProgressBar energyBar;
    private TextView tvEnergy;
    private Robot robot;
    private LevelModel currentLevel;
    private Button btnNextLevel;
    private int levelStep = 1;
    private boolean hasAttemptedRun = false;
    private SoundManager soundManager;

    private GameController gameController;
    private LevelManager levelManager;
    private PlayerManager playerManager;

    private float currentFontSize = 14f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. ผูกตัวแปรกับ UI จาก XML
        etCodeInput = findViewById(R.id.etCodeInput);
        btnRun = findViewById(R.id.btnRun);
        btnHint = findViewById(R.id.btnHint);
        btnSelectLevel = findViewById(R.id.btnSelectLevel);
        tvLevelTitle = findViewById(R.id.tvLevelTitle);
        tvPlayerName = findViewById(R.id.tvPlayerName);
        tvPlayerXP = findViewById(R.id.tvPlayerXP);
        gameView = findViewById(R.id.gameView);
        energyBar = findViewById(R.id.energyBar);
        tvEnergy = findViewById(R.id.tvEnergy);
        btnNextLevel = findViewById(R.id.btnNextLevel);
        Button btnZoomIn = findViewById(R.id.btnZoomIn);
        Button btnZoomOut = findViewById(R.id.btnZoomOut);

        soundManager = new SoundManager(this);

        btnZoomIn.setOnClickListener(v -> {
            currentFontSize += 2f;
            if (currentFontSize > 30f) currentFontSize = 30f;
            etCodeInput.setTextSize(currentFontSize);
        });

        btnZoomOut.setOnClickListener(v -> {
            currentFontSize -= 2f;
            if (currentFontSize < 8f) currentFontSize = 8f;
            etCodeInput.setTextSize(currentFontSize);
        });

        // Initialize managers
        gameController = new GameController(this);
        levelManager = new LevelManager();
        playerManager = new PlayerManager(this);
        playerManager.setCallback((name, xp) -> {
            tvPlayerName.setText("Player: " + name);
            tvPlayerXP.setText("XP: " + xp);
        });
        playerManager.loadPlayerData(); // อัปเดต UI ทันทีหลังตั้ง callback

        // ตั้งค่า EditText ให้ดูเป็น Terminal
        etCodeInput.setBackgroundColor(Color.parseColor("#1E1E1E"));
        etCodeInput.setTextColor(Color.WHITE);
        etCodeInput.setPadding(20, 20, 20, 20);
        etCodeInput.addTextChangedListener(new CodeHighlighter());

        loadLevel(levelStep);

        // 3. ปุ่ม Run
        btnRun.setOnClickListener(v -> runCode());

        // 4. ปุ่ม AI Hint
        btnHint.setOnClickListener(v -> {
            if (!hasAttemptedRun) {
                Toast.makeText(this, "🤖 ลองเขียนโค้ดและกด RUN สักครั้งก่อนขอคำใบ้นะ!", Toast.LENGTH_LONG).show();
                return;
            }
            String currentCode = etCodeInput.getText().toString();
            String message = gameController.getHint(currentCode, robot, currentLevel);
            showHintDialog(message);
        });

        // 5. ปุ่ม Next Level
        btnNextLevel.setOnClickListener(v -> goToNextLevel());
        btnNextLevel.setVisibility(View.GONE);

        // 6. ปุ่มเลือกด่าน
        btnSelectLevel.setOnClickListener(v -> showLevelSelectorDialog());
    }

    private void showLevelSelectorDialog() {
        String[] levels = {"Level 1: Basic Path", "Level 2: The Boss", "Level 3: The Maze Boss"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Level")
               .setItems(levels, (dialog, which) -> {
                   levelStep = which + 1;
                   loadLevel(levelStep);
               })
               .show();
    }

    private void goToNextLevel() {
        if (levelStep < levelManager.getMaxLevels()) {
            levelStep++;
            loadLevel(levelStep);
        } else {
            Toast.makeText(this, "🎉 You've completed all levels!", Toast.LENGTH_LONG).show();
        }
        btnNextLevel.setVisibility(View.GONE);
    }

    private void loadLevel(int levelNum) {
        hasAttemptedRun = false; // รีเซ็ตสถานะเมื่อเปลี่ยนด่าน
        tvLevelTitle.setText(levelManager.getLevelTitle(levelNum));
        currentLevel = levelManager.getLevel(levelNum);
        robot = new Robot(0, 0);
        etCodeInput.setText(levelManager.getLevelCodeTemplate(levelNum));

        // ตั้งค่าพลังงานเริ่มต้นให้หุ่นยนต์ตามด่าน
        robot.setEnergy(currentLevel.getMaxEnergy());
        energyBar.setMax(currentLevel.getMaxEnergy());

        gameView.setData(currentLevel, robot);
        updateEnergyDisplay();
    }

    private void runCode() {
        if (gameController.isExecuting()) return;

        hasAttemptedRun = true; // บันทึกว่ามีการกดรันแล้ว

        String fullCode = etCodeInput.getText().toString();
        gameController.setRobot(robot);
        gameController.setCurrentLevel(currentLevel);
        gameController.runCode(fullCode);
    }

    // --- Methods for GameController to call back ---

    public void showErrorMessage(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    public void refreshGameUI() {
        gameView.invalidate();
        updateEnergyDisplay();
    }

    public void setRunButtonEnabled(boolean enabled) {
        btnRun.setEnabled(enabled);
    }

    public void playGameSound(String type) {
        switch (type) {
            case "move": soundManager.playMove(); break;
            case "attack": soundManager.playAttack(); break;
            case "win": soundManager.playWin(); break;
        }
    }

    public void onLevelComplete() {
        showWinDialog();
    }

    private BackgroundColorSpan highlightSpan = new BackgroundColorSpan(Color.parseColor("#442ECC71")); // สีเขียวโปร่งแสง

    public void highlightLine(int index) {
        String text = etCodeInput.getText().toString();
        String[] lines = text.split("\n");
        
        if (index < 0 || index >= lines.length) return;

        // ล้างสีเก่า
        etCodeInput.getText().removeSpan(highlightSpan);

        // คำนวณตำแหน่งเริ่มต้นและสิ้นสุดของบรรทัด
        int startPos = 0;
        for (int i = 0; i < index; i++) {
            startPos += lines[i].length() + 1; // +1 สำหรับ \n
        }
        int endPos = startPos + lines[index].length();

        // ตรวจสอบขอบเขตป้องกัน Error
        if (startPos < text.length() && endPos <= text.length()) {
            etCodeInput.getText().setSpan(highlightSpan, startPos, endPos, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    public void clearHighlight() {
        etCodeInput.getText().removeSpan(highlightSpan);
    }

    public void updateEnergyDisplay() {
        if (robot == null || currentLevel == null) return;
        int energy = robot.getEnergy();
        int maxEnergy = currentLevel.getMaxEnergy();
        energyBar.setProgress(energy);
        tvEnergy.setText(energy + "/" + maxEnergy);
    }

    private void showHintDialog(String message) {
        new AlertDialog.Builder(this).setTitle("AI Mentor").setMessage(message)
                .setPositiveButton("ตกลง", (d, id) -> d.dismiss()).show();
    }

    private void showWinDialog() {
        int earnedXP = (currentLevel instanceof BossLevel) ? 100 : 50;
        if (playerManager != null) {
            playerManager.addXP(earnedXP);
        }

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("🎉 MISSION COMPLETE!")
                .setMessage("ยินดีด้วย! คุณได้รับ " + earnedXP + " XP")
                .setPositiveButton("ไปด่านถัดไป", (d, w) -> btnNextLevel.setVisibility(View.VISIBLE))
                .setNegativeButton("เล่นใหม่", (d, w) -> recreate())
                .show();
    }
}
