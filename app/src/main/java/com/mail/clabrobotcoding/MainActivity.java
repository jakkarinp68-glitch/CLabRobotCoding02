package com.mail.clabrobotcoding;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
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
        Button btnStep = findViewById(R.id.btnStep);

        // Quick Command Buttons
        findViewById(R.id.btnQuickMove).setOnClickListener(v -> insertCodeSnippet("moveForward();\n"));
        findViewById(R.id.btnQuickLeft).setOnClickListener(v -> insertCodeSnippet("turnLeft();\n"));
        findViewById(R.id.btnQuickRight).setOnClickListener(v -> insertCodeSnippet("turnRight();\n"));
        findViewById(R.id.btnQuickAttack).setOnClickListener(v -> insertCodeSnippet("attack();\n"));
        findViewById(R.id.btnQuickFor).setOnClickListener(v -> insertCodeSnippet("for(int i=0; i<3; i++) {\n  \n}\n"));
        findViewById(R.id.btnQuickBrace).setOnClickListener(v -> insertCodeSnippet("{}"));
        findViewById(R.id.btnQuickSemicolon).setOnClickListener(v -> insertCodeSnippet(";"));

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
            tvPlayerName.setText("CPE-Trainee: " + name);
            tvPlayerXP.setText("Score: " + xp);
        });
        playerManager.loadPlayerData(); // อัปเดต UI ทันทีหลังตั้ง callback

        // ตั้งค่า EditText ให้ดูเป็น Terminal
        etCodeInput.setBackgroundColor(Color.parseColor("#1E1E1E"));
        etCodeInput.setTextColor(Color.WHITE);
        etCodeInput.setPadding(20, 20, 20, 20);
        etCodeInput.addTextChangedListener(new CodeHighlighter());

        loadLevel(levelStep);

        // เช็คว่ามีด่านที่เลือกมาจากหน้า LevelSelection หรือไม่
        if (getIntent().hasExtra("SELECTED_LEVEL")) {
            levelStep = getIntent().getIntExtra("SELECTED_LEVEL", 1);
            loadLevel(levelStep);
        }

        // 3. ปุ่ม Run
        btnRun.setOnClickListener(v -> runCode());

        // ปุ่ม Step
        btnStep.setOnClickListener(v -> {
            String currentCode = etCodeInput.getText().toString();
            gameController.stepCode(currentCode);
        });

        // 4. ปุ่ม AI Hint
        btnHint.setOnClickListener(v -> {
            if (!hasAttemptedRun) {
                Toast.makeText(this, "🎓 ลองเขียนโค้ดและกด RUN สักครั้งก่อนขอคำใบ้จากรุ่นพี่นะ!", Toast.LENGTH_LONG).show();
                return;
            }
            String currentCode = etCodeInput.getText().toString();
            String message = gameController.getHint(currentCode, robot, currentLevel);
            showHintDialog(message);
        });

        // 5. ปุ่ม Next Level
        btnNextLevel.setOnClickListener(v -> finish()); // ปิดหน้านี้เพื่อกลับไปหน้าเลือกด่าน
        btnNextLevel.setVisibility(View.GONE);

        // 6. ปุ่มเลือกด่าน
        btnSelectLevel.setOnClickListener(v -> showLevelSelectorDialog());
    }

    private void showLevelSelectorDialog() {
        saveCurrentCode();
        finish(); // ปิดหน้าเกมเพื่อกลับไปหน้าเลือกด่านหลัก
    }

    private void saveCurrentCode() {
        if (playerManager != null && etCodeInput != null) {
            playerManager.saveLevelCode(levelStep, etCodeInput.getText().toString());
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveCurrentCode();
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

        // โหลดโค้ดที่บันทึกไว้ ถ้าไม่มีให้ใช้ Template
        String savedCode = playerManager.loadLevelCode(levelNum);
        if (savedCode != null && !savedCode.isEmpty()) {
            etCodeInput.setText(savedCode);
        } else {
            etCodeInput.setText(levelManager.getLevelCodeTemplate(levelNum));
        }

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

    public void triggerScreenShake(int duration) {
        gameView.triggerShake(duration);
    }

    public void showDamageEffect(int x, int y, int amount) {
        gameView.showDamage(x, y, amount);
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

    private void insertCodeSnippet(String snippet) {
        int start = etCodeInput.getSelectionStart();
        int end = etCodeInput.getSelectionEnd();
        etCodeInput.getText().replace(Math.max(start, 0), Math.max(end, 0), snippet);
    }

    public void updateEnergyDisplay() {
        if (robot == null || currentLevel == null) return;
        int energy = robot.getEnergy();
        int maxEnergy = currentLevel.getMaxEnergy();
        energyBar.setProgress(energy);
        tvEnergy.setText(energy + "/" + maxEnergy);
    }

    private void showHintDialog(String message) {
        new AlertDialog.Builder(this).setTitle("🎓 PSRU CodingLab").setMessage(message)
                .setPositiveButton("ตกลงครับ/ค่ะ", (d, id) -> d.dismiss()).show();
    }

    private void showWinDialog() {
        int earnedXP = (currentLevel instanceof BossLevel) ? 100 : 50;
        
        // 1. นับจำนวนบรรทัดจริงๆ (ลบคอมเมนต์และบรรทัดว่าง)
        String fullCode = etCodeInput.getText().toString();
        String[] allLines = fullCode.split("\n");
        int lineCount = 0;
        boolean usedLoop = false;
        for (String line : allLines) {
            String codeOnly = line.replaceAll("//.*", "").trim();
            if (!codeOnly.isEmpty()) {
                lineCount++;
                if (codeOnly.contains("for")) usedLoop = true;
            }
        }

        // 2. คำนวณเปอร์เซ็นต์พลังงานที่เหลือ
        double energyLeftPercent = (double) robot.getEnergy() / currentLevel.getMaxEnergy();
        int bestCount = levelManager.getBestLineCount(levelStep);
        
        String grade;
        String message;
        
        // 3. ระบบประเมินอัจฉริยะ (Smart Evaluation)
        boolean loopRequirementMet = usedLoop || (levelStep == 1);

        if (loopRequirementMet && lineCount <= bestCount && energyLeftPercent >= 0.4) {
            grade = "A+ (Master Engineer)";
            message = "เทพขิงๆ! น้องเขียนโค้ดได้สมบูรณ์แบบ ทั้งสั้น ฉลาด และประหยัดพลังงาน";
            earnedXP += 100; // โบนัสพิเศษ A+
        } else if (loopRequirementMet && lineCount <= bestCount + 2) {
            grade = "A (Advanced)";
            message = "ยอดเยี่ยมมาก! " + (levelStep == 1 ? "น้องเริ่มต้นได้ดีมาก เขียนโค้ดได้ถูกต้องและแม่นยำ" : "การใช้ Loop ช่วยให้โค้ดน้องดูเป็นมืออาชีพสุดๆ");
            earnedXP += 50; 
        } else if (lineCount <= bestCount + 3) {
            grade = "B (Competent)";
            message = "ทำได้ดีแล้วครับ! " + (levelStep == 1 ? "ลองท้าทายตัวเองด้วยการเขียนให้สั้นกว่านี้ดูนะ" : "ลองฝึกใช้ For Loop เพื่อลดจำนวนบรรทัดลงอีกนิดนะ");
        } else {
            grade = "C (Beginner)";
            message = "ผ่านด่านได้สำเร็จ! แต่ลองหาวิธีที่เขียนโค้ดให้สั้นลงดูนะ วิศวกรที่ดีต้องเน้นประสิทธิภาพ";
        }

        if (playerManager != null) {
            playerManager.addXP(earnedXP);
            playerManager.unlockNextLevel(levelStep);
        }

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("🎉 ภารกิจสำเร็จ! เกรดที่ได้: " + grade)
                .setMessage(message + "\n\nคะแนนที่ได้รับ: " + earnedXP + " XP")
                .setPositiveButton(levelStep == 3 ? "รับใบประกาศนียบัตร 🎓" : "กลับหน้าเลือกด่าน", (d, w) -> {
                    if (levelStep == 3) {
                        Intent intent = new Intent(this, CertificateActivity.class);
                        startActivity(intent);
                    }
                    finish();
                })
                .setNegativeButton("เล่นใหม่เพื่อเอาเกรด A", (d, w) -> recreate())
                .show();
    }
}
