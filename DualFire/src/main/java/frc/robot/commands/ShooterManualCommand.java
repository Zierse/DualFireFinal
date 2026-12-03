package frc.robot.commands;

import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.luverlib.controller.XboxController;
import frc.robot.luverlib.controller.XboxControllerDPad;
import frc.robot.subsystems.BeltSub;
import frc.robot.subsystems.ShooterSub;
import frc.robot.subsystems.IntakeFuelSub;
import frc.robot.subsystems.LedSub;
import frc.robot.subsystems.RollerSub;

public class ShooterManualCommand extends Command {

    private final ShooterSub shooter;
    private final BeltSub belt;
    private final IntakeFuelSub intake;
    private final RollerSub roller;
    private final LedSub led;

    private final Timer timer = new Timer();
    private final Timer oscillationTimer = new Timer();

    private final XboxController driver;

    private boolean toggle = false;

    public ShooterManualCommand(ShooterSub shooter, BeltSub belt, IntakeFuelSub intake, XboxController driver, RollerSub roller, LedSub led) {
        this.shooter = shooter;
        this.belt = belt;
        this.intake = intake;
        this.driver = driver;
        this.roller = roller;
        this.led = led;

        addRequirements(shooter, belt, intake, roller);
    }

    @Override
    public void initialize() {
        timer.reset();
        timer.start();

        oscillationTimer.reset();
        oscillationTimer.start();
        led.setMode(LedSub.LedMode.SHOOTING);

    }

    @Override
    public void execute() {

    if (driver != null) {

     int pov = driver.getDPadAngle();

    if (pov == XboxControllerDPad.WEST) { // LEFT
        shooter.setSpeedLevel(1);

    } else if (pov == XboxControllerDPad.NORTH) { // UP
        shooter.setSpeedLevel(2);

    } else if (pov == XboxControllerDPad.EAST) {  // RIGHT
        shooter.setSpeedLevel(3);

    } else if (pov == XboxControllerDPad.SOUTH) { // DOWN
        shooter.setSpeedLevel(4);
    }
   }

        // Shooter delay
        if (timer.hasElapsed(0)) {
            shooter.shooterON();
        }

        if (timer.hasElapsed(0.5)) {
            shooter.feederON();
        }

        if (timer.hasElapsed(1.0)) {
            belt.BeltON();
        }
        
        if (timer.hasElapsed(0)) {
            roller.SpinReverseON();
        }

        if (oscillationTimer.hasElapsed(0.5)) { // Alternation Time 

            if (toggle) {
                intake.goToBipolA();
            } else {
                intake.goToBipolB();
            }

            toggle = !toggle;
            oscillationTimer.reset();
        }
    }

    @Override
    public void end(boolean interrupted) {

        shooter.shooterOFF();
        belt.BeltOFF();
        roller.stop();
        led.setMode(LedSub.LedMode.NORMAL);


        intake.goToSafe(); // return to SAFE

        timer.stop();
        oscillationTimer.stop();
    }

    @Override
    public boolean isFinished() {
        return false;
    }
}