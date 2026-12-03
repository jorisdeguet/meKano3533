// IDENTIFIERS_USED=BACKLEFTAsDcMotor,BACKRIGHTAsDcMotor,FRONTLEFTAsDcMotor,FRONTRIGHTAsDcMotor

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
  BACKLEFTAsDcMotor.setDirection("REVERSE");
  FRONTLEFTAsDcMotor.setDirection("REVERSE");
  linearOpMode.waitForStart();
  BACKLEFTAsDcMotor.setDualPower(1, FRONTLEFTAsDcMotor, -1);
  BACKRIGHTAsDcMotor.setDualPower(-1, FRONTRIGHTAsDcMotor, 1);
  linearOpMode.sleep(1000);
  BACKLEFTAsDcMotor.setDualPower(1, FRONTLEFTAsDcMotor, 1);
  BACKRIGHTAsDcMotor.setDualPower(1, FRONTRIGHTAsDcMotor, 1);
  linearOpMode.sleep(1000);
  BACKLEFTAsDcMotor.setDualPower(1, FRONTLEFTAsDcMotor, -1);
  BACKRIGHTAsDcMotor.setDualPower(-1, FRONTRIGHTAsDcMotor, 1);
  linearOpMode.sleep(1000);
  BACKLEFTAsDcMotor.setDualPower(-1, FRONTLEFTAsDcMotor, 1);
  BACKRIGHTAsDcMotor.setDualPower(1, FRONTRIGHTAsDcMotor, -1);
  linearOpMode.sleep(1000);
  BACKLEFTAsDcMotor.setDualPower(-1, FRONTLEFTAsDcMotor, -1);
  BACKRIGHTAsDcMotor.setDualPower(-1, BACKRIGHTAsDcMotor, -1);
  linearOpMode.sleep(1000);
  BACKLEFTAsDcMotor.setDualPower(-1, FRONTLEFTAsDcMotor, 1);
  BACKRIGHTAsDcMotor.setDualPower(1, FRONTRIGHTAsDcMotor, -1);
  linearOpMode.sleep(1000);
}
