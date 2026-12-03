package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.luverlib.controller.XboxController; 
import frc.robot.Constants.DriveConst;
import frc.robot.subsystems.DriveTrainSubsystem;

public class DriveCommand extends Command {

    private final DriveTrainSubsystem drive;
    private final XboxController joystick; 

    public DriveCommand(DriveTrainSubsystem drive, XboxController joystick) {
        this.drive = drive;
        this.joystick = joystick;
        addRequirements(drive);
    }

    @Override
    public void execute() {

        double gatE = joystick.getLTButtonReading(); 
        double gatD = joystick.getRTButtonReading();
        double analog = joystick.getLeftAnalogLeftRightReading();

        double frente = (gatD - gatE) * DriveConst.FORWARD_SPEED; 
        double giro = analog * DriveConst.TURNING_SPEED;

        double mult = 1.0;
    
        drive.moveRobot(frente * mult, giro * mult);
    }

    @Override
    public boolean isFinished() {
        return false;
    }
}
