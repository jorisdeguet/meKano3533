// IDENTIFIERS_USED=BACKLEFTAsDcMotor,BACKRIGHTAsDcMotor,FRONTLEFTAsDcMotor,FRONTRIGHTAsDcMotor,gamepad1

var myVisionPortalBuilder, myAprilTagDetection, M0, M1, M2, M3;

/**
 * This sample contains the bare minimum Blocks for any regular OpMode. The 3 blue
 * Comment Blocks show where to place Initialization code (runs once, after touching the
 * DS INIT button, and before touching the DS
 * Start arrow), Run code (runs once, after
 * touching Start), and Loop code (runs repeatedly
 * while the OpMode is active, namely not
 * Stopped).
 */
function runOpMode() {
  linearOpMode.waitForStart();
  if (linearOpMode.opModeIsActive()) {
    while (linearOpMode.opModeIsActive()) {
      M0 = (-gamepad1.getLeftStickX() + gamepad1.getLeftStickY()) - gamepad1.getRightStickX();
      M1 = (-gamepad1.getLeftStickX() - gamepad1.getLeftStickY()) - gamepad1.getRightStickX();
      M2 = (gamepad1.getLeftStickX() + gamepad1.getLeftStickY()) - gamepad1.getRightStickX();
      M3 = (gamepad1.getLeftStickX() - gamepad1.getLeftStickY()) - gamepad1.getRightStickX();
      FRONTLEFTAsDcMotor.setDualPower(M0, FRONTRIGHTAsDcMotor, M1);
      BACKLEFTAsDcMotor.setDualPower(M2, BACKRIGHTAsDcMotor, M3);
      telemetry.addNumericData('LeftStickXPos', gamepad1.getLeftStickX());
      telemetry.addNumericData('RightStickXPos', gamepad1.getRightStickX());
      telemetry.addNumericData('LeftStickYPos', gamepad1.getLeftStickY());
      telemetry.update();
    }
  }
}
