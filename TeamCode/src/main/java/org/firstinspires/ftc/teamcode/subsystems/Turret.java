package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;   // <-- Pose do Pedro Pathing
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

import dev.easyfamily.EasyStack.control.EasyPIDCoefficients;
import dev.easyfamily.EasyStack.hardware.Servo.EasyAbsoluteAnalogEncoder;
import dev.easyfamily.EasyStack.hardware.Servo.EasyCRServo;
import dev.easyfamily.EasyStack.hardware.Servo.EasyCRServoGroup;
import dev.easyfamily.EasyStack.subsytem.EasySubsystemBase;

public class Turret extends EasySubsystemBase {

    // ===== ALIANÇA =====
    public enum Alliance { BLUE, RED }

    /** Aliança ativa. Static para Auto setar e TeleOp herdar. */
    public static Alliance alliance = Alliance.BLUE;

    // ===== COORDENADAS DOS GOLS (polegadas, mesmo referencial do Pedro) =====
    public static double TARGET_BLUE_1_X  = 84.0;
    public static double TARGET_BLUE_1_Y  = 56.0;
    public static double TARGET_BLUE_2_X  = 84.0;
    public static double TARGET_BLUE_2_Y  = 84.0;

    public static double TARGET_RED_1_X   = 57.0;
    public static double TARGET_RED_1_Y   = 57.0;
    public static double TARGET_RED_2_X   = 57.0;
    public static double TARGET_RED_2_Y   = 84.0;

    /** Divisão da arena para escolher entre alvo 1 e 2. */
    public static double ARENA_MID_LINE_IN = 70.75;
    /** false → divide por X (padrão). true → divide por Y. */
    public static boolean SPLIT_BY_Y = false;

    // ===== HARDWARE =====
    private EasyCRServo Turret01;
    private EasyCRServo Turret02;
    private EasyAbsoluteAnalogEncoder EncServo01;
    private EasyAbsoluteAnalogEncoder EncServo02;
    private EasyCRServoGroup ServosTorreta;

    // ===== PID =====
    public static double TURRET_KP = 0.05;
    public static double TURRET_KI = 0.0;
    public static double TURRET_KD = 0.001;
    public static double TURRET_TOLERANCE = 1.0;

    // ===== LIMITES =====
    public static double MIN_ANGLE = -100;
    public static double MAX_ANGLE = 100;
    private Follower follower;

    @Override
    public void init(HardwareMap hardwareMap) {
        Turret01 = new EasyCRServo(hardwareMap, "Turret01");
        Turret02 = new EasyCRServo(hardwareMap, "Turret02");

        EncServo01 = new EasyAbsoluteAnalogEncoder(hardwareMap, "EncServo01", 3.3, AngleUnit.DEGREES);
        EncServo02 = new EasyAbsoluteAnalogEncoder(hardwareMap, "EncServo02", 3.3, AngleUnit.DEGREES);

        ServosTorreta = new EasyCRServoGroup(Turret01, Turret02);

        EasyPIDCoefficients PID = new EasyPIDCoefficients(TURRET_KP, TURRET_KI, TURRET_KD);
        ServosTorreta.setPositionalControl(EncServo01, PID, TURRET_TOLERANCE, AngleUnit.DEGREES);

        EncServo01.zero();
        ServosTorreta.setTargetAngle(0);
    }

    @Override
    public void loop() {
        ServosTorreta.update();
    }

    // ===== ALIANÇA =====
    public static void setAlliance(Alliance a) { alliance = a; }
    public static Alliance getAlliance() { return alliance; }
    public static void toggleAlliance() {
        alliance = (alliance == Alliance.BLUE) ? Alliance.RED : Alliance.BLUE;
    }

    // ===== MIRA COM POSE DO PEDRO =====

    /**
     * Mira automaticamente no gol da aliança ativa usando a pose do Pedro Pathing.
     * Chame dentro do loop() do TeleOp/Auto passando follower.getPose().
     */
    public void aimAtGoal() {
        double robotX = follower.pose().x();
        double robotY = follower.pose().y();
        double headingRad = follower.pose().heading();   // Pedro: radianos

        // Escolhe alvo 1 ou 2 conforme a metade da arena
        double splitCoord = SPLIT_BY_Y ? robotY : robotX;
        boolean firstHalf = splitCoord < ARENA_MID_LINE_IN;

        double targetX, targetY;
        if (alliance == Alliance.BLUE) {
            targetX = firstHalf ? TARGET_BLUE_1_X : TARGET_BLUE_2_X;
            targetY = firstHalf ? TARGET_BLUE_1_Y : TARGET_BLUE_2_Y;
        } else {
            targetX = firstHalf ? TARGET_RED_1_X : TARGET_RED_2_X;
            targetY = firstHalf ? TARGET_RED_1_Y : TARGET_RED_2_Y;
        }

        aimAt(targetX, targetY, robotX, robotY, headingRad);
    }

    /**
     * Sobrecarga original com valores crus, útil quando a pose vem de outro lugar
     * (ex.: Pinpoint) ou em testes.
     */
    public void aimAtGoal(double robotX, double robotY, double robotHeadingRad) {
        double splitCoord = SPLIT_BY_Y ? robotY : robotX;
        boolean firstHalf = splitCoord < ARENA_MID_LINE_IN;

        double targetX, targetY;
        if (alliance == Alliance.BLUE) {
            targetX = firstHalf ? TARGET_BLUE_1_X : TARGET_BLUE_2_X;
            targetY = firstHalf ? TARGET_BLUE_1_Y : TARGET_BLUE_2_Y;
        } else {
            targetX = firstHalf ? TARGET_RED_1_X : TARGET_RED_2_X;
            targetY = firstHalf ? TARGET_RED_1_Y : TARGET_RED_2_Y;
        }

        aimAt(targetX, targetY, robotX, robotY, robotHeadingRad);
    }

    // ===== RESTO (igual ao seu original) =====
    public void setTargetAngle(double angle) {
        angle = Math.max(MIN_ANGLE, Math.min(MAX_ANGLE, angle));
        ServosTorreta.setTargetAngle(angle);
    }

    public void adjustTargetAngle(double delta) {
        setTargetAngle(ServosTorreta.getAngle() + delta);
    }

    public void zeroAngle() {
        EncServo01.zero();
        ServosTorreta.setTargetAngle(0);
    }

    public void stop() {
        ServosTorreta.stop();
    }

    public double getCurrentAngle() { return EncServo01.getAngleDegrees(); }
    public double getSecondEncoderAngle() { return EncServo02.getAngleDegrees(); }
    public double getTargetAngle() { return ServosTorreta.getAngle(); }

    public boolean isAligned() {
        return Math.abs(getTargetAngle() - getCurrentAngle()) <= TURRET_TOLERANCE;
    }

    public void aimAt(double targetX, double targetY,
                      double robotX, double robotY,
                      double robotHeadingRad) {
        double xOffset = targetX - robotX;
        double yOffset = targetY - robotY;

        double fieldAngleRad = Math.atan2(yOffset, xOffset);
        double turretAngleRad = fieldAngleRad - robotHeadingRad;
        double turretAngleDeg = Math.toDegrees(turretAngleRad);

        setTargetAngle(turretAngleDeg);
    }
}