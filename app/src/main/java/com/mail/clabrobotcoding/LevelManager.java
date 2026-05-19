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
            case 1: return "Level 1: Basic Path";
            case 2: return "Level 2: The Boss";
            case 3: return "Level 3: The Maze Boss";
            default: return "Unknown Level";
        }
    }

    public String getLevelCodeTemplate(int levelNum) {
        switch (levelNum) {
            case 1: return "// Level 1: ฝึกการเคลื่อนที่เบื้องต้น\nvoid main() {\n  // เขียนโค้ดเพื่อให้หุ่นยนต์ไปถึงจุดสีเขียว\n}";
            case 2: return "// Level 2: โจมตีบอส\nvoid main() {\n  // เดินไปหาบอสและใช้คำสั่ง attack();\n}";
            case 3: return "// Level 3: 🏰 ปราสาทเขาวงกต\nvoid main() {\n  // หาทางผ่านเขาวงกตไปหาบอสให้ได้!\n}";
            default: return "// Unknown Level\nvoid main() {\n  // Code here\n}";
        }
    }
}
