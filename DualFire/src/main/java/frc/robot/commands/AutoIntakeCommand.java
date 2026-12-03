package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.IntakeFuelSub;
import frc.robot.subsystems.RollerSub;

public class AutoIntakeCommand extends Command {

    private final IntakeFuelSub intake;
    private final RollerSub roller;

    public AutoIntakeCommand(IntakeFuelSub intake, RollerSub roller) {
        this.intake = intake;
        this.roller = roller;
        addRequirements(intake, roller);
    }

    @Override
    public void initialize() {
        intake.goToColeta();
        roller.spinIn();
    }

    @Override
    public void end(boolean interrupted) {
        roller.stop();
        intake.goToSafe();
    }

    @Override
    public boolean isFinished() {
        return false; 
    }
}