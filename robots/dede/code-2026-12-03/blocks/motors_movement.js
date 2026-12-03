// IDENTIFIERS_USED=gamepad1,gamepad2,moteurbrasAsDcMotor,moteurleftAsDcMotor,moteurrightAsDcMotor,plswokAsServo,sensorAsDistanceSensor

var targetPower, myVisionPortalBuilder;

/**
 * Describe this function...
 */
function runOpMode2() {
  visionPortalAccess.setCamera(myVisionPortalBuilder, navigationAccess.getWebcamName("Caméra"));
}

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
      targetPower = -gamepad1.getRightStickY();
      moteurleftAsDcMotor.setPower(targetPower);
      targetPower = -gamepad1.getLeftStickY();
      moteurrightAsDcMotor.setPower(targetPower);
      if (gamepad2.getA()) {
        moteurbrasAsDcMotor.setDirection("REVERSE");
        moteurbrasAsDcMotor.setPower(0.6);
      } else if (gamepad2.getB()) {
        moteurbrasAsDcMotor.setDirection("FORWARD");
        moteurbrasAsDcMotor.setPower(0.6);
      } else {
        moteurbrasAsDcMotor.setPower(0);
      }
      telemetry.addNumericData('key', moteurleftAsDcMotor.getPower());
      telemetry.addNumericData(targetPower, 123);
      telemetry.addNumericData('key', moteurrightAsDcMotor.getPower());
      telemetry.addNumericData(targetPower, 123);
      if (gamepad1.getA()) {
        plswokAsServo.setPosition(0.5);
      } else if (gamepad1.getX()) {
        plswokAsServo.setPosition(0);
      } else {
        if (gamepad1.getB()) {
          plswokAsServo.setPosition(1);
        }
      }
      telemetry.addNumericData('pls wok', plswokAsServo.getPosition());
      telemetry.addNumericData('Distance CM', sensorAsDistanceSensor.getDistance("CM"));
      telemetry.update();
    }
  }
}

/**
 * Describe this function...
 */
function runOpMode3() {
  linearOpMode.waitForStart();
  if (linearOpMode.opModeIsActive()) {
    while (linearOpMode.opModeIsActive()) {
    }
  }
}
