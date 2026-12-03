package frc.robot;

import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.smartdashboard.Field2d;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import edu.wpi.first.wpilibj.DataLogManager;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;

public class Robot extends TimedRobot {

  private Command autonomousCommand;

  private RobotContainer robotContainer;
  private final Field2d field = new Field2d();

  @Override
  public void robotInit() {
  DataLogManager.start();   
  DriverStation.startDataLog(DataLogManager.getLog());
  SmartDashboard.putData("Field", field);

  robotContainer = new RobotContainer();
}

  @Override
  public void robotPeriodic() {
  field.setRobotPose(robotContainer.driveTrain.getPose());

    CommandScheduler.getInstance().run();
  }

  @Override
  public void teleopInit() {
    if (autonomousCommand != null) {
      autonomousCommand.cancel();
    }
    // robotContainer.climber.enableClimber();
    //robotContainer.intakeFuelSub.goToSafe();
  }

  @Override public void autonomousInit() {

    // robotContainer.climber.enableClimber();
    autonomousCommand = robotContainer.getAutonomousCommand();

  if (autonomousCommand != null) {
    autonomousCommand.schedule();

    //robotContainer.intakeFuelSub.goToSafe();
  }
}

  @Override public void autonomousPeriodic() {}
  @Override public void disabledInit() {}
  @Override public void disabledPeriodic() {}
  @Override public void testInit() {
    CommandScheduler.getInstance().cancelAll();
  }
}

