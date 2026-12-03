// IDENTIFIERS_USED=moteurbrasAsDcMotor,moteurleftAsDcMotor,moteurrightAsDcMotor

var autoDriveTimer, operationSelected, rightDistanceinch, WHEELS_INCHES_TO_TICKS, speed, timeout_ms;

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
  if (linearOpMode.opModeIsActive()) {
    telemetryAddTextData('RUNNING OPMODE', operationSelected);
    telemetry.update();
    elapsedTimeAccess.reset(autoDriveTimer);
    // BANKSHOT a TROUVER
    while (linearOpMode.opModeIsActive() && elapsedTimeAccess.getMilliseconds(autoDriveTimer) < 10000) {
      telemetry.addNumericData('Launcher Countdown', elapsedTimeAccess.getSeconds(autoDriveTimer));
      telemetry.update();
    }
    // a revoir
    moteurbrasAsDcMotor.setVelocity(0);
    moteurbrasAsDcMotor.setPower(0);
    moteurbrasAsDcMotor.setPower(0);
    autoDrive();
  }
}

/**
 * Describe this function...
 */
function autoDrive() {
  elapsedTimeAccess.reset(autoDriveTimer);
  moteurbrasAsDcMotor.setDualTargetPosition(moteurleftAsDcMotor.getCurrentPosition() + rightDistanceinch * WHEELS_INCHES_TO_TICKS, moteurleftAsDcMotor, moteurrightAsDcMotor.getCurrentPosition() + rightDistanceinch * WHEELS_INCHES_TO_TICKS);
  moteurleftAsDcMotor.setDualMode("RUN_TO_POSITION", moteurrightAsDcMotor, "RUN_TO_POSITION");
  moteurleftAsDcMotor.setDualPower(Math.abs(speed), moteurrightAsDcMotor, Math.abs(speed));
  while (linearOpMode.opModeIsActive() && (moteurleftAsDcMotor.isBusy() || moteurrightAsDcMotor.isBusy()) && elapsedTimeAccess.getMilliseconds(autoDriveTimer) < timeout_ms) {
    linearOpMode.idle();
  }
  moteurleftAsDcMotor.setDualPower(0, moteurrightAsDcMotor, 0);
  moteurleftAsDcMotor.setDualMode("RUN_WITHOUT_ENCODER", moteurrightAsDcMotor, "RUN_WITHOUT_ENCODER");
}
