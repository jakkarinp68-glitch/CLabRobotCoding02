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

    private List<CommandInfo> commandsList = new ArrayList<>();
    private int currentCommandIndex = -1;

    public static class CommandInfo {
        String command;
        int lineInEditor;
        CommandInfo(String command, int lineInEditor) {
            this.command = command;
            this.lineInEditor = lineInEditor;
        }
    }

    public GameController(MainActivity mainActivity) {
        this.mainActivity = mainActivity;
    }

    public String getHint(String code, Robot robot, LevelModel level) {
        return mentor.getHint(code, robot, level);
    }

    public void setRobot(Robot robot) { this.robot = robot; }
    public void setCurrentLevel(LevelModel level) { this.currentLevel = level; }
    public boolean isExecuting() { return isExecuting; }

    public void runCode(String fullCode) {
        if (isExecuting) return;
        
        commandsList.clear();
        currentCommandIndex = -1;
        mainActivity.clearHighlight();
        resetRobotState();

        if (!validateAndPrepare(fullCode)) return;

        isExecuting = true;
        mainActivity.setRunButtonEnabled(false);

        for (int i = 0; i < commandsList.size(); i++) {
            final CommandInfo info = commandsList.get(i);
            final int delayIndex = i;
            handler.postDelayed(() -> {
                mainActivity.highlightLine(info.lineInEditor - 1);
                executeSingleCommand(info.command);
                mainActivity.refreshGameUI();
                checkWinCondition();

                if (delayIndex == commandsList.size() - 1) {
                    stopExecution();
                    mainActivity.clearHighlight();
                }
            }, i * 1000L);
        }
    }

    public void stepCode(String fullCode) {
        if (isExecuting) return;
        if (currentCommandIndex == -1 || commandsList.isEmpty()) {
            commandsList.clear();
            mainActivity.clearHighlight();
            resetRobotState();
            if (!validateAndPrepare(fullCode)) return;
            currentCommandIndex = 0;
            mainActivity.showErrorMessage("โหมด Step: กดอีกครั้งเพื่อเดิน");
            return;
        }

        if (currentCommandIndex < commandsList.size()) {
            CommandInfo info = commandsList.get(currentCommandIndex);
            mainActivity.highlightLine(info.lineInEditor - 1);
            executeSingleCommand(info.command);
            mainActivity.refreshGameUI();
            checkWinCondition();
            currentCommandIndex++;

            if (currentCommandIndex >= commandsList.size()) {
                mainActivity.showErrorMessage("สิ้นสุดโค้ดแล้ว");
                currentCommandIndex = -1;
                mainActivity.clearHighlight();
            }
        }
    }

    private boolean validateAndPrepare(String fullCode) {
        // ใช้ฟังก์ชันลบคอมเมนต์แบบรักษาระยะ (แทนที่ด้วยช่องว่าง)
        String cleanCode = stripComments(fullCode);

        String structuralError = validateFullCodeStructure(cleanCode);
        if (structuralError != null) {
            mainActivity.showErrorMessage(structuralError);
            return false;
        }

        int mainPos = cleanCode.indexOf("main");
        int startIdx = cleanCode.indexOf("{", mainPos) + 1;
        int lastIdx = cleanCode.lastIndexOf("}");

        if (startIdx <= 0 || lastIdx <= startIdx) {
            mainActivity.showErrorMessage("Syntax Error: ไม่พบขอบเขต { } ของ main()");
            return false;
        }

        // ตรวจ Syntax ทีละบรรทัดอิงตามต้นฉบับ
        String syntaxError = validateSyntaxDirectly(fullCode.split("\n", -1));
        if (syntaxError != null) {
            mainActivity.showErrorMessage(syntaxError);
            return false;
        }

        String innerCode = cleanCode.substring(startIdx, lastIdx);
        // คำนวณบรรทัดเริ่มต้นของเนื้อหาใน main
        int startLineOffset = fullCode.substring(0, startIdx).split("\n", -1).length - 1;
        
        commandsList = parseCommands(innerCode, startLineOffset);
        return !commandsList.isEmpty();
    }

    private String stripComments(String code) {
        StringBuilder sb = new StringBuilder(code);
        Matcher m = Pattern.compile("//.*").matcher(code);
        while (m.find()) {
            for (int i = m.start(); i < m.end(); i++) {
                if (code.charAt(i) != '\n' && code.charAt(i) != '\r') {
                    sb.setCharAt(i, ' '); // เปลี่ยนเป็นช่องว่างเพื่อรักษาตำแหน่ง Index
                }
            }
        }
        return sb.toString();
    }

    private String validateSyntaxDirectly(String[] lines) {
        boolean insideMain = false;
        String[] validKeywords = {"moveForward", "turnLeft", "turnRight", "attack"};

        for (int i = 0; i < lines.length; i++) {
            String cleanLine = lines[i].replaceAll("//.*", "").trim();
            if (cleanLine.isEmpty()) continue;

            if (cleanLine.contains("void main") && cleanLine.contains("{")) {
                insideMain = true;
                continue;
            }
            if (!insideMain || cleanLine.equals("}") || cleanLine.contains("for")) continue;

            if (!cleanLine.endsWith(";") && !cleanLine.endsWith("{")) {
                return "Line " + (i + 1) + ": ลืมเครื่องหมาย ';' ปิดท้ายคำสั่งนะ";
            }

            String cmdPart = cleanLine.replace(";", "").trim();
            if (cmdPart.isEmpty()) continue;

            boolean found = false;
            for (String kw : validKeywords) {
                if (cmdPart.toLowerCase().contains(kw.toLowerCase())) {
                    found = true;
                    if (!cmdPart.contains(kw)) return "Line " + (i + 1) + ": พิมพ์ผิด! ต้องเป็น '" + kw + "'";
                    if (!cmdPart.equals(kw + "()")) return "Line " + (i + 1) + ": ลืมใส่ '()' หรือเปล่า?";
                    break;
                }
            }
            if (!found) return "Line " + (i + 1) + ": ไม่รู้จักคำสั่ง '" + cmdPart + "'";
        }
        return null;
    }

    private String validateFullCodeStructure(String code) {
        Stack<Integer> stack = new Stack<>();
        for (int i = 0; i < code.length(); i++) {
            if (code.charAt(i) == '{') stack.push(i);
            else if (code.charAt(i) == '}') {
                if (stack.isEmpty()) return "Syntax Error: พบเครื่องหมาย '}' เกินมา";
                stack.pop();
            }
        }
        if (!stack.isEmpty()) return "Syntax Error: ลืมปิดปีกกา '}'";
        if (!code.contains("void main")) return "Syntax Error: ไม่พบโครงสร้าง 'void main()'";
        return null;
    }

    private void resetRobotState() {
        robot.setX(0);
        robot.setY(0);
        robot.setDirection(0);
        robot.setEnergy(currentLevel.getMaxEnergy());
        if (currentLevel instanceof BossLevel) ((BossLevel) currentLevel).resetHP();
        mainActivity.refreshGameUI();
    }

    private List<CommandInfo> parseCommands(String innerCode, int startLineOffset) {
        List<CommandInfo> result = new ArrayList<>();
        Pattern p = Pattern.compile("(?:for\\s*\\(.*?<\\s*(\\d+).*?\\)\\s*\\{([^{}]*)\\})|(moveForward|turnLeft|turnRight|attack)\\s*\\(\\s*\\)\\s*;", Pattern.DOTALL);
        Matcher m = p.matcher(innerCode);

        while (m.find()) {
            // หาเลขบรรทัดสัมพัทธ์ในก้อน innerCode
            int lineInInner = innerCode.substring(0, m.start()).split("\n", -1).length - 1;
            int editorLine = startLineOffset + lineInInner + 1;

            if (m.group(1) != null) { // For Loop
                int loops = Integer.parseInt(m.group(1));
                String body = m.group(2);
                if (body != null) {
                    for (int l = 0; l < loops; l++) {
                        String[] bodyLines = body.split("\n", -1);
                        for (int i = 0; i < bodyLines.length; i++) {
                            String bLine = bodyLines[i].trim();
                            if (bLine.isEmpty()) continue;
                            String[] cmds = bLine.split(";");
                            for (String c : cmds) {
                                String cmd = c.replace("()", "").trim();
                                if (isValidCmd(cmd)) result.add(new CommandInfo(cmd, editorLine + i));
                            }
                        }
                    }
                }
            } else if (m.group(3) != null) { // Normal Command
                result.add(new CommandInfo(m.group(3), editorLine));
            }
        }
        return result;
    }

    private boolean isValidCmd(String c) {
        return c.equals("moveForward") || c.equals("turnLeft") || c.equals("turnRight") || c.equals("attack");
    }

    private void executeSingleCommand(String cmd) {
        if (robot.getEnergy() <= 0) return;
        if (cmd.equals("moveForward")) {
            new MoveCommand().execute(robot, currentLevel);
            robot.useEnergy(10);
            mainActivity.playGameSound("move");
        } else if (cmd.equals("turnLeft")) {
            new TurnLeftCommand().execute(robot, currentLevel);
            robot.useEnergy(5);
        } else if (cmd.equals("turnRight")) {
            new TurnRightCommand().execute(robot, currentLevel);
            robot.useEnergy(5);
        } else if (cmd.equals("attack")) {
            new AttackCommand().execute(robot, currentLevel);
            robot.useEnergy(20);
            mainActivity.playGameSound("attack");
            mainActivity.triggerScreenShake(300);
            if (currentLevel instanceof BossLevel) {
                BossLevel boss = (BossLevel) currentLevel;
                if (Math.abs(robot.getX() - boss.goalX) <= 1 && Math.abs(robot.getY() - boss.goalY) <= 1) {
                    mainActivity.showDamageEffect(boss.goalX, boss.goalY, 25);
                }
            }
        }
    }

    private void checkWinCondition() {
        if (currentLevel instanceof BossLevel) {
            if (((BossLevel) currentLevel).isBossDefeated()) {
                mainActivity.playGameSound("win");
                mainActivity.onLevelComplete();
                stopExecution();
                currentCommandIndex = -1;
            }
        } else if (currentLevel.isGoalReached(robot.getX(), robot.getY())) {
            mainActivity.onLevelComplete();
            stopExecution();
            currentCommandIndex = -1;
        }
    }

    public void stopExecution() {
        handler.removeCallbacksAndMessages(null);
        isExecuting = false;
        mainActivity.setRunButtonEnabled(true);
    }
}
