package frc.robot.commands;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Constants.AimConst;
import frc.robot.subsystems.DriveTrainSubsystem;
import frc.robot.subsystems.LimelightSub;

/** Centraliza a AprilTag pelo giro, sem deslocar o robo para frente ou para tras. */
public class TrackAprilTagCommand extends Command {

    private static final double MAX_TURN_OUTPUT = 0.25;
    private static final double FRAME_TIMEOUT_SECONDS = 0.25;

    private final DriveTrainSubsystem drive;
    private final LimelightSub limelight;
    private final PIDController turnPID =
        new PIDController(AimConst.kP_ROT, AimConst.kI_ROT, AimConst.kD_ROT);

    private double lastHeartbeat;
    private double lastFrameTimestamp;

    public TrackAprilTagCommand(DriveTrainSubsystem drive, LimelightSub limelight) {
        this.drive = drive;
        this.limelight = limelight;
        turnPID.setTolerance(AimConst.TOLERANCE_DEGRESS);
        addRequirements(drive);
    }

    @Override
    public void initialize() {
        turnPID.reset();
        lastHeartbeat = limelight.getHeartbeat();
        // Aguarda um frame novo antes de usar valores que podem estar em cache.
        lastFrameTimestamp = Double.NEGATIVE_INFINITY;
        drive.stop();
    }

    @Override
    public void execute() {
        double now = Timer.getFPGATimestamp();
        double heartbeat = limelight.getHeartbeat();

        if (Double.isFinite(heartbeat) && heartbeat != lastHeartbeat) {
            lastHeartbeat = heartbeat;
            lastFrameTimestamp = now;
        }

        double tx = limelight.getTx();
        if (!Double.isFinite(heartbeat)
                || now - lastFrameTimestamp > FRAME_TIMEOUT_SECONDS
                || !limelight.hasTarget()
                || limelight.getTargetID() <= 0
                || !Double.isFinite(tx)) {
            drive.stop();
            turnPID.reset();
            return;
        }

        // moveRobot usa giro positivo para a direita, assim como o tx da Limelight.
        double turn = -turnPID.calculate(tx, 0.0);
        if (turnPID.atSetpoint()) {
            drive.stop();
        } else {
            drive.moveRobot(0.0, MathUtil.clamp(turn, -MAX_TURN_OUTPUT, MAX_TURN_OUTPUT));
        }
    }

    @Override
    public void end(boolean interrupted) {
        drive.stop();
        turnPID.reset();
    }

    @Override
    public boolean isFinished() {
        return false;
    }
}
