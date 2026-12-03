package org.firstinspires.ftc.teamcode;

import android.util.Size;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.ServoController;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.tfod.TfodProcessor;

@TeleOp(name = "REVOROBINOEXTRADELUXEPREMIUMEDITION2 (Blocks to Java)")
public class REVOROBINOEXTRADELUXEPREMIUMEDITION2 extends LinearOpMode {

  private ServoController ControlHub_ServoController;
  private DcMotor moteur1;
  private DcMotor moteurlesecond;
  private DcMotor corde;
  private CRServo rotater;

  VisionPortal.Builder myVisionPortalBuilder;
  VisionPortal myVisionPortal;

  /**
   * This function is executed when this OpMode is selected from the Driver Station.
   */
  @Override
  public void runOpMode() {
    boolean CAMERA_DLC;
    float y;
    float x;
    float A;
    float B;

    ControlHub_ServoController = hardwareMap.get(ServoController.class, "Control Hub");
    moteur1 = hardwareMap.get(DcMotor.class, "moteur 1");
    moteurlesecond = hardwareMap.get(DcMotor.class, "moteur le second");
    corde = hardwareMap.get(DcMotor.class, "corde");
    rotater = hardwareMap.get(CRServo.class, "rotater");

    // Create a VisionPortal.Builder object so you can specify attributes about the cameras.
    myVisionPortalBuilder = new VisionPortal.Builder();
    // Set the camera to the specified webcam name.
    myVisionPortalBuilder.setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"));
    // Set the stream format.
    myVisionPortalBuilder.setStreamFormat(VisionPortal.StreamFormat.YUY2);
    // Enable the live camera preview.
    myVisionPortalBuilder.enableLiveView(true);
    // Set the camera resolution.
    myVisionPortalBuilder.setCameraResolution(new Size(1280, 720));
    // Build the VisionPortal object and assign it to a variable.
    myVisionPortal = myVisionPortalBuilder.build();
    CAMERA_DLC = true;
    waitForStart();
    ControlHub_ServoController.pwmEnable();
    moteur1.setDirection(DcMotor.Direction.REVERSE);
    // Put initialization blocks here.
    // Po
    // ll
    if (opModeIsActive()) {
      // Put run blocks here.
      while (opModeIsActive()) {
        // Put loop blocks here.
        y = -gamepad1.left_stick_y;
        x = -gamepad1.left_stick_x;
        moteur1.setPower(y + x);
        moteurlesecond.setPower(y - x);
        A = gamepad1.right_stick_x;
        B = gamepad1.right_stick_y;
        corde.setPower(A + B);
        if (gamepad1.left_bumper) {
          rotater.setPower(-1);
        } else {
          rotater.setPower(0);
        }
        if (gamepad1.right_bumper) {
          rotater.setPower(1);
        }
      }
    }
  }

  /**
   * Describe this function...
   */
  private void InitTfod() {
    TfodProcessor.Builder myTfodProcessorBuilder;

    // Create a new TfodProcessor.Builder object.
    myTfodProcessorBuilder = new TfodProcessor.Builder();
    if (false) {
      // Set the camera to the specified webcam name.
      myVisionPortalBuilder.setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"));
    } else {
    }
    // Build the VisionPortal object and assign it to a variable.
    myVisionPortal = myVisionPortalBuilder.build();
  }
}
