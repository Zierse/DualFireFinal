package frc.robot.subsystems;

import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.FeedbackSensor;
import com.revrobotics.spark.SparkBase.ControlType;
import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class ClimberTeste extends SubsystemBase {

  private static final int kClimberId = 12; // ajuste

  // Mecânica
  @SuppressWarnings("unused")
  private static final double kGearRatioMotorToScrew = 12.0; // 3:1 * 4:1
  @SuppressWarnings("unused")
  private static final double kLeadMmPerRev = 8.0; // <<< COLOQUE O LEAD REAL do seu atuador (mm por volta)
  // Limites seguros (ajuste medindo o curso)
  @SuppressWarnings("unused")
  private static final double kMinMm = 0.0;
  @SuppressWarnings("unused")
  private static final double kMaxMm = 400;

  // Controle
  private static final double kP = 0.4;     // chute inicial (vai variar MUITO)
  private static final double kOutMax = 0.8; // limita força
  @SuppressWarnings("unused")
  private static final double kCruiseMmPerSec = 1200;

  private final SparkMax motor = new SparkMax(kClimberId, MotorType.kBrushless);
  private final SparkMaxConfig cfg = new SparkMaxConfig();
  private SparkClosedLoopController cl;

  private boolean zeroed = false;

  public ClimberTeste() {
    configure();
    stop();
  }

  private void configure() {
    cfg.idleMode(IdleMode.kCoast)
       .smartCurrentLimit(50)
       .inverted(true);

    // Converter encoder para mm
    cfg.encoder
       .positionConversionFactor(1)                 // mm por rotação do motor
       .velocityConversionFactor(1);         // mm/s por RPM

    cfg.closedLoop
       .feedbackSensor(FeedbackSensor.kPrimaryEncoder)
       .pid(kP, 0.0, 0.0)
       .outputRange(-kOutMax, kOutMax)
       .positionWrappingEnabled(false);

    // Soft limits em mm (porque positionConversionFactor está em mm)
    // cfg.softLimit
    //    .reverseSoftLimit(kMinMm)
    //    .forwardSoftLimit(kMaxMm)
    //    .reverseSoftLimitEnabled(true)
    //    .forwardSoftLimitEnabled(true);

    // MAXMotion (valores em “unidade por segundo” conforme seus conv factors)
    // cfg.closedLoop.maxMotion
    //    .cruiseVelocity(kCruiseMmPerSec)
    //    .maxAcceleration(kAccelMmPerSec2);

    motor.configure(cfg, ResetMode.kResetSafeParameters, PersistMode.kNoPersistParameters);

    cl = motor.getClosedLoopController();
  }

  public void zeroHere() {
    // Você coloca o atuador no “zero mecânico” antes do jogo e chama isso.
    motor.getEncoder().setPosition(0.0);
    zeroed = true;
  }

  public boolean isZeroed() {
    return zeroed;
  }

  public double getMm() {
    return motor.getEncoder().getPosition();
  }

  public void setMm(double mm) {
    // if (!zeroed) return;
    // mm = Math.max(kMinMm, Math.min(kMaxMm, mm));
    cl.setSetpoint(mm, ControlType.kPosition);
  }

  public void stop() {
    motor.set(0);
  }

  // Commands pra RobotContainer / PathPlanner
  public Command zeroHereCmd() {
    return Commands.runOnce(this::zeroHere, this);
  }

  public Command goToMmCmd(double mm) {
    return Commands.runOnce(() -> setMm(mm), this);
  }

  public Command stopCmd() {
    return Commands.runOnce(this::stop, this);
  }

  // Manual (só se você quiser ter um “override”)
  public Command manualCmd(double duty) {
    return run(() -> motor.set(duty));
  }
  @Override
  public void periodic() {
      SmartDashboard.putNumber("Encoder Climber", motor.getEncoder().getPosition());
  }
}