package frc.robot.subsystems;

import com.revrobotics.RelativeEncoder;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkBase.ResetMode;
import com.revrobotics.spark.SparkBase.PersistMode;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

import frc.robot.Constants.IntakeConst;

public class IntakeFuelSub extends SubsystemBase {

    private final SparkMax motorEsq = new SparkMax(
        IntakeConst.INTAKE_MOTOR_ESQ,
        MotorType.kBrushless
    );

    private final SparkMax motorDir = new SparkMax(
        IntakeConst.INTAKE_MOTOR_DIR,
        MotorType.kBrushless
    );

    private final RelativeEncoder encoderEsq = motorEsq.getEncoder();

    private final PIDController pid = new PIDController(
        IntakeConst.PID_P,
        IntakeConst.PID_I,
        IntakeConst.PID_D
    );

    private double setpoint = IntakeConst.INTAKE_OFF;

    @SuppressWarnings("removal")
    public IntakeFuelSub() {
        // Motor esquerdo: líder controlado pelo PID.
        SparkMaxConfig cfgEsq = new SparkMaxConfig();

        cfgEsq
            .idleMode(IdleMode.kBrake)
            .inverted(false)
            .smartCurrentLimit(40)
            .voltageCompensation(12.0);

        cfgEsq.encoder
            .positionConversionFactor(1.0)
            .velocityConversionFactor(1.0);

        motorEsq.configure(
            cfgEsq,
            ResetMode.kResetSafeParameters,
            PersistMode.kPersistParameters
        );

        // Motor direito: segue o esquerdo com saída invertida.
        SparkMaxConfig cfgDir = new SparkMaxConfig();

        cfgDir
            .follow(motorEsq, true)
            .idleMode(IdleMode.kBrake)
            .smartCurrentLimit(40)
            .voltageCompensation(12.0);

        motorDir.configure(
            cfgDir,
            ResetMode.kResetSafeParameters,
            PersistMode.kPersistParameters
        );

        // Considera a posição física atual como zero.
        encoderEsq.setPosition(0.0);

        pid.setTolerance(IntakeConst.POS_TOLERANCE);
    }

    @Override
    public void periodic() {
        double position = encoderEsq.getPosition();

        double output = pid.calculate(position, setpoint);

        output = MathUtil.clamp(output, -0.20, 0.20);

        // O motor direito acompanha automaticamente o líder.
        motorEsq.set(output);

        SmartDashboard.putNumber("Intake/Setpoint", setpoint);
        SmartDashboard.putNumber("Intake/Position", position);
        SmartDashboard.putBoolean("Intake/AtSetpoint", pid.atSetpoint());
        SmartDashboard.putNumber("Intake/Output", output);
    }

    public void goToZero() {
        setpoint = IntakeConst.INTAKE_OFF;
    }

    public void goToSafe() {
        setpoint = IntakeConst.INTAKE_SAFE;
    }

    public void goToColeta() {
        setpoint = IntakeConst.INTAKE_ON;
    }

    public void goToBipolA() {
        setpoint = IntakeConst.INTAKE_BIPOL_A;
    }

    public void goToBipolB() {
        setpoint = IntakeConst.INTAKE_BIPOL_B;
    }

    public void toggle() {
        if (setpoint == IntakeConst.INTAKE_OFF) {
            goToColeta();
        } else {
            goToZero();
        }
    }

    public boolean isAtZero() {
        return Math.abs(setpoint - IntakeConst.INTAKE_OFF) < 0.01;
    }

    public boolean atSetpoint() {
        return pid.atSetpoint();
    }
}