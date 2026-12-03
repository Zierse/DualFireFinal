package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.IntakeFuelSub;
import frc.robot.subsystems.RollerSub;
import frc.robot.subsystems.BeltSub;

public class IntakeRevertCommand extends Command {

    private final IntakeFuelSub intake;
    private final RollerSub roller;  
    private final BeltSub belt;
    
    public IntakeRevertCommand(IntakeFuelSub intake, RollerSub roller, BeltSub belt) {
        this.intake = intake;
        this.roller = roller;
        this.belt = belt;
        addRequirements(intake, roller, belt);
    }

    @Override
    public void initialize() {
     intake.goToColeta();
    }

    @Override
    public void execute() {
     roller.SpinOUT();
     belt.BeltReverseON();
    }

    @Override
    public void end(boolean interrupted) {
    roller.stop();
    belt.BeltOFF();
    intake.goToSafe(); // LB false = return to SAFE
    }
}


