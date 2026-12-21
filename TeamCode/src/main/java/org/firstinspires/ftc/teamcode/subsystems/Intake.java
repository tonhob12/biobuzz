package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import dev.easyfamily.EasyStack.components.EasySubsystemComponent;
import dev.easyfamily.EasyStack.hardware.Motors.EasyMotor;
import dev.easyfamily.EasyStack.subsytem.EasySubsystemBase;

public class Intake extends EasySubsystemBase {
    private EasyMotor motorIntake;

    @Override
    public void init(HardwareMap hardwareMap) {
        motorIntake = new EasyMotor(hardwareMap, "intake");
    }

    public void Intakear(double power) {
        motorIntake.setPower(power);
    }

    public void stop() {
        motorIntake.stop();
    }
}
