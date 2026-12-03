package frc.robot;

public class Constants {
    
    public static final class DriveConst{

        public static final int MOTOR_TOP_RIGHT = 1;
        public static final int MOTOR_BOTTOM_RIGHT = 3;
        public static final int MOTOR_BOTTOM_LEFT = 2;
        public static final int MOTOR_TOP_LEFT = 4;

        // traction velocity
        public static final double TURNING_SPEED = 0.2;
        public static final double FORWARD_SPEED = 0.4;

    }

    public static final class IntakeConst {

            public static final double INTAKE_OFF = 0.0;
            public static final double INTAKE_SAFE = 8.8;
            public static final double INTAKE_ON = 14.0;
            
            public static final double INTAKE_BIPOL_A = 8.8;
            public static final double INTAKE_BIPOL_B = 7.0;

            public static final double POS_TOLERANCE = 0.3;
        
            public static final int INTAKE_MOTOR_ESQ = 8;
            public static final int INTAKE_MOTOR_DIR = 9;

             public static final double PID_P = 0.11; 
             public static final double PID_I = 0.0; 
             public static final double PID_D = 0.0;
        }        
    
    public static final class RollerConst {
            public static final int ROLLER_FUEL_MOTOR = 6; 

            public static final double ROLLER_SPEED = 0.38;
            public static final double REVERSE_ROLLER_SPEED = 0.20;
            public static final double OUT_ROLLER_SPEED = -0.60;
        } 

    public static final class BeltConst {
            public static final int BELT_MOTOR = 5; 

            public static final double BELT_SHOOTER = 1;
        }

    public static final class ShooterConst {
            public static final int SHOOTER_MOTOR_RIGHT = 7;
            public static final int SHOOTER_MOTOR_LEFT = 11;
            public static final int FEEDER_MOTOR = 10;

            public static final double SHOOTER_AUTO_VELOCITY = 0.73;

            public static final double SHOOTER_SPEED = 0.70;
            public static final double FEEDER_SPEED = 1;
            public static final double FEEDER_REVERSE_SPEED = 1;

            public static final double RPM_TOLERANCE = 100.0;

            public static final double kFF = 0.0;
            public static final double kP  = 0.0;
            public static final double kI  = 0.0;
            public static final double kD  = 0.0;
        }

    public static final class ClimberConst {
            public static final int CLIMBER_MOTOR = 40; 

            public static final double PID_P = 0.0; 
            public static final double PID_I = 0.0; 
            public static final double PID_D = 0.0;

            public static final double CLIMB_HEIGHT = 595.0; // subir
            public static final double HANG_HEIGHT = 200.0; // pendurar 
        }

    public class AimConst {
            public static final double kP_ROT = 0.025;
            public static final double kI_ROT = 0.0;
            public static final double kD_ROT = 0.002;

            public static final double kP_DIST = 1.0;
            public static final double kI_DIST = 0.001;
            public static final double kD_DIST = 0.01;

            public static final double DISTANCE_TARGET_METERS = 1.5;

            public static final double TOLERANCE_DEGRESS = 1.0;
            public static final double TOLERANCE_DIST_METERS = 0.20;

            public static final double RPM_TARGET = 4200;  // max RPM 5676
        }

    public static final class pathplannerConst {
            public static final double kWheelDiameterMeters = 0.1524; // 6 polegadas
            public static final double kGearRatio = 8.45; // ajuste se for diferente
            public static final double kTrackWidth = 0.431; // DISTaNCIA ENTRE RODAS 

            public static final double kMaxSpeedMetersPerSecond = 3.8;

            public static final double kEncoderMetersPerRotation = 
            (kWheelDiameterMeters * Math.PI) / kGearRatio;
    }

    public static final class LEDConst {}

}
