package com.mail.clabrobotcoding;

public class TurnRightCommand extends BaseCommand {
    public TurnRightCommand() {
        super("TURN RIGHT");
    }

    @Override
    public void execute(Robot robot, LevelModel level) {
        robot.setDirection(robot.getDirection() + 1);
    }
}
