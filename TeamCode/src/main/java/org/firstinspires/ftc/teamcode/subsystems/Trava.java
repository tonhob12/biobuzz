package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import dev.easyfamily.EasyStack.components.EasySubsystemComponent;
import dev.easyfamily.EasyStack.hardware.Motors.EasyMotor;
import dev.easyfamily.EasyStack.hardware.Servo.EasyServo;
import dev.easyfamily.EasyStack.subsytem.EasySubsystemBase;

public class Trava extends EasySubsystemBase {
    private EasyServo ServoTrava;

    @Override
    public void init(HardwareMap hardwareMap) {
        ServoTrava = new EasyServo(hardwareMap, "servoTrava");
    }

    public void setTrava() {
        ServoTrava.setPosition(0.5);
    }
    public void soltaTrava() {
        ServoTrava.setPosition(0);
    }
}
