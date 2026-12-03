package frc.robot.subsystems;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class LimelightSub extends SubsystemBase {

    private final NetworkTable limelight =
        NetworkTableInstance.getDefault().getTable("limelight");

    public boolean hasTarget() {
        return limelight.getEntry("tv").getDouble(0) == 1;
    }

    public int getTargetID() {
        return (int) limelight.getEntry("tid").getDouble(-1);
    }

    public double getTx() {
        return limelight.getEntry("tx").getDouble(0.0);
    }

    public double getHeartbeat() {
        return limelight.getEntry("hb").getDouble(Double.NaN);
    }

    public double getDistanceMeters() {

        double[] pose =
            limelight.getEntry("botpose_targetspace")
                     .getDoubleArray(new double[6]);

        if (pose.length < 6) return 0.0;

        double x = pose[0];
        double z = pose[2];

        return Math.sqrt(x * x + z * z);
    }

    public double[] getBotPoseTargetSpace() {
        return limelight.getEntry("botpose_targetspace")
                .getDoubleArray(new double[6]);
    }

    public Pose2d getBotPoseField() {

        String entryName = "botpose_wpiblue";

        if (DriverStation.getAlliance().isPresent() &&
            DriverStation.getAlliance().get() == DriverStation.Alliance.Red) {

            entryName = "botpose_wpired";
        }

        double[] pose = limelight
            .getEntry(entryName)
            .getDoubleArray(new double[6]);

        if (pose.length < 6) return null;

        return new Pose2d(
            pose[0],
            pose[1],
            Rotation2d.fromDegrees(pose[5])
        );
    }
}
