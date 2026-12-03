// IDENTIFIERS_USED=moteurleftAsDcMotor,moteurrightAsDcMotor

var runtime, FORWARD_SPEED, TURN_SPEED;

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
  runtime = elapsedTimeAccess.create();
  FORWARD_SPEED = 0.8;
  TURN_SPEED = 0.8;
  moteurleftAsDcMotor.setDirection("FORWARD");
  moteurrightAsDcMotor.setDirection("FORWARD");
  telemetryAddTextData('Status', 'Ready to run');
  telemetry.update();
  linearOpMode.waitForStart();
  if (linearOpMode.opModeIsActive()) {
    forward2();
  }
}

/**
 * Describe this function...
 */
function forward2() {
  if (linearOpMode.opModeIsActive()) {
    moteurleftAsDcMotor.setDualPower(FORWARD_SPEED, moteurrightAsDcMotor, FORWARD_SPEED);
    elapsedTimeAccess.reset(runtime);
    while (linearOpMode.opModeIsActive() && elapsedTimeAccess.getSeconds(runtime) == 10) {
      telemetryAddTextData('Path', ['Leg 1: ',miscAccess.formatNumber_withWidth(elapsedTimeAccess.getSeconds(runtime), 4, 1),' S Elapsed'].join(''));
      telemetry.update();
    }
    moteurleftAsDcMotor.setDualPower(0, moteurrightAsDcMotor, 0);
    telemetryAddTextData('Path', 'Complete');
    telemetry.update();
    linearOpMode.sleep(1000);
  }
}
