package com.mail.clabrobotcoding;

public class AIMentor {

    public String getHint(String code, Robot robot, LevelModel level) {
        String trimmedCode = code.trim();

        // --- 1. ตรวจสอบ Syntax พื้นฐานก่อน ---
        if (trimmedCode.isEmpty() || !trimmedCode.contains("void main()")) {
            return "🤖 เริ่มต้นด้วยโครงสร้างภาษา C นะ:\nvoid main() {\n  // พิมพ์คำสั่งที่นี่\n}";
        }

        if (!trimmedCode.contains("{") || !trimmedCode.contains("}")) {
            return "🤖 อย่าลืมใส่เครื่องหมาย { } เพื่อบอกขอบเขตของโค้ดนะ";
        }

        if (countSemicolons(trimmedCode) < countCommands(trimmedCode)) {
            return "🤖 ลืมเครื่องหมาย ; (Semicolon) หรือเปล่า?\nทุกคำสั่งต้องจบด้วย ; นะครับ";
        }

        // --- 2. คำแนะนำตามลำดับด่าน (Context-Aware) ---
        
        // ด่านที่ 1: เดินตรง (Goal: 0, 3)
        if (!(level instanceof BossLevel) && level.goalX == 0 && level.goalY == 3) {
            if (!trimmedCode.contains("moveForward()")) {
                return "🤖 ด่านนี้ง่ายมาก!\nลองใช้ moveForward(); ทั้งหมด 3 ครั้งเพื่อไปให้ถึงจุดหมาย";
            }
            return "🤖 เกือบแล้ว!\nคุณต้องเดินหน้า 3 ก้าว ลองเช็คว่าใส่ moveForward(); ครบหรือยัง?";
        }

        // ด่านที่ 2: บอส (Goal: 5, 5)
        if (level instanceof BossLevel && level.width == 7) {
            if (robot.getX() == 0 && robot.getY() == 0 && !trimmedCode.contains("turnRight")) {
                return "🤖 เป้าหมายอยู่เยื้องๆ นะ!\nลองเลี้ยวขวา (turnRight();) แล้วเดินหน้าเพื่อหาทางไปที่ (5,5)";
            }
            if (!trimmedCode.contains("attack()")) {
                return "🤖 อย่าลืม!\nเมื่อถึงตัวบอสแล้ว ต้องใช้คำสั่ง attack(); เพื่อทำดาเมจด้วยนะ";
            }
        }

        // ด่านที่ 3: เขาวงกต (Goal: 7, 7)
        if (level instanceof BossLevel && level.width == 8) {
            if (robot.getEnergy() < 100 && !trimmedCode.contains("moveForward")) {
                return "🤖 ด่านนี้กว้างและซับซ้อน!\nคุณต้องเดินแบบซิกแซก เลี่ยงกำแพงสีเทาไปจนถึงมุมขวาบน (7,7)";
            }
            return "🤖 เคล็ดลับด่าน 3:\nเดินขึ้นไปบนสุด -> เลี้ยวขวาข้ามแถว -> เดินลงมาล่างสุด -> ทำซ้ำจนถึงบอส!";
        }

        // --- 3. หมวด: คำแนะนำทั่วไป ---
        if (robot.getEnergy() < 20) {
            return "🤖 พลังงานใกล้หมดแล้ว!\nลองตรวจดูว่ามีโค้ดส่วนไหนที่เดินวนซ้ำซ้อนหรือเปล่า?";
        }

        return "🤖 โค้ดดูดีแล้ว!\nลองกด Run เพื่อทดสอบภารกิจได้เลย";
    }

    private int countSemicolons(String code) {
        return code.length() - code.replace(";", "").length();
    }

    private int countCommands(String code) {
        String[] keywords = {"moveForward", "turnLeft", "turnRight", "attack"};
        int count = 0;
        for (String k : keywords) {
            int lastIndex = 0;
            while ((lastIndex = code.indexOf(k, lastIndex)) != -1) {
                count++;
                lastIndex += k.length();
            }
        }
        return count;
    }
}
