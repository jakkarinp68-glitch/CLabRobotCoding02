package com.mail.clabrobotcoding;

public class AttackCommand extends BaseCommand {
    public AttackCommand() { super("Attack"); }

    @Override
    public void execute(Robot robot, LevelModel level) {
        if (level instanceof BossLevel) {
            BossLevel bossLevel = (BossLevel) level;

            // คำนวณระยะห่างระหว่าง หุ่นยนต์ กับ บอส
            int diffX = Math.abs(robot.getX() - bossLevel.goalX);
            int diffY = Math.abs(robot.getY() - bossLevel.goalY);

            // เงื่อนไข: ถ้าอยู่ช่องเดียวกัน หรืออยู่ติดกัน (ห่างกันไม่เกิน 1 ช่อง)
            if (diffX <= 1 && diffY <= 1) {
                bossLevel.takeDamage(25); // ลดเลือดทีละ 25
            }
        }
    }
}
