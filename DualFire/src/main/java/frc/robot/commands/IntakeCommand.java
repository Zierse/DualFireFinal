package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.IntakeFuelSub;
import frc.robot.subsystems.LedSub;
import frc.robot.subsystems.RollerSub;

public class IntakeCommand extends Command {

    private final IntakeFuelSub intake;
    private final RollerSub roller;  
    private final LedSub led;
    
    public IntakeCommand(IntakeFuelSub intake, RollerSub roller, LedSub led) {
        this.intake = intake;
        this.roller = roller;
        this.led = led;
        addRequirements(intake, roller, led);
    }

    @Override
    public void initialize() {
    intake.goToColeta();
    led.setMode(LedSub.LedMode.GREEN);
    }

    @Override
    public void execute() {
    roller.spinIn();
    }

    @Override
    public void end(boolean interrupted) {
    roller.stop();
    led.setMode(LedSub.LedMode.NORMAL);
    intake.goToSafe(); // LB false = return to SAFE
    }
}
