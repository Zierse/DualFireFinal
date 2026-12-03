package frc.robot;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import edu.wpi.first.wpilibj.DriverStation;

import com.pathplanner.lib.auto.NamedCommands;

import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;

import frc.robot.commands.AlignShootCommand;
import frc.robot.commands.DriveCommand;
import frc.robot.commands.FeederReverseCommand;
import frc.robot.commands.IntakeCommand;
import frc.robot.commands.IntakeRevertCommand;
import frc.robot.commands.ShooterManualCommand;
import frc.robot.commands.TrackAprilTagCommand;

import frc.robot.subsystems.DriveTrainSubsystem;
import frc.robot.subsystems.BeltSub;
// import frc.robot.subsystems.Climber;
import frc.robot.subsystems.ClimberTeste;
import frc.robot.subsystems.IntakeFuelSub;
import frc.robot.subsystems.LedSub;
import frc.robot.subsystems.LimelightSub;
import frc.robot.subsystems.RollerSub;
import frc.robot.subsystems.ShooterSub;

import frc.robot.luverlib.controller.XboxController;
import frc.robot.luverlib.pathplanner.PathPlannerHelper;

import com.pathplanner.lib.util.PathPlannerLogging;
import edu.wpi.first.wpilibj.smartdashboard.Field2d;

public class RobotContainer {

    public final IntakeFuelSub intakeFuelSub = new IntakeFuelSub();
    public final RollerSub rollerSub = new RollerSub();
    public final ShooterSub shooterSub = new ShooterSub();
    public final BeltSub esteiraSub = new BeltSub();
    public final LimelightSub limelightSub = new LimelightSub();
    public final DriveTrainSubsystem driveTrain = new DriveTrainSubsystem(limelightSub);
//     public final Climber climber = new Climber();
    public final ClimberTeste climberTeste = new ClimberTeste();
    public final LedSub ledSub = new LedSub();

    private final XboxController driver = new XboxController(0);

    private final SendableChooser<String> autoChooser = new SendableChooser<>();
    private final Field2d field = new Field2d();

    public RobotContainer() {

        PathPlannerLogging.setLogActivePathCallback((poses) -> {
        });
        PathPlannerLogging.setLogTargetPoseCallback((pose) -> {
        });

        SmartDashboard.putData("Field", field);

        driveTrain.setDefaultCommand(new DriveCommand(driveTrain, driver));

        // Shooter
        NamedCommands.registerCommand(
                "Shoot",
                new ShooterManualCommand(shooterSub, esteiraSub, intakeFuelSub, driver, rollerSub, ledSub)
                        .withTimeout(6.5) // tempo total do disparo
        );

        NamedCommands.registerCommand(
                "IntakeOn",
                new InstantCommand(() -> {
                    intakeFuelSub.goToColeta();
                    rollerSub.spinIn();
                }, intakeFuelSub, rollerSub, ledSub));

        NamedCommands.registerCommand(
                "IntakeSafe",
                new InstantCommand(() -> {
                    intakeFuelSub.goToSafe();
                    rollerSub.stop();
                }, intakeFuelSub, rollerSub));

        NamedCommands.registerCommand(
                "IntakeOff",
                new InstantCommand(() -> {
                    intakeFuelSub.goToZero();
                    rollerSub.stop();
                }, intakeFuelSub, rollerSub));

        configureBindings();
        configureAutos();
    }

    private void configureBindings() {

    // collect Intake
    new Trigger(() -> driver.getLBButton())
            .whileTrue(new IntakeCommand(intakeFuelSub, rollerSub, ledSub));

    // Back/View: centraliza a AprilTag somente enquanto estiver segurado.
    new Trigger(() -> driver.getXboxController().getBackButton())
            .and(DriverStation::isTeleopEnabled)
            .whileTrue(new TrackAprilTagCommand(driveTrain, limelightSub));

    // revert Intake
    new Trigger(() -> driver.getLeftAnalogButton())
            .whileTrue(new IntakeRevertCommand(intakeFuelSub, rollerSub, esteiraSub));

    // articulated Intake
    new Trigger(() -> driver.getAButtonPressed())
            .onTrue(new InstantCommand(() -> {
                if (intakeFuelSub.isAtZero()) {
                    intakeFuelSub.goToSafe();
                } else {
                    intakeFuelSub.goToZero();
                }
            }, intakeFuelSub));

    // Shooter manual
    new Trigger(() -> driver.getBButton())
            .whileTrue(new ShooterManualCommand(
                    shooterSub, esteiraSub,
                    intakeFuelSub, driver,
                    rollerSub, ledSub));

    // Revert Feeder
    new Trigger(() -> driver.getRightAnalogButton())
            .whileTrue(new FeederReverseCommand(shooterSub, esteiraSub));

    // Shooter auto
    new Trigger(() -> driver.getRBButton())
            .whileTrue(new AlignShootCommand(
                    driveTrain, shooterSub,
                    esteiraSub, intakeFuelSub,
                    rollerSub, limelightSub, ledSub));

            
        new Trigger(() -> driver.getYButton())
            .onTrue(new InstantCommand(() -> climberTeste.setMm(470), climberTeste));


        new Trigger(() -> driver.getXButtonPressed())
            .onTrue(new InstantCommand(()-> climberTeste.setMm(0), climberTeste));


    // Y → Alterna estagios
//     new Trigger(() -> driver.getYButtonPressed())
//             .onTrue(new InstantCommand(() ->
//                     climber.cycleClimber(), climber));

//     // X → Volta ao zero
//     new Trigger(() -> driver.getXButtonPressed())
//             .onTrue(new InstantCommand(() ->
//                     climber.startHoming(), climber));

//     // Climber manual no joy direito
//     new Trigger(() -> Math.abs(driver.getRightAnalogTopDownReading()) > 0.1) // !!!!
//             .whileTrue(new edu.wpi.first.wpilibj2.command.RunCommand(() ->
//                     climber.manualControl(-driver.getRightAnalogTopDownReading()),
//                     climber));
}

    private void configureAutos() {

        autoChooser.setDefaultOption("Sem Auto", "None");

        // autos name
        autoChooser.addOption("linha", "linha");
        autoChooser.addOption("curva", "curva");
        autoChooser.addOption("teste de tiro", "teste de tiro");
        autoChooser.addOption("principal", "principal");
        autoChooser.addOption("tiro climber", "tiro climber");
        autoChooser.addOption("teste", "teste");
        autoChooser.addOption("tiro", "tiro");

        SmartDashboard.putData("Auto Selector", autoChooser);

        // Debug
        PathPlannerHelper.printAvailableAutos();
    }

    public Command getAutonomousCommand() {

        String selectedAuto = autoChooser.getSelected();
        System.out.println("Selecionado: " + selectedAuto);

        Command auto = PathPlannerHelper.loadAutoCommand(selectedAuto);
        System.out.println("Comando retornado: " + auto);

        return auto;
    }
}
