package org.firstinspires.ftc.teamcode.teleops;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.MecanumDrivetrain;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Trava;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import dev.easyfamily.EasyStack.Camera.EasyLimelight;
import dev.easyfamily.EasyStack.dashboard.EasyDash;
import dev.easyfamily.EasyStack.gamepad.EasyGamepad;
import dev.easyfamily.EasyStack.components.EasySubsystemComponent;
import dev.easyfamily.EasyStack.hardware.Sensors.EasyRevIMU;
import dev.easyfamily.EasyStack.license.EasyLicense;
import dev.easyfamily.EasyStack.opmode.EasyOpMode;

@TeleOp(name = "TeleOp 01")
class teleop01 extends EasyOpMode{
    public MecanumDrivetrain drivetrain;
    private EasyRevIMU imu;
    EasyGamepad gm1 = new EasyGamepad(gamepad1);
    EasyGamepad gm2 = new EasyGamepad(gamepad2);
    public Intake intake;
    private Shooter shooter;

    private Trava trava;
    private Turret turret;

    private EasyLimelight limelight;
    private boolean lastUp = false;
    private boolean lastDown = false;

    private boolean shooterOn = false;
    private Follower follower;

    @Override
    public void initialize() {
        EasyLicense.setKey("ES1-eyJ2IjoxLCJ0ZWFtIjoxNzc0MiwiaWF0IjoxNzk1MTEwNjM4LCJleHAiOjE4MDI4ODY2Mzh9.MEUCICQn_-nQMSpMLaMWPmud1Wzc_IadHmOoscJVw9so0GRDAiEAuETVChGu3Q8tDVa0h4MI1l3fLqkkGjEBV2WCHCjZQ5g");
        //Inicialização drivetrain
        drivetrain = new MecanumDrivetrain(hardwareMap);
        imu = new EasyRevIMU(
                hardwareMap,
                "imu",
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD);

        follower = Constants.create(hardwareMap);
        follower.setPose(PoseFactory.degrees().of(132, 8, 90));

        limelight = new EasyLimelight(hardwareMap, "limelight")
                .setMount(10, 30, DistanceUnit.CM)
                .setPipeline(0);
        limelight.start();

        //Inicialização subsistemas
        intake = new Intake();
        shooter = new Shooter();
        trava = new Trava();
        turret = new Turret();
        addComponents(new EasySubsystemComponent(intake));
        addComponents(new EasySubsystemComponent(shooter));
        addComponents(new EasySubsystemComponent(trava));
        addComponents(new EasySubsystemComponent(turret));
        Turret.setAlliance(Turret.Alliance.BLUE);
    }

    @Override
    public void onUpdate() {
        // Atualiza a localização do Pedro Pathing (mesmo no TeleOp)
        follower.update();
        limelight.update();
        gm1.update();
        gm2.update();
        if (limelight.hasTag()){
            gm1.rumble(300);
        }
        //Drivetrain
        drivetrain.drive.driveFieldCentric(
                gm1.leftStickX(),
                -gm1.leftStickY(),
                gm1.rightStickX(),
                follower.pose().heading());

        //torreta
        // Obtém a pose atual
        // Manda a torreta mirar no alvo
        turret.aimAtGoal(
                follower.pose().x(), follower.pose().y(),
                follower.pose().heading()
        );

        //Just intake
        if (gm1.leftTriggerToggle()){
            intake.Intakear(1);
        }
        else if (gm1.yToggle()){
            intake.Intakear(-1);
        }

        //Intake e libera trava
        if (gm1.aToggle()){
            intake.Intakear(1);
            trava.soltaTrava();
        }
        else{
            intake.Intakear(0);
            trava.setTrava();
        }

        //Shooter
        // Ligar e desligar usando gatilho
        if (gamepad1.right_trigger_pressed) {
            if (!shooterOn){
                shooter.startShooter();
                shooterOn = true;
            }
            else if (shooterOn){
                shooter.stopShooter();
                shooterOn = false;
            }
        }
        telemetry.addData("Shooter ligado", shooterOn);
        // Aumentar RPM
        if (gm1.rightBumperPressed() && !lastUp) {
            shooter.setTargetRpm(shooter.getTargetRpm() + 100);
        }

        // Diminuir RPM
        if (gm1.leftBumperPressed() && !lastDown) {
            shooter.setTargetRpm(shooter.getTargetRpm() - 100);
        }

        lastUp = gm1.rightBumperPressed();
        lastDown = gm1.leftBumperPressed();
    }

    @Override
    public void onStop(){
        limelight.stop();
        drivetrain.stop();
        intake.stop();
        turret.stop();
        shooter.stop();
    }
}
