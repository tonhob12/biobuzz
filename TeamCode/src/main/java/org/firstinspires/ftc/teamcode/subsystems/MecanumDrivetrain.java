package org.firstinspires.ftc.teamcode.subsystems;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;

import com.qualcomm.robotcore.hardware.HardwareMap;

import dev.easyfamily.EasyStack.opmode.EasyOpMode;
import dev.easyfamily.EasyStack.hardware.Motors.EasyMotor;
import dev.easyfamily.EasyStack.hardware.Motors.EasyMotorType;
import dev.easyfamily.EasyStack.gamepad.EasyGamepad;
import dev.easyfamily.EasyStack.subsytem.EasySubsystemBase;
import dev.easyfamily.EasyStack.Commands.EasyCommandScheduler;
import dev.easyfamily.EasyStack.dashboard.EasyDash;
import dev.easyfamily.EasyStack.drivebase.EasyMecanumDrive;
public class MecanumDrivetrain {
    //Variáveis dos motores
    public EasyMotor FR;
    public EasyMotor FL;
    public EasyMotor TR;
    public EasyMotor TL;

    public EasyMecanumDrive drive;

    //Setting mecanum drivetrain
    public MecanumDrivetrain(HardwareMap hardwareMap) {

        FR = new EasyMotor(hardwareMap, "FR", EasyMotorType.GOBILDA_312);
        FL = new EasyMotor(hardwareMap, "FL", EasyMotorType.GOBILDA_312);
        TR = new EasyMotor(hardwareMap, "TR", EasyMotorType.GOBILDA_312);
        TL = new EasyMotor(hardwareMap, "TL", EasyMotorType.GOBILDA_312);

        drive = new EasyMecanumDrive(FR, FL, TR, TL);
    }

    public void stop() {
        drive.stop();
    }
}
