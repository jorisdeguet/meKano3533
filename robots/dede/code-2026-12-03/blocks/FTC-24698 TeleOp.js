// IDENTIFIERS_USED=gamepad1,LEFTMotor0AsDcMotor,RIGHTMotor1AsDcMotor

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
  LEFTMotor0AsDcMotor.setDirection("REVERSE");
  RIGHTMotor1AsDcMotor.setDirection("FORWARD");
  linearOpMode.waitForStart();
  if (linearOpMode.opModeIsActive()) {
    while (linearOpMode.opModeIsActive()) {
      RIGHTMotor1AsDcMotor.setPower(gamepad1.getRightStickY());
      LEFTMotor0AsDcMotor.setPower(gamepad1.getLeftStickY());
    }
  }
}
