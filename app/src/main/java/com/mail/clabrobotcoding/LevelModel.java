package com.mail.clabrobotcoding;

public class LevelModel {
    protected int[][] grid; // 0 = ทางว่าง, 1 = กำแพง
    protected int width, height;
    protected int goalX, goalY;
    protected int maxEnergy = 100; // พลังงานสูงสุดที่กำหนดให้ในด่านนี้

    public LevelModel(int width, int height, int goalX, int goalY, int maxEnergy) {
        this.width = width;
        this.height = height;
        this.goalX = goalX;
        this.goalY = goalY;
        this.maxEnergy = maxEnergy;
        this.grid = new int[width][height]; // สร้างแผนที่ว่างเปล่า
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public void addWall(int x, int y) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            grid[x][y] = 1;
        }
    }

    public int[][] getGrid() {
        return grid;
    }

    // ตรวจสอบว่าตำแหน่ง (x, y) เดินไปได้หรือไม่
    public boolean isValidMove(int x, int y) {
        // 1. เช็คว่าไม่หลุดออกนอกขอบแผนที่
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return false;
        }
        // 2. เช็คว่าไม่ชนกำแพง (ถ้าในอนาคตคุณใส่กำแพง)
        return grid[x][y] == 0;
    }

    // ตรวจสอบว่าถึงเป้าหมายหรือยัง
    public boolean isGoalReached(int x, int y) {
        return (x == goalX && y == goalY);
    }
}
