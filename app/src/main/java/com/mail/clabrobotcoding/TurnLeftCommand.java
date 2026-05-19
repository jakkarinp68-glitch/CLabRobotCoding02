package com.mail.clabrobotcoding;

public class TurnLeftCommand extends BaseCommand {
    public TurnLeftCommand() {
        super("TURN LEFT");
    }

    @Override
    public void execute(Robot robot, LevelModel level) {
        robot.setDirection(robot.getDirection() - 1);
    }
    
}
