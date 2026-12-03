package frc.robot.commands;

import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.math.MathUtil;

import frc.robot.subsystems.*;

public class AlignShootCommand extends Command {

    private final DriveTrainSubsystem drive;
    private final ShooterSub shooter;
    private final BeltSub belt;
    private final IntakeFuelSub intake;
    private final RollerSub roller;
    private final LimelightSub limelight;
    private final LedSub led;

    private final PIDController turnPID = new PIDController(0.03, 0.0, 0.002);
    private final PIDController distancePID = new PIDController(1.4, 0.001, 0.06);

    private final Timer shootTimer = new Timer();
    private final Timer oscillationTimer = new Timer();

    private boolean shootingStarted = false;
    private boolean toggle = false;

    // ajuste de angulo
    private static final double TX_SETPOINT = -7.84; // o angulo do hub com base nas duas apriltags

    private static final double IDEAL_DISTANCE = 1.35; // a distancia do hub 

    public AlignShootCommand(
            DriveTrainSubsystem drive,
            ShooterSub shooter,
            BeltSub belt,
            IntakeFuelSub intake,
            RollerSub roller,
            LimelightSub limelight,
            LedSub led) {

        this.drive = drive;
        this.shooter = shooter;
        this.belt = belt;
        this.intake = intake;
        this.roller = roller;
        this.limelight = limelight;
        this.led = led;

        turnPID.setTolerance(1.5);  
        distancePID.setTolerance(0.15);

        addRequirements(drive, shooter, belt, intake, roller, led);
    }

    @Override
    public void initialize() {

        turnPID.reset();
        distancePID.reset();

        shootingStarted = false;
        toggle = false;

        shootTimer.restart();
        oscillationTimer.restart();

        shooter.enableAutoRPM();
        led.setMode(LedSub.LedMode.SHOOTING);
    }

    @Override
    public void execute() {

        if (!limelight.hasTarget()) {
            drive.stop();
            return;
        }

        double tx = limelight.getTx();
        double turn = turnPID.calculate(tx, TX_SETPOINT);

        double distance = limelight.getDistanceMeters();
        double forward = distancePID.calculate(distance, IDEAL_DISTANCE);

        forward = MathUtil.clamp(forward, -0.4, 0.4);
        turn = MathUtil.clamp(turn, -0.6, 0.6);

        boolean aligned = turnPID.atSetpoint();
        boolean atDistance = distancePID.atSetpoint();

        if (!shootingStarted) {
            drive.moveRobot(-forward, -turn);
        }

        if (!shootingStarted && aligned && atDistance) {
            drive.stop();
            shootingStarted = true;
            shootTimer.restart();
            oscillationTimer.restart();
        }

        if (shootingStarted) {

            // micro correção
            drive.moveRobot(0, -turn * 0.15);

            shooter.shooterON();
            shooter.feederON();
            roller.SpinReverseON();

            if (shootTimer.hasElapsed(1.5)) { // tempo até a esteira ativar 
                belt.BeltON();
            }

            if (oscillationTimer.hasElapsed(0.5)) {

                if (toggle) {
                    intake.goToBipolA();
                } else {
                    intake.goToBipolB();
                }

                toggle = !toggle;
                oscillationTimer.reset();
            }
        }
    }

    @Override
    public void end(boolean interrupted) {

        drive.stop();
        shooter.shooterOFF();
        shooter.feederOFF();
        belt.BeltOFF();
        roller.stop();
        intake.goToSafe();
        led.setMode(LedSub.LedMode.NORMAL);

        shootTimer.stop();
        oscillationTimer.stop();
    }

    @Override
    public boolean isFinished() {
        return false;
    }
}