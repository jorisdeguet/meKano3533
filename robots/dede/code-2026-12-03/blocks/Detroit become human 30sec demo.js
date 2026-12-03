// IDENTIFIERS_USED=brastournerAsDcMotor,moteur1AsDcMotor,moteurlesecondAsDcMotor

/**
 * This function is executed when this OpMode is selected from the Driver Station.
 */
function runOpMode() {
  linearOpMode.waitForStart();
  moteur1AsDcMotor.setDirection("REVERSE");
  if (linearOpMode.opModeIsActive()) {
    brastournerAsDcMotor.setDualMode("RUN_USING_ENCODER", moteur1AsDcMotor, "RUN_USING_ENCODER");
    moteur1AsDcMotor.setDualPower(-0.5, moteurlesecondAsDcMotor, 0.5);
    linearOpMode.sleep(500);
    moteur1AsDcMotor.setDualPower(0.5, moteurlesecondAsDcMotor, 0.5);
    linearOpMode.sleep(50000);
    telemetry.update();
  }
}
