package frc.robot.subsystems;

import com.revrobotics.RelativeEncoder;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkBase.PersistMode;
import com.revrobotics.spark.SparkBase.ResetMode;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;

import com.ctre.phoenix6.hardware.Pigeon2;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.config.RobotConfig;
import com.pathplanner.lib.controllers.PPLTVController;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import edu.wpi.first.apriltag.AprilTagFields;

import edu.wpi.first.math.controller.SimpleMotorFeedforward;
import edu.wpi.first.math.estimator.DifferentialDrivePoseEstimator;
import edu.wpi.first.math.geometry.*;
import edu.wpi.first.math.kinematics.*;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj.smartdashboard.Field2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;

import org.littletonrobotics.junction.Logger;

import frc.robot.Constants;
import frc.robot.Constants.pathplannerConst;

public class DriveTrainSubsystem extends SubsystemBase {

    private final SparkMax motorEsqLeader =
        new SparkMax(Constants.DriveConst.MOTOR_TOP_LEFT, MotorType.kBrushless);

    private final SparkMax motorDirLeader =
        new SparkMax(Constants.DriveConst.MOTOR_TOP_RIGHT, MotorType.kBrushless);

    private final SparkMax motorEsqFollower =
        new SparkMax(Constants.DriveConst.MOTOR_BOTTOM_LEFT, MotorType.kBrushless);

    private final SparkMax motorDirFollower =
        new SparkMax(Constants.DriveConst.MOTOR_BOTTOM_RIGHT, MotorType.kBrushless);

    private final RelativeEncoder encoderEsq;
    private final RelativeEncoder encoderDir;

    private final Pigeon2 gyro = new Pigeon2(20);

    private final DifferentialDriveKinematics kinematics =
        new DifferentialDriveKinematics(pathplannerConst.kTrackWidth);

    private final DifferentialDrivePoseEstimator poseEstimator;

    private final SimpleMotorFeedforward feedforward =
        new SimpleMotorFeedforward(0.30, 2.3); //0.30

    private final LimelightSub limelight;

    private final Field2d field = new Field2d();

    @SuppressWarnings("removal")
    public DriveTrainSubsystem(LimelightSub limelight) {

        this.limelight = limelight;

        try {
            AprilTagFieldLayout.loadField(
                AprilTagFields.k2025ReefscapeWelded
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        SparkMaxConfig cfgEsqL = new SparkMaxConfig();
        SparkMaxConfig cfgDirL = new SparkMaxConfig();
        SparkMaxConfig cfgEsqS = new SparkMaxConfig();
        SparkMaxConfig cfgDirS = new SparkMaxConfig();

        cfgEsqL.inverted(false)
               .idleMode(IdleMode.kBrake)
               .smartCurrentLimit(40);

        cfgDirL.inverted(true)
               .idleMode(IdleMode.kBrake)
               .smartCurrentLimit(40);

        cfgEsqS.follow(motorEsqLeader);
        cfgDirS.follow(motorDirLeader);

        motorEsqLeader.configure(cfgEsqL, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
        motorDirLeader.configure(cfgDirL, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
        motorEsqFollower.configure(cfgEsqS, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
        motorDirFollower.configure(cfgDirS, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

        encoderEsq = motorEsqLeader.getEncoder();
        encoderDir = motorDirLeader.getEncoder();

        poseEstimator = new DifferentialDrivePoseEstimator(
            kinematics,
            getHeading(),
            0,
            0,
            new Pose2d()
        );

        SmartDashboard.putData("Field", field);

        configureAutoBuilder();
    }

    @Override
    public void periodic() {

        poseEstimator.update(
            getHeading(),
            encoderEsq.getPosition() * pathplannerConst.kEncoderMetersPerRotation,
            encoderDir.getPosition() * pathplannerConst.kEncoderMetersPerRotation
        );

        if (limelight.hasTarget()) {
            Pose2d visionPose = limelight.getBotPoseField();
            if (visionPose != null) {
                poseEstimator.addVisionMeasurement(
                    visionPose,
                    Timer.getFPGATimestamp()
                );
            }
        }

        Pose2d pose2d = getPose();

        Logger.recordOutput("Odometry/Robot", pose2d);

        field.setRobotPose(pose2d);
    }

    public Pose2d getPose() {
        return poseEstimator.getEstimatedPosition();
    }

    public Rotation2d getHeading() {
        return Rotation2d.fromDegrees(
            gyro.getYaw().getValueAsDouble()
        );
    }

    public void moveRobot(double frenteTras, double giro) {
        motorEsqLeader.set(frenteTras + giro);
        motorDirLeader.set(frenteTras - giro);
    }

    public void stop() {
        motorEsqLeader.stopMotor();
        motorDirLeader.stopMotor();
    }

    private void configureAutoBuilder() {
        try {
            RobotConfig config = RobotConfig.fromGUISettings();

            AutoBuilder.configure(
                this::getPose,
                this::resetPose,
                this::getRobotRelativeSpeeds,
                this::driveAuto,
                new PPLTVController(0.02),
                config,
                () -> DriverStation.getAlliance()
                        .map(a -> a == DriverStation.Alliance.Red)
                        .orElse(false),
                this
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void resetPose(Pose2d pose) {

        encoderEsq.setPosition(0);
        encoderDir.setPosition(0);

        gyro.setYaw(pose.getRotation().getDegrees());

        poseEstimator.resetPosition(
            pose.getRotation(),
            0,
            0,
            pose
        );
    }

    public DifferentialDriveWheelSpeeds getWheelSpeeds() {
        return new DifferentialDriveWheelSpeeds(
            encoderEsq.getVelocity()
                * pathplannerConst.kEncoderMetersPerRotation / 60.0,
            -encoderDir.getVelocity()
                * pathplannerConst.kEncoderMetersPerRotation / 60.0
        );
    }

    public ChassisSpeeds getRobotRelativeSpeeds() {
        return kinematics.toChassisSpeeds(getWheelSpeeds());
    }

    public void driveAuto(ChassisSpeeds speeds) {

        var wheelSpeeds = kinematics.toWheelSpeeds(speeds);

        wheelSpeeds.desaturate(
            pathplannerConst.kMaxSpeedMetersPerSecond
        );

        double leftVolts =
            feedforward.calculate(wheelSpeeds.leftMetersPerSecond);

        double rightVolts =
            feedforward.calculate(wheelSpeeds.rightMetersPerSecond);

        motorEsqLeader.setVoltage(leftVolts);
        motorDirLeader.setVoltage(rightVolts);
    }
}