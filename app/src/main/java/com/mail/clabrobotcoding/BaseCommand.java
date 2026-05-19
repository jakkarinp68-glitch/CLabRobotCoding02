package com.mail.clabrobotcoding;

public abstract class BaseCommand {
    public String name;
    public BaseCommand(String name) { this.name = name; }

    // เพิ่ม LevelModel เข้าไปในพารามิเตอร์
    public abstract void execute(Robot robot, LevelModel level);
}
