package frc.robot.subsystems;

import edu.wpi.first.wpilibj.AddressableLED;
import edu.wpi.first.wpilibj.AddressableLEDBuffer;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class LedSub extends SubsystemBase {

    public enum LedMode {
        NORMAL,
        SHOOTING,
        GREEN
    }

    private LedMode currentMode = LedMode.NORMAL;

    public void setMode(LedMode mode) {
        if (currentMode != mode) {

            currentMode = mode;

            blinkState = true;
            normalMoveTimer.reset();
            shootBlinkTimer.reset();
            greenBlinkTimer.reset();
        }
    }

    // config
    private static final int PWM_PORT = 1;
    private static final int LED_LENGTH = 14;

    // normal mode settings
    private static final double NORMAL_MOVE_SPEED = 0.001;
    private static final double NORMAL_BLINK_SPEED = 0.05;

    // shooter mode settings
    private static final double SHOOT_BLINK_SPEED = 0.5;

    // GREEN MODE SETTINGS
    private static final double GREEN_BLINK_SPEED = 0.5;

    private static final int NUMBER_OF_STRIPS = 3;
    private static final int SPACING = 6;
    private static final int GRADIENT_SIZE = 3;

    private final AddressableLED led;
    private final AddressableLEDBuffer buffer;

    private int position = 0;

    private final Timer normalMoveTimer = new Timer();
    private final Timer shootBlinkTimer = new Timer();
    private final Timer greenBlinkTimer = new Timer();

    private boolean blinkState = true;

    public LedSub() {

        led = new AddressableLED(PWM_PORT);
        buffer = new AddressableLEDBuffer(LED_LENGTH);

        led.setLength(LED_LENGTH);
        led.start();

        normalMoveTimer.start();
        shootBlinkTimer.start();
        greenBlinkTimer.start();
    }

    @Override
    public void periodic() {

        if (currentMode == LedMode.SHOOTING) {

            if (shootBlinkTimer.get() >= SHOOT_BLINK_SPEED) {
                blinkState = !blinkState;
                shootBlinkTimer.reset();
            }

            for (int i = 0; i < LED_LENGTH; i++) {
                buffer.setRGB(i,
                        blinkState ? 255 : 0,
                        0,
                        0);
            }

            led.setData(buffer);
            return;
        }

        if (currentMode == LedMode.GREEN) { // pode renomear depois para BLUE se quiser

    if (greenBlinkTimer.get() >= GREEN_BLINK_SPEED) {
        blinkState = !blinkState;
        greenBlinkTimer.reset();
    }

    for (int i = 0; i < LED_LENGTH; i++) {

        buffer.setRGB(i,
                0,                   
                0,                     
                blinkState ? 255 : 0);  
    }

    led.setData(buffer);
    return;
}

        if (normalMoveTimer.get() >= NORMAL_MOVE_SPEED) {

            position++;
            if (position >= LED_LENGTH) position = 0;

            normalMoveTimer.reset();
        }

        if (normalMoveTimer.get() >= NORMAL_BLINK_SPEED) {
            blinkState = !blinkState;
        }

        for (int i = 0; i < LED_LENGTH; i++) {
            buffer.setRGB(i, 0, 0, 0);
        }

        for (int strip = 0; strip < NUMBER_OF_STRIPS; strip++) {

            int basePos = (position + strip * SPACING) % LED_LENGTH;

            for (int g = 0; g < GRADIENT_SIZE; g++) {

                int ledIndex = (basePos + g) % LED_LENGTH;

                switch (g) {
                    case 0 -> buffer.setRGB(ledIndex, 255, 0, 20);
                    case 1 -> buffer.setRGB(ledIndex, 255, 0, 0);
                    case 2 -> buffer.setRGB(ledIndex, 255, 0, 60);
                }
            }
        }

        led.setData(buffer);
    }
}