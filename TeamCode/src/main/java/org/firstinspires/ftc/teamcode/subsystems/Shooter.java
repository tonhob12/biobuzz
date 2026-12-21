
package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import dev.easyfamily.EasyStack.Commands.EasyCommand;
import dev.easyfamily.EasyStack.dashboard.EasyDash;
import dev.easyfamily.EasyStack.dashboard.EasyTunable;
import dev.easyfamily.EasyStack.hardware.Motors.EasyMotor;
import dev.easyfamily.EasyStack.hardware.Motors.EasyMotorGroup;
import dev.easyfamily.EasyStack.hardware.Motors.EasyMotorType;
import dev.easyfamily.EasyStack.subsytem.EasySubsystemBase;

public class Shooter extends EasySubsystemBase {

    @EasyTunable
    public static double TARGET_RPM = 3000;

    private EasyMotor motor1;
    private EasyMotor motor2;

    private EasyMotorGroup ShooterMotors;

    private double targetRpm = 0;

    @Override
    public void init(HardwareMap hardwareMap) {

        motor1 = new EasyMotor(hardwareMap, "shooter1", EasyMotorType.GOBILDA_6000)
                .setVelocityPIDF(0.002, 0, 0, 0.0004)
                .floatMode();

        motor2 = new EasyMotor(hardwareMap, "shooter2", EasyMotorType.GOBILDA_6000)
                .setVelocityPIDF(0.002, 0, 0, 0.0004)
                .floatMode();
        ShooterMotors = new EasyMotorGroup(motor1, motor2);
        EasyDash.tunables(Shooter.class);
    }

    @Override
    public void loop() {

        if (targetRpm > 0) {
            ShooterMotors.setRPM(targetRpm);
        } else {
            ShooterMotors.setPower(0);
        }

        EasyDash.put("Flywheel 1 RPM", motor1.getRPM());
        EasyDash.put("Flywheel 2 RPM", motor2.getRPM());
    }

    public boolean atSpeed() {
        return motor1.isAtRPM() && motor2.isAtRPM();
    }

    public EasyCommand shoot() {
        return runEnd(
                () -> targetRpm = TARGET_RPM,
                () -> targetRpm = 0
        );
    }

    public void setTargetRpm(double rpm) {
        targetRpm = Math.max(0, rpm);
    }

    public double getTargetRpm() {
        return targetRpm;
    }

    public void startShooter() {
        targetRpm = TARGET_RPM;
    }

    public void stopShooter() {
        targetRpm = 0;
    }
    public void stop() {
        ShooterMotors.stop();
    }

}
