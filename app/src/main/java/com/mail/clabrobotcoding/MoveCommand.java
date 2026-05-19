package com.mail.clabrobotcoding;

public class MoveCommand extends BaseCommand {
    public MoveCommand() {
        super("MOVE FORWARD"); // เรียกคอนสตรัคเตอร์ของ BaseCommand เพื่อกำหนดชื่อคำสั่ง
    }

    @Override
    public void execute(Robot robot, LevelModel level) {
        int nextX = robot.getX();
        int nextY = robot.getY();

        // เดินตามทิศที่หันอยู่
        switch (robot.getDirection()) {
            case 0: nextY++; break; // NORTH
            case 1: nextX++; break; // EAST
            case 2: nextY--; break; // SOUTH
            case 3: nextX--; break; // WEST
        }

        if (level.isValidMove(nextX, nextY)) {
            robot.setX(nextX);
            robot.setY(nextY);
        }
    }
}
