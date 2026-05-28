package com.mail.clabrobotcoding;

public class AIMentor {

    public String getHint(String code, Robot robot, LevelModel level) {
        String trimmedCode = code.trim();
        String header = "🎓 พี่เลี้ยง CPE PSRU แนะนำ:\n";

        // --- 1. ตรวจสอบ Syntax พื้นฐานก่อน ---
        if (trimmedCode.isEmpty() || !trimmedCode.contains("void main()")) {
            return header + "ว่าที่วิศวกรคอมฯ เริ่มด้วยโครงสร้างภาษา C นะ:\nvoid main() {\n  // พิมพ์คำสั่งที่นี่\n}";
        }

        if (!trimmedCode.contains("{") || !trimmedCode.contains("}")) {
            return header + "อย่าลืมใส่เครื่องหมาย { } เพื่อบอกขอบเขตของโค้ดนะ เหมือนเป็นบ้านของคำสั่งเราไง";
        }

        if (countSemicolons(trimmedCode) < countCommands(trimmedCode)) {
            return header + "พี่ว่าน้องลืมเครื่องหมาย ; (Semicolon) หรือเปล่า? ทุกคำสั่งในภาษา C ต้องจบด้วย ; นะครับน้อง";
        }

        // --- 2. คำแนะนำตามลำดับด่าน (Context-Aware) ---
        
        // ด่านที่ 1: Database (Goal: 0, 3)
        if (!(level instanceof BossLevel) && level.goalX == 0 && level.goalY == 3) {
            if (!trimmedCode.contains("moveForward()")) {
                return header + "ภารกิจ Database นี้ง่ายมาก! ลองใช้ moveForward(); ทั้งหมด 3 ครั้งเพื่อไปดึงข้อมูลชุดแรกเลยน้อง";
            }
            return header + "เกือบถึง Database แล้ว! น้องต้องเดินหน้า 3 ก้าว เช็คดูว่าใส่ moveForward(); ครบหรือยัง?";
        }

        // ด่านที่ 2: OOP (Goal: 5, 5)
        if (level instanceof BossLevel && level.width == 7) {
            if (!trimmedCode.contains("for")) {
                return header + "พี่ว่าน้องลองใช้ for loop ช่วยเดินหน้า 5 ครั้งสิ โค้ดจะได้ Clean เหมือนโปรแกรมเมอร์มืออาชีพนะ!";
            }
            if (robot.getX() == 0 && robot.getY() == 0 && !trimmedCode.contains("turnRight")) {
                return header + "ภารกิจ OOP มาแล้ว! ลองเลี้ยวขวา (turnRight();) เพื่อตั้งหลักไปหาบอสนะจ๊ะ";
            }
            if (!trimmedCode.contains("attack()")) {
                return header + "ถึงตัวบอสแล้ว! ลองใช้ loop สั่ง attack(); รัวๆ จนบอสแพ้ไปเลยน้อง!";
            }
        }

        // ด่านที่ 3: Network (Goal: 7, 7)
        if (level instanceof BossLevel && level.width == 8) {
            if (robot.getEnergy() < 100 && !trimmedCode.contains("moveForward")) {
                return header + "ภารกิจ Network นี้หินหน่อยนะ! Maze ของ Packet ซับซ้อนมาก น้องต้องเดินซิกแซกเลี่ยงกำแพงไปที่ Server หลักให้ได้";
            }
            return header + "เคล็ดลับจากรุ่นพี่: เล็งช่องว่างของ Packet -> เลี้ยวขวาข้ามเลเยอร์ -> เดินไปหา Gateway -> แล้วสู้กับ Server เลย!";
        }

        // --- 3. หมวด: คำแนะนำทั่วไป ---
        if (robot.getEnergy() < 20) {
            return header + "พลังงานน้องใกล้หมดแล้ว! ลองตรวจดูว่ามีโค้ดส่วนไหนที่เดินวนซ้ำซ้อนหรือเปล่า? เขียนโค้ดให้ Clean หน่อยนะ";
        }

        return header + "พี่ดูแล้วโค้ดน้องโอเคเลยนะ! ลองกด Run เพื่อทดสอบภารกิจได้เลย สู้ๆ นะครับน้องใหม่!";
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
