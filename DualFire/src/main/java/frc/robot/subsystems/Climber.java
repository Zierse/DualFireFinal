// package frc.robot.subsystems;

// import com.revrobotics.RelativeEncoder;
// import com.revrobotics.spark.SparkBase.PersistMode;
// import com.revrobotics.spark.SparkBase.ResetMode;
// import com.revrobotics.spark.SparkLowLevel.MotorType;
// import com.revrobotics.spark.SparkMax;
// import com.revrobotics.spark.config.SparkMaxConfig;

// import edu.wpi.first.math.MathUtil;
// import edu.wpi.first.wpilibj.DigitalInput;
// import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
// import edu.wpi.first.wpilibj2.command.SubsystemBase;

// import frc.robot.Constants.ClimberConst;

// public class Climber extends SubsystemBase {

//     private final SparkMax climberMotor = new SparkMax(ClimberConst.CLIMBER_MOTOR, MotorType.kBrushless);

//     private final RelativeEncoder encoder = climberMotor.getEncoder();

//     private final DigitalInput limitSwitch = new DigitalInput(0);

//     private static final double HOMING_SPEED = -0.8;
//     private static final double MOVE_SPEED = 1;
//     private static final double POSITION_TOLERANCE = 3.0;
//     private static final double SETPOINT_SPEED = 5.0;

//     private double currentSetpoint = 0;

//     public enum ClimberState {
//         HOMING,
//         ACTIVE,
//         DISABLED
//     }

//     private ClimberState state = ClimberState.DISABLED;

//     @SuppressWarnings("deprecation")
//     public Climber() {

//         SparkMaxConfig cfg = new SparkMaxConfig();

//         cfg.inverted(true)
//                 .idleMode(SparkMaxConfig.IdleMode.kBrake)
//                 .smartCurrentLimit(40)
//                 .voltageCompensation(12.0);

//         climberMotor.configure(cfg,
//                 ResetMode.kResetSafeParameters,
//                 PersistMode.kPersistParameters);

//         encoder.setPosition(0);
//     }

//     public void enableClimber() {
//         state = ClimberState.HOMING;
//     }

//     @Override
//     public void periodic() {

//         boolean limitPressed = !limitSwitch.get(); 
//         double position = encoder.getPosition();

//         if (state == ClimberState.DISABLED) {
//             climberMotor.stopMotor();
//             return;
//         }

//         switch (state) {

//     case HOMING:

//         if (!limitPressed) {
//             climberMotor.set(HOMING_SPEED);
//         } else {
//             climberMotor.stopMotor();
//             encoder.setPosition(0);
//             currentSetpoint = 0;
//             state = ClimberState.ACTIVE;
//         }
//         break;

//     case ACTIVE:

//         if (limitPressed && position < 0) {
//             encoder.setPosition(0);
//             currentSetpoint = 0;
//         }

//         double error = currentSetpoint - position;

//         if (Math.abs(error) < POSITION_TOLERANCE) {
//             climberMotor.set(0);
//         } 
//         else if (error > 0) {
//             climberMotor.set(MOVE_SPEED);
//         } 
//         else {
//             climberMotor.set(-MOVE_SPEED);
//         }

//         break;

//     case DISABLED:
//         climberMotor.stopMotor();
//         break;
// }

//         SmartDashboard.putString("Climber/State", state.name());
//         SmartDashboard.putNumber("Climber/Position", position);
//         SmartDashboard.putBoolean("Climber/Limit", limitPressed);
//         SmartDashboard.putNumber("Climber/Setpoint", currentSetpoint);
//     }

//     public void cycleClimber() {

//         if (state != ClimberState.ACTIVE)
//             return;

//         if (currentSetpoint == 0 || currentSetpoint == ClimberConst.HANG_HEIGHT) {
//             currentSetpoint = ClimberConst.CLIMB_HEIGHT;
//         } else if (currentSetpoint == ClimberConst.CLIMB_HEIGHT) {
//             currentSetpoint = ClimberConst.HANG_HEIGHT;
//         }
//     }

//     public void startHoming() {
//         state = ClimberState.HOMING;
//     }

//     public void manualControl(double axis) {

//     if (state != ClimberState.ACTIVE)
//         return;

//     axis = MathUtil.applyDeadband(axis, 0.1);

//     currentSetpoint += axis * SETPOINT_SPEED;

//     currentSetpoint = MathUtil.clamp(
//             currentSetpoint,
//             0,
//             ClimberConst.CLIMB_HEIGHT);
// }
// }