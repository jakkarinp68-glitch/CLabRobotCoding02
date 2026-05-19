package com.mail.clabrobotcoding;

public class Robot {
    private int x, y;
    // ทิศทาง: 0=NORTH, 1=EAST, 2=SOUTH, 3=WEST
    private int direction = 0; // เริ่มต้นหันไปทาง NORTH
    private int energy = 500; // พลังงานเริ่มต้น (เพิ่มเป็น 500 เพื่อให้พอสำหรับด่านเขาวงกต)

    public Robot(int startX, int startY) {
        this.x = startX;
        this.y = startY;
    }

    // เมธอดเลี้ยวขวา (ตามเข็มนาฬิกา)
    public void turnRight() {
        direction = (direction + 1) % 4;
    }

    // เมธอดเลี้ยวซ้าย (ทวนเข็มนาฬิกา)
    public void turnLeft() {
        direction = (direction + 3) % 4;
    }

    public void moveForward(LevelModel level) {
        int nextX = x;
        int nextY = y;

        // คำนวณพิกัดถัดไปตามทิศทางที่หันอยู่
        if (direction == 0) nextY++;      // NORTH
        else if (direction == 1) nextX++; // EAST
        else if (direction == 2) nextY--; // SOUTH
        else if (direction == 3) nextX--; // WEST

        if (level.isValidMove(nextX, nextY)) {
            x = nextX;
            y = nextY;
        }
    }

    // Getter สำหรับดึงทิศทางไปแสดงผล (เป็นตัวหนังสือ)
    public String getDirectionString() {
        String[] dirs = {"NORTH", "EAST", "SOUTH", "WEST"};
        return dirs[direction];
    }
    public int getDirection() { return direction; }
    public void setDirection(int dir) { this.direction = (dir + 4) % 4; } // ป้องกันค่าติดลบ

    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public void useEnergy(int amount) {
        energy -= amount;
    }

    public void setEnergy(int energy) {
        this.energy = energy;
    }

    public int getEnergy() { return energy; }
}
