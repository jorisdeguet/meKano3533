// IDENTIFIERS_USED=gamepad1,MOTOR1AsDcMotor,MOTOR2AsDcMotor

var MOTOR1_PWR, MOTOR2_PWR;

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
      MOTOR1_PWR = -gamepad1.getLeftStickY() + gamepad1.getRightStickX();
      MOTOR2_PWR = -gamepad1.getLeftStickY() - gamepad1.getRightStickX();
      MOTOR1AsDcMotor.setDualPower(-MOTOR1_PWR, MOTOR2AsDcMotor, MOTOR2_PWR);
      telemetry.update();
    }
  }
}
