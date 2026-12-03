// IDENTIFIERS_USED=moteurbrasAsDcMotor,moteurleftAsDcMotor,moteurrightAsDcMotor

var autoDriveTimer, operationSelected, rightDistanceinch, WHEELS_INCHES_TO_TICKS, autoLauchTimer, speed, timeout_ms;

/**
 * Describe this function...
 */
function doAutoBlue() {
  if (linearOpMode.opModeIsActive()) {
    telemetryAddTextData('RUNNING OPMODE', operationSelected);
    telemetry.update();
    elapsedTimeAccess.reset(autoLauchTimer);
    // **Add "bankShotAuto" block
    while (linearOpMode.opModeIsActive() && elapsedTimeAccess.getMilliseconds(autoLauchTimer) < 10000) {
      telemetryAddTextData('Launcher Countdown', elapsedTimeAccess.getMilliseconds(autoLauchTimer));
      telemetry.update();
    }
    // A finir...
    moteurrightAsDcMotor.setVelocity(0);
    moteurrightAsDcMotor.setPower(0);
    moteurrightAsDcMotor.setPower(0);
  }
}

/**
 * To finish
 */
function autoDrive() {
  elapsedTimeAccess.reset(autoDriveTimer);
  moteurbrasAsDcMotor.setDualTargetPosition(moteurleftAsDcMotor.getCurrentPosition() + rightDistanceinch * WHEELS_INCHES_TO_TICKS, moteurleftAsDcMotor, moteurbrasAsDcMotor.getCurrentPosition() + rightDistanceinch * WHEELS_INCHES_TO_TICKS);
  moteurbrasAsDcMotor.setDualMode("RUN_TO_POSITION", moteurleftAsDcMotor, "RUN_TO_POSITION");
  moteurleftAsDcMotor.setDualPower(Math.abs(speed), moteurbrasAsDcMotor, Math.abs(speed));
  while (linearOpMode.opModeIsActive() && (moteurleftAsDcMotor.isBusy() || moteurrightAsDcMotor.isBusy()) && elapsedTimeAccess.getMilliseconds(autoDriveTimer) < timeout_ms) {
    linearOpMode.idle();
  }
  moteurleftAsDcMotor.setDualPower(0, moteurrightAsDcMotor, 0);
  moteurleftAsDcMotor.setDualMode("RUN_WITHOUT_ENCODER", moteurrightAsDcMotor, "RUN_WITHOUT_ENCODER");
}
