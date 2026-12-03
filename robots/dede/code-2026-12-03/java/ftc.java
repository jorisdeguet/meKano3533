package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp

public class ftc {

    // todo: write your code here
}@TeleOp(name="MonTeleOp")
public class MonTeleOp extends LinearOpMode {

    private DcMotor leftDrive;
    private DcMotor rightDrive;

    @Override
    public void runOpMode() {
        // Récupérer les moteurs dans la configuration
        leftDrive  = hardwareMap.get(DcMotor.class, "leftDrive");
        rightDrive = hardwareMap.get(DcMotor.class, "rightDrive");

        // Optionnel : inverser un moteur si nécessaire
        rightDrive.setDirection(DcMotor.Direction.REVERSE);

        // Attendre le START
        waitForStart();

        // Boucle TeleOp
        while (opModeIsActive()) {

            double drive  = -gamepad1.left_stick_y;   // avancer / reculer
            double turn   = gamepad1.right_stick_x;   // tourner
            double leftPower  = drive + turn;
            double rightPower = drive - turn;

            leftDrive.setPower(leftPower);
            rightDrive.setPower(rightPower);

            // Télémetrie pour débug
            telemetry.addData("Left", leftPower);
            telemetry.addData("Right", rightPower);
            telemetry.update();
        }
    }
}
