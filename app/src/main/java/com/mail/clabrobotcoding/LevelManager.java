package com.mail.clabrobotcoding;

public class LevelManager {
    private final int MAX_LEVELS = 3;

    public LevelModel getLevel(int levelNum) {
        switch (levelNum) {
            case 1:
                return createLevel1();
            case 2:
                return createLevel2();
            case 3:
                return createLevel3();
            default:
                return null;
        }
    }

    public int getMaxLevels() {
        return MAX_LEVELS;
    }

    private LevelModel createLevel1() {
        LevelModel level = new LevelModel(5, 5, 0, 3, 50); // พลังงาน 50
        return level;
    }

    private LevelModel createLevel2() {
        BossLevel level = new BossLevel(7, 7, 5, 5, 200); // พลังงาน 200
        level.addWall(4, 4);
        level.addWall(4, 5);
        level.addWall(5, 4);
        return level;
    }

    private LevelModel createLevel3() {
        BossLevel level = new BossLevel(8, 8, 7, 7, 500); // พลังงาน 500
        for(int i=0; i<7; i++) level.addWall(1, i);
        for(int i=1; i<8; i++) level.addWall(3, i);
        for(int i=0; i<7; i++) level.addWall(5, i);
        return level;
    }

    public String getLevelTitle(int levelNum) {
        switch (levelNum) {
            case 1: return "Database — เดินหาข้อมูล";
            case 2: return "OOP — สู้กับ Object";
            case 3: return "Network — ฝ่า Maze ของ Packet";
            default: return "Unknown Level";
        }
    }

    public String getLevelCodeTemplate(int levelNum) {
        switch (levelNum) {
            case 1: return "// Level 1: Database\n// ภารกิจ: เดินหน้าไปเก็บข้อมูลชุดแรก\nvoid main() {\n  // เขียนโค้ดเดินหน้าไปที่พิกัด (0,3)\n}";
            case 2: return "// Level 2: OOP\n// ภารกิจ: โจมตี Instance ของ Object เป้าหมาย\n// 🎓 พี่แนะ: ลองใช้ For Loop เดินหน้า 5 ครั้งดูสิ\n// for(int i=0; i<5; i++) { moveForward(); }\nvoid main() {\n  // 1. เดินไปหาบอส\n  // 2. โจมตีบอสให้เลือดหมด!\n}";
            case 3: return "// Level 3: Network\n// ภารกิจ: ฝ่า Packet Maze ไปหา Server หลัก\nvoid main() {\n  // เขียนโค้ดแก้ปริศนาเขาวงกตและปราบเซิร์ฟเวอร์\n}";
            default: return "// Unknown Level\nvoid main() {\n  // Code here\n}";
        }
    }

    public int getBestLineCount(int levelNum) {
        switch (levelNum) {
            case 1: return 5;  // เผื่อโครงสร้าง main + loop สั้นๆ
            case 2: return 12; // เผื่อโครงสร้าง main + 2 Loops (X, Y) + เลี้ยว + attack
            case 3: return 35; // ปรับเพิ่มจาก 20 เป็น 35: เพราะต้องฝ่า Maze ยาวและสู้บอส
            default: return 40;
        }
    }
}
