package frc.robot.commands;

import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.BeltSub;
import frc.robot.subsystems.ShooterSub;

public class FeederReverseCommand extends Command {

    private final ShooterSub feeder;
    private final BeltSub belt;
    private final Timer timer = new Timer();

    public FeederReverseCommand(ShooterSub feeder, BeltSub belt) {
        this.feeder = feeder;
        this.belt = belt;
        addRequirements(feeder, belt);
    }

    @Override
    public void initialize() {
        timer.reset();
        timer.start();
    }

    @Override
    public void execute() {

        if (timer.hasElapsed(0.0)) {    
            feeder.feederReverseON(); // Feeder
        }

        if (timer.hasElapsed(0)) {     
            belt.BeltReverseON(); // Belt 
        }
    }

    @Override
    public void end(boolean interrupted) {
        belt.BeltOFF();
        feeder.feederOFF();
        timer.stop();
    }

    @Override
    public boolean isFinished() {
        return false;
    }
}
