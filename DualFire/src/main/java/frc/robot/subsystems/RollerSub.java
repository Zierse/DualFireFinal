package frc.robot.subsystems;

import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.SparkBase.ResetMode;
import com.revrobotics.spark.SparkBase.PersistMode;

import edu.wpi.first.wpilibj2.command.SubsystemBase;

import frc.robot.Constants.RollerConst;

public class RollerSub extends SubsystemBase {

    private final SparkMax motor = new SparkMax(RollerConst.ROLLER_FUEL_MOTOR, MotorType.kBrushless);

    @SuppressWarnings("removal")
    public RollerSub() {

        SparkMaxConfig cfg = new SparkMaxConfig();

        cfg.idleMode(IdleMode.kCoast)
           .inverted(false)
           .smartCurrentLimit(60)
           .voltageCompensation(12.0);

        motor.configure(cfg,ResetMode.kResetSafeParameters,PersistMode.kPersistParameters);
    }

    public void spinIn() {
        motor.set(RollerConst.ROLLER_SPEED);
    }

    public void SpinReverseON() {
        motor.set(RollerConst.REVERSE_ROLLER_SPEED);
    }

    public void SpinOUT() {
        motor.set(RollerConst.OUT_ROLLER_SPEED);
    }

    public void stop() {
        motor.set(0);
    }
}
