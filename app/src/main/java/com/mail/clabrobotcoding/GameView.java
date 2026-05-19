package com.mail.clabrobotcoding;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

public class GameView extends View {
    private LevelModel level;
    private Robot robot;
    private Paint paintGrid = new Paint();
    private Paint paintRobot = new Paint();

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paintGrid.setColor(Color.LTGRAY);
        paintGrid.setStyle(Paint.Style.STROKE);
        paintGrid.setStrokeWidth(2f);

        paintRobot.setColor(Color.BLUE);
        paintRobot.setStyle(Paint.Style.FILL);
    }

    public void setData(LevelModel level, Robot robot) {
        this.level = level;
        this.robot = robot;
        invalidate(); // สั่งให้วาดใหม่เมื่อข้อมูลเปลี่ยน
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (level == null || robot == null) return;

        int cellSize = getWidth() / level.width;

        // 1. วาดพื้น (Floor)
        Paint paintFloor = new Paint();
        paintFloor.setColor(Color.parseColor("#ECF0F1"));
        canvas.drawRect(0, 0, getWidth(), level.height * cellSize, paintFloor);

        // 2. วาดตาราง (Grid)
        paintGrid.setColor(Color.parseColor("#BDC3C7"));
        for (int i = 0; i <= level.width; i++) {
            canvas.drawLine(i * cellSize, 0, i * cellSize, level.height * cellSize, paintGrid);
        }
        for (int j = 0; j <= level.height; j++) {
            canvas.drawLine(0, j * cellSize, level.width * cellSize, j * cellSize, paintGrid);
        }

        // 3. วาดกำแพง (Walls) - ให้ดูมีมิติ
        Paint paintWall = new Paint();
        paintWall.setColor(Color.parseColor("#34495E"));
        Paint paintWallEdge = new Paint();
        paintWallEdge.setColor(Color.parseColor("#2C3E50"));
        paintWallEdge.setStyle(Paint.Style.STROKE);
        paintWallEdge.setStrokeWidth(4f);

        int[][] grid = level.getGrid();
        for (int x = 0; x < level.width; x++) {
            for (int y = 0; y < level.height; y++) {
                if (grid[x][y] == 1) {
                    float left = x * cellSize;
                    float top = (level.height - 1 - y) * cellSize;
                    float right = (x + 1) * cellSize;
                    float bottom = (level.height - y) * cellSize;
                    canvas.drawRect(left, top, right, bottom, paintWall);
                    canvas.drawRect(left + 4, top + 4, right - 4, bottom - 4, paintWallEdge);
                }
            }
        }

        // 4. วาดจุดเป้าหมาย (Goal) - เป็นแท่นสีทอง
        Paint paintGoal = new Paint();
        paintGoal.setColor(Color.parseColor("#F1C40F"));
        float goalLeft = level.goalX * cellSize + 10;
        float goalTop = (level.height - 1 - level.goalY) * cellSize + 10;
        float goalRight = (level.goalX + 1) * cellSize - 10;
        float goalBottom = (level.height - level.goalY) * cellSize - 10;
        canvas.drawRect(goalLeft, goalTop, goalRight, goalBottom, paintGoal);

        // 5. วาดตัวหุ่นยนต์ (Robot) - ให้ดูเป็นตัวตนมากขึ้น
        float centerX = robot.getX() * cellSize + (cellSize / 2f);
        float centerY = (level.height - 1 - robot.getY()) * cellSize + (cellSize / 2f);
        float robotSize = cellSize / 2.5f;

        // ตัวหุ่นยนต์ (สี่เหลี่ยมโค้ง)
        Paint pBody = new Paint();
        pBody.setColor(Color.parseColor("#3498DB"));
        canvas.drawRoundRect(centerX - robotSize, centerY - robotSize, centerX + robotSize, centerY + robotSize, 15, 15, pBody);

        // หัวหุ่นยนต์
        Paint pHead = new Paint();
        pHead.setColor(Color.parseColor("#2980B9"));
        canvas.drawCircle(centerX, centerY - robotSize/1.5f, robotSize/1.5f, pHead);

        // ลูกตา (สีขาว)
        Paint pEye = new Paint();
        pEye.setColor(Color.WHITE);
        canvas.drawCircle(centerX - robotSize/3, centerY - robotSize/1.5f, robotSize/5, pEye);
        canvas.drawCircle(centerX + robotSize/3, centerY - robotSize/1.5f, robotSize/5, pEye);

        // 6. วาดทิศทาง (Arrow)
        Paint directionPaint = new Paint();
        directionPaint.setColor(Color.parseColor("#E74C3C"));
        directionPaint.setStrokeWidth(8f);
        directionPaint.setStrokeCap(Paint.Cap.ROUND);

        float arrowX = centerX;
        float arrowY = centerY;
        float length = cellSize / 3f;

        if (robot.getDirection() == 0) arrowY -= length;      // NORTH
        else if (robot.getDirection() == 1) arrowX += length; // EAST
        else if (robot.getDirection() == 2) arrowY += length; // SOUTH
        else if (robot.getDirection() == 3) arrowX -= length; // WEST
        canvas.drawLine(centerX, centerY, arrowX, arrowY, directionPaint);

        // 7. ส่วนวาดบอสและหลอดเลือด
        if (level instanceof BossLevel) {
            BossLevel bossLevel = (BossLevel) level;
            float bossX = bossLevel.goalX * cellSize;
            float bossY = (level.height - 1 - bossLevel.goalY) * cellSize;

            // ตัวบอส (ปีศาจสีแดง)
            Paint paintBoss = new Paint();
            paintBoss.setColor(Color.parseColor("#C0392B"));
            canvas.drawRect(bossX + 15, bossY + 15, bossX + cellSize - 15, bossY + cellSize - 15, paintBoss);
            
            // เขาบอส
            Paint pHorn = new Paint();
            pHorn.setColor(Color.BLACK);
            canvas.drawCircle(bossX + cellSize/4, bossY + 15, 10, pHorn);
            canvas.drawCircle(bossX + 3*cellSize/4, bossY + 15, 10, pHorn);

            // หลอดเลือดบอส
            Paint paintBarBg = new Paint();
            paintBarBg.setColor(Color.parseColor("#BDC3C7"));
            canvas.drawRect(bossX, bossY - 30, bossX + cellSize, bossY - 15, paintBarBg);

            Paint paintHP = new Paint();
            paintHP.setColor(Color.parseColor("#2ECC71"));
            float hpPercent = (float) bossLevel.getBossHP() / bossLevel.getMaxHP();
            canvas.drawRect(bossX, bossY - 30, bossX + (cellSize * hpPercent), bossY - 15, paintHP);
        }
    }

}
