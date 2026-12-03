package frc.robot.subsystems;

import edu.wpi.first.cscore.UsbCamera;
import edu.wpi.first.cameraserver.CameraServer;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class FisheyeCameraSub extends SubsystemBase {

    private UsbCamera camera;

    public enum ResolutionMode {
        VERY_LOW,   // 160x120
        LOW,        // 320x240
        MEDIUM,     // 424x240
        HIGH,       // 640x480
        HD          // 800x600
    }

    public enum FPSMode {
        SAFE,       // 20 FPS
        NORMAL,     // 30 FPS
        FAST        // 40 FPS 
    }

    public FisheyeCameraSub() {

        try {

            camera = CameraServer.startAutomaticCapture(0);

            // Config padrão segura para competição
            setResolution(ResolutionMode.LOW);
            setFPS(FPSMode.NORMAL);
            setBrightness(50);

            camera.setExposureAuto();
            camera.setWhiteBalanceAuto();

            SmartDashboard.putString("Camera Status", "OK");

        } catch (Exception e) {

            camera = null;

            SmartDashboard.putString("Camera Status", "ERROR");
            System.out.println("Camera failed to start: " + e.getMessage());
        }
    }

    public void setResolution(ResolutionMode mode) {
        if (camera == null) return;

        switch (mode) {
            case VERY_LOW:
                camera.setResolution(160, 120);
                break;

            case LOW:
                camera.setResolution(320, 240);
                break;

            case MEDIUM:
                camera.setResolution(424, 240);
                break;

            case HIGH:
                camera.setResolution(640, 480);
                break;

            case HD:
                camera.setResolution(800, 600);
                break;
        }

        SmartDashboard.putString("Camera Resolution Mode", mode.name());
    }

    public void setFPS(FPSMode mode) {
        if (camera == null) return;

        switch (mode) {
            case SAFE:
                camera.setFPS(20);
                break;

            case NORMAL:
                camera.setFPS(30);
                break;

            case FAST:
                camera.setFPS(40);
                break;
        }

        SmartDashboard.putString("Camera FPS Mode", mode.name());
    }

    public void setBrightness(int value) {
        if (camera == null) return;
        camera.setBrightness(value);
    }

    public void setExposureManual(int value) {
        if (camera == null) return;
        camera.setExposureManual(value);
    }

    public void setExposureAuto() {
        if (camera == null) return;
        camera.setExposureAuto();
    }

    public void setWhiteBalanceManual(int value) {
        if (camera == null) return;
        camera.setWhiteBalanceManual(value);
    }

    public void setWhiteBalanceAuto() {
        if (camera == null) return;
        camera.setWhiteBalanceAuto();
    }

    public void stopCamera() {
        if (camera != null) {
            camera.close();
        }
    }

    @Override
    public void periodic() {

        if (camera == null) {
            SmartDashboard.putString("Camera Status", "NOT CONNECTED");
            return;
        }

        SmartDashboard.putNumber("Camera Actual FPS", camera.getActualFPS());
        SmartDashboard.putNumber("Camera Brightness", camera.getBrightness());
    }
}
