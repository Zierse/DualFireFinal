package frc.robot.subsystems;


import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.SparkBase.ResetMode;
import com.revrobotics.spark.SparkBase.PersistMode;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.BeltConst;

public class BeltSub extends SubsystemBase {

    private SparkMax motor = new SparkMax(BeltConst.BELT_MOTOR, MotorType.kBrushless);
    @SuppressWarnings("removal")
    public BeltSub() {

    SparkMaxConfig cfg = new SparkMaxConfig();

    cfg.idleMode(IdleMode.kCoast)
       .inverted(false)
       .smartCurrentLimit(60)
       .voltageCompensation(12.0);

    motor.configure(cfg,ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    
}
    public void BeltON() {
        motor.set(BeltConst.BELT_SHOOTER);
    }

    public void BeltOFF() {
        motor.set(0);
    }

    public void BeltReverseON() {
        motor.set(-BeltConst.BELT_SHOOTER);
    }
}
