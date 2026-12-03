package frc.robot.subsystems;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;

import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.RelativeEncoder;

import frc.robot.Constants.ShooterConst;

public class ShooterSub extends SubsystemBase {

    private final SparkMax shooterDIR = new SparkMax(ShooterConst.SHOOTER_MOTOR_RIGHT, MotorType.kBrushless);
    private final SparkMax shooterESQ = new SparkMax(ShooterConst.SHOOTER_MOTOR_LEFT, MotorType.kBrushless);
    private final SparkMax feeder = new SparkMax(ShooterConst.FEEDER_MOTOR, MotorType.kBrushless);

    private final RelativeEncoder encoderDIR = shooterDIR.getEncoder();

    private double shooterPower = 0.54; // velocidade da limelight automatico

    private static final double AUTO_POWER = ShooterConst.SHOOTER_AUTO_VELOCITY; 

    public void setSpeedLevel(int level) {

        switch(level) {
            case 1: shooterPower = 0.25; break; // mudar aqui tambem para a mesma velocidade da limelight
            case 2: shooterPower = 0.15; break;
            case 3: shooterPower = 0.3; break;
            case 4: shooterPower = 0.4; break;
            default: shooterPower = 0.45;
        }
    }

    public void shooterON() {

        shooterDIR.set(shooterPower);
        shooterESQ.set(shooterPower);
    }

    public void enableAutoRPM() {

        shooterDIR.set(AUTO_POWER);
        shooterESQ.set(AUTO_POWER);
    }

    public void shooterOFF() {

        shooterDIR.stopMotor();
        shooterESQ.stopMotor();
        feeder.stopMotor();
    }

    public void feederON() {
        feeder.set(ShooterConst.FEEDER_SPEED);
    }

    public void feederOFF() {
        feeder.stopMotor();
    }

    public void feederReverseON() {
        feeder.set(-ShooterConst.FEEDER_REVERSE_SPEED);
    }

    @Override
    public void periodic() {

        SmartDashboard.putNumber(
            "Shooter/Velocity",
            encoderDIR.getVelocity()
        );

        SmartDashboard.putNumber(
            "Shooter/Power",
            AUTO_POWER
        );
    }
}