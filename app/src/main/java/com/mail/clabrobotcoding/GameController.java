package com.mail.clabrobotcoding;

import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Stack;

public class GameController {
    private final MainActivity mainActivity;
    private Robot robot;
    private LevelModel currentLevel;
    private boolean isExecuting = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final AIMentor mentor = new AIMentor();

    private static class CommandInfo {
        String command;
        int lineOffset; // ตำแหน่งบรรทัดเทียบกับจุดเริ่มใน main
        CommandInfo(String command, int lineOffset) {
            this.command = command;
            this.lineOffset = lineOffset;
        }
    }

    public GameController(MainActivity mainActivity) {
        this.mainActivity = mainActivity;
    }

    public String getHint(String code, Robot robot, LevelModel level) {
        return mentor.getHint(code, robot, level);
    }

    public void setRobot(Robot robot) {
        this.robot = robot;
    }

    public void setCurrentLevel(LevelModel level) {
        this.currentLevel = level;
    }

    public boolean isExecuting() {
        return isExecuting;
    }

    public void runCode(String fullCode) {
        if (isExecuting) return;

        // 1. ตรวจสอบโครงสร้างไฟล์ทั้งหมด (Braces, main function)
        String globalError = validateFullCodeStructure(fullCode);
        if (globalError != null) {
            mainActivity.showErrorMessage(globalError);
            return;
        }

        int start = fullCode.indexOf("{") + 1;
        int mainStartLine = fullCode.substring(0, start).split("\n").length - 1;
        String innerCode = fullCode.substring(start, fullCode.lastIndexOf("}")).trim();

        if (innerCode.isEmpty()) {
            mainActivity.showErrorMessage("Error: ไม่พบคำสั่งทำงานภายใน { }");
            return;
        }

        // 2. ตรวจสอบ Syntax ของแต่ละบรรทัดภายใน main
        String syntaxError = validateSyntax(innerCode);
        if (syntaxError != null) {
            mainActivity.showErrorMessage(syntaxError);
            return;
        }

        // 3. เริ่มกระบวนการรัน
        List<CommandInfo> commands = parseAndUnroll(innerCode, mainStartLine);

        robot.setX(0);
        robot.setY(0);
        robot.setDirection(0);
        robot.setEnergy(currentLevel.getMaxEnergy());
        
        if (currentLevel instanceof BossLevel) {
            ((BossLevel) currentLevel).resetHP();
        }

        mainActivity.refreshGameUI();
        isExecuting = true;
        mainActivity.setRunButtonEnabled(false);

        for (int i = 0; i < commands.size(); i++) {
            final CommandInfo info = commands.get(i);
            final int delayIndex = i;
            handler.postDelayed(() -> {
                mainActivity.highlightLine(info.lineOffset);
                executeSingleCommand(info.command);
                mainActivity.refreshGameUI();
                checkWinCondition();

                if (delayIndex == commands.size() - 1) {
                    stopExecution();
                    mainActivity.clearHighlight();
                }
            }, i * 1000L);
        }
    }

    private List<CommandInfo> parseAndUnroll(String code, int mainStartLine) {
        List<CommandInfo> result = new ArrayList<>();
        String[] lines = code.split("\n");
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty() || line.startsWith("//")) continue;

            int currentGlobalLine = mainStartLine + i + 1;

            if (line.startsWith("for")) {
                // จัดการ For Loop (แบบง่าย)
                Pattern p = Pattern.compile("for\\s*\\(.*?<\\s*(\\d+).*?\\)\\s*\\{(.*?)\\}", Pattern.DOTALL);
                // หมายเหตุ: กรณี Loop หลายบรรทัดอาจจะต้องใช้ Logic ที่ซับซ้อนขึ้น
                // แต่เพื่อความง่าย เราจะหาตัวเลขรอบและคำสั่งข้างใน
                Matcher m = p.matcher(line);
                if (m.find()) {
                    int loops = Integer.parseInt(m.group(1));
                    String body = m.group(2);
                    String[] bodyCmds = body.split(";");
                    for (int l = 0; loops > 0 && l < loops; l++) {
                        for (String bc : bodyCmds) {
                            if (!bc.trim().isEmpty()) {
                                result.add(new CommandInfo(bc.trim() + "();", currentGlobalLine));
                            }
                        }
                    }
                }
            } else {
                // คำสั่งปกติ
                String[] cmds = line.split(";");
                for (String c : cmds) {
                    if (!c.trim().isEmpty()) {
                        result.add(new CommandInfo(c.trim() + "();", currentGlobalLine));
                    }
                }
            }
        }
        return result;
    }

    private String validateFullCodeStructure(String code) {
        // ตรวจสอบเครื่องหมายปีกกา { } ว่าสมดุลหรือไม่
        Stack<Integer> stack = new Stack<>();
        for (int i = 0; i < code.length(); i++) {
            if (code.charAt(i) == '{') stack.push(i);
            else if (code.charAt(i) == '}') {
                if (stack.isEmpty()) return "Syntax Error: พบเครื่องหมาย '}' เกินมา หรือไม่ได้เปิด '{'";
                stack.pop();
            }
        }
        if (!stack.isEmpty()) return "Syntax Error: ลืมปิดเครื่องหมาย '}' หรือเปล่า?";

        // ตรวจสอบโครงสร้าง void main()
        if (!code.contains("void") || !code.contains("main") || !code.contains("(") || !code.contains(")")) {
            return "Syntax Error: โครงสร้างหลักผิดพลาด ต้องมี 'void main() { ... }'";
        }
        
        if (code.indexOf("main") > code.indexOf("{")) {
            return "Syntax Error: เครื่องหมาย '{' ต้องอยู่หลัง main()";
        }

        return null;
    }

    private String validateSyntax(String code) {
        String[] lines = code.split("\n");
        String[] validKeywords = {"moveForward", "turnLeft", "turnRight", "attack"};

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty() || line.startsWith("//") || line.equals("{") || line.equals("}")) continue;

            // ตรวจสอบ For Loop Syntax แบบเข้มงวด
            if (line.startsWith("for")) {
                if (!line.contains("for") || !line.contains("int") || !line.contains(";") || !line.contains("++") || !line.contains("{")) {
                    return "Line " + (i + 1) + ": รูปแบบ for loop ไม่ถูกต้อง\nตัวอย่าง: for(int i=0; i<5; i++) { ... }";
                }
                continue;
            }

            // ตรวจสอบ Semicolon
            if (!line.endsWith(";") && !line.endsWith("{")) {
                return "Line " + (i + 1) + ": ลืมเครื่องหมาย ';' (Semicolon) ปิดท้ายคำสั่ง";
            }

            String cmdPart = line.replace(";", "").trim();
            if (cmdPart.isEmpty()) continue;

            boolean foundKeyword = false;
            for (String kw : validKeywords) {
                if (cmdPart.toLowerCase().contains(kw.toLowerCase())) {
                    foundKeyword = true;
                    if (!cmdPart.contains(kw)) {
                        return "Line " + (i + 1) + ": พิมพ์ผิด! ต้องเป็น '" + kw + "' (ภาษา C ตัวเล็กใหญ่สำคัญ)";
                    }
                    if (!cmdPart.equals(kw + "()")) {
                        return "Line " + (i + 1) + ": รูปแบบผิด ต้องเป็น '" + kw + "();'";
                    }
                    break;
                }
            }

            if (!foundKeyword) {
                return "Line " + (i + 1) + ": ไม่รู้จักคำสั่ง '" + cmdPart + "'";
            }
        }
        return null;
    }

    private void executeSingleCommand(String cmd) {
        if (robot.getEnergy() <= 0) return;

        if (cmd.contains("moveForward()")) {
            new MoveCommand().execute(robot, currentLevel);
            robot.useEnergy(10);
            mainActivity.playGameSound("move");
        } else if (cmd.contains("turnLeft()")) {
            new TurnLeftCommand().execute(robot, currentLevel);
            robot.useEnergy(5);
        } else if (cmd.contains("turnRight()")) {
            new TurnRightCommand().execute(robot, currentLevel);
            robot.useEnergy(5);
        } else if (cmd.contains("attack()")) {
            new AttackCommand().execute(robot, currentLevel);
            robot.useEnergy(20);
            mainActivity.playGameSound("attack");
        }
    }

    private void checkWinCondition() {
        if (currentLevel instanceof BossLevel) {
            if (((BossLevel) currentLevel).isBossDefeated()) {
                mainActivity.playGameSound("win");
                mainActivity.onLevelComplete();
                stopExecution();
            }
        } else if (currentLevel.isGoalReached(robot.getX(), robot.getY())) {
            mainActivity.onLevelComplete();
            stopExecution();
        }
    }

    public void stopExecution() {
        handler.removeCallbacksAndMessages(null);
        isExecuting = false;
        mainActivity.setRunButtonEnabled(true);
    }
}
