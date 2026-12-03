// IDENTIFIERS_USED=AviationAsCRServo,bagetteAsServo,bras1AsCRServo,brastournerAsDcMotor,ControlHubAsServoController,gamepad1,moteur1AsDcMotor,moteurlesecondAsDcMotor

var myAprilTagDetections, myAprilTagProcessor, myVisionPortalBuilder, myTfodProcessorBuilder, myTfodRecognitions, myTfodProcessor, myAprilTagDetection, CAMERA_DLC, myVisionPortal, x, y, myTfodRecognition;

/**
 * Describe this function...
 */
function TelemetryAprilTag() {
  // Get a list containing the latest detections, which may be stale.
  myAprilTagDetections = JSON.parse(aprilTagAccess.getDetections(myAprilTagProcessor));
  telemetry.addTextData('#AprilTags Detected', String(listLength(miscAccess, myAprilTagDetection)));
  for (var myAprilTagDetection_index in myAprilTagDetection) {
    myAprilTagDetection = myAprilTagDetection[myAprilTagDetection_index];
    telemetry.addLine('');
    if (startBlockExecution("AprilTagDetection.metadata") ? endBlockExecution(myAprilTagDetection.metadata != null) : 0) {
      telemetry.addLine(['====(ID',startBlockExecution("AprilTagDetection.id") ? endBlockExecution(myAprilTagDetection.id) : 0,')',startBlockExecution("AprilTagDetection.metadata.name") ? endBlockExecution(myAprilTagDetection.metadata.name) : 0].join(''));
      telemetry.addLine(['XYZ',miscAccess.formatNumber_withWidth(startBlockExecution("AprilTagDetection.ftcPose.x") ? endBlockExecution(myAprilTagDetection.ftcPose.x) : 0, 6, 1),'',miscAccess.formatNumber_withWidth(startBlockExecution("AprilTagDetection.ftcPose.y") ? endBlockExecution(myAprilTagDetection.ftcPose.y) : 0, 6, 1),'',miscAccess.formatNumber_withWidth(startBlockExecution("AprilTagDetection.ftcPose.z") ? endBlockExecution(myAprilTagDetection.ftcPose.z) : 0, 6, 1),'(inch)'].join(''));
      telemetry.addLine(['PRY',miscAccess.formatNumber_withWidth(startBlockExecution("AprilTagDetection.ftcPose.pitch") ? endBlockExecution(myAprilTagDetection.ftcPose.pitch) : 0, 6, 1),'',miscAccess.formatNumber_withWidth(startBlockExecution("AprilTagDetection.ftcPose.roll") ? endBlockExecution(myAprilTagDetection.ftcPose.roll) : 0, 6, 1),'',miscAccess.formatNumber_withWidth(startBlockExecution("AprilTagDetection.ftcPose.yaw") ? endBlockExecution(myAprilTagDetection.ftcPose.yaw) : 0, 6, 1),'(deg)'].join(''));
      telemetry.addLine(['RBE',miscAccess.formatNumber_withWidth(startBlockExecution("AprilTagDetection.ftcPose.range") ? endBlockExecution(myAprilTagDetection.ftcPose.range) : 0, 6, 1),'',miscAccess.formatNumber_withWidth(startBlockExecution("AprilTagDetection.ftcPose.bearing") ? endBlockExecution(myAprilTagDetection.ftcPose.bearing) : 0, 6, 1),'',miscAccess.formatNumber_withWidth(startBlockExecution("AprilTagDetection.ftcPose.elevation") ? endBlockExecution(myAprilTagDetection.ftcPose.elevation) : 0, 6, 1),'(inch, deg, deg)'].join(''));
    } else {
      telemetry.addLine(['====(ID',startBlockExecution("AprilTagDetection.id") ? endBlockExecution(myAprilTagDetection.id) : 0,') unknown'].join(''));
      telemetry.addLine(['Center',miscAccess.formatNumber_withWidth(startBlockExecution("AprilTagDetection.center.x") ? endBlockExecution(myAprilTagDetection.center.x) : 0, 6, 1),'',miscAccess.formatNumber_withWidth(startBlockExecution("AprilTagDetection.center.y") ? endBlockExecution(myAprilTagDetection.center.y) : 0, 6, 1),'(pixels)'].join(''));
    }
  }
  telemetry.addLine('');
  telemetry.addLine('key:');
  telemetry.addLine('XYZ = X (Right), Y (Forward), Z (Up) dist.');
  telemetry.addLine('PRY = Pitch, Roll & Yaw (XYZ Rotation)');
  telemetry.addLine('RBE = Range, Bearing & Elevation');
}

/**
 * Describe this function...
 */
function InitAprilTag() {
  // Create the AprilTag processor and assign it to a variable.
  myAprilTagProcessor = aprilTagAccess.easyCreateWithDefaults();
  if (CAMERA_DLC) {
    // Create a VisionPortal, with the specified webcam name
    // and AprilTag processor, and assign it to a variable.
    myVisionPortal = visionPortalAccess.easyCreateWithDefaults_oneProcessor(navigationAccess.getWebcamName("Webcam 1"), myAprilTagProcessor);
  }
}

/**
 * This function is executed when this OpMode is selected from the Driver Station.
 */
function runOpMode() {
  // Create a VisionPortal.Builder object so you
  // can specify attributes about the cameras.
  myVisionPortalBuilder = visionPortalAccess.createBuilder();
  // Set the camera to the specified webcam name.
  visionPortalAccess.setCamera(myVisionPortalBuilder, navigationAccess.getWebcamName("Webcam 1"));
  // Set the stream format.
  visionPortalAccess.setStreamFormat(myVisionPortalBuilder, "YUY2");
  // Enable the live camera preview.
  visionPortalAccess.enableLiveView(myVisionPortalBuilder, true);
  // Set the camera resolution.
  visionPortalAccess.setCameraResolution(myVisionPortalBuilder, 1280, 720);
  // Build the VisionPortal object and assign it to a variable.
  myVisionPortal = visionPortalAccess.build(myVisionPortalBuilder);
  CAMERA_DLC = true;
  linearOpMode.waitForStart();
  ControlHubAsServoController.pwmEnable();
  moteur1AsDcMotor.setDirection("REVERSE");
  bagetteAsServo.setDirection("REVERSE");
  // Po
  // ll
  if (linearOpMode.opModeIsActive()) {
    while (linearOpMode.opModeIsActive()) {
      y = -gamepad1.getLeftStickY();
      x = -gamepad1.getLeftStickX();
      moteur1AsDcMotor.setDualPower(y + x, moteurlesecondAsDcMotor, y - x);
      brastournerAsDcMotor.setPower(gamepad1.getRightStickY());
      if (gamepad1.getX()) {
        AviationAsCRServo.setPower(-1);
      } else {
        AviationAsCRServo.setPower(0);
      }
      if (gamepad1.getRightBumper()) {
        bras1AsCRServo.setPower(1);
      } else if (gamepad1.getLeftBumper()) {
        bras1AsCRServo.setPower(-1);
      } else {
        bras1AsCRServo.setPower(0);
      }
      if (gamepad1.getB()) {
        bagetteAsServo.setPosition(0.5);
      } else {
      }
      if (gamepad1.getA()) {
        bagetteAsServo.setPosition(-0.5);
      } else {
      }
    }
  }
}

/**
 * Describe this function...
 */
function InitTfod() {
  // Create a new TfodProcessor.Builder object.
  myTfodProcessorBuilder = tensorFlowAccess.createBuilder();
  myTfodProcessor = visionPortalAccess.build(myVisionPortalBuilder);
  // Create a VisionPortal.Builder object so you
  // can specify attributes about the cameras.
  myVisionPortalBuilder = visionPortalAccess.createBuilder();
  if (CAMERA_DLC) {
    // Set the camera to the specified webcam name.
    visionPortalAccess.setCamera(myVisionPortalBuilder, navigationAccess.getWebcamName("Webcam 1"));
  }
  // Add the TensorFlow Object Detection processor.
  visionPortalAccess.addProcessor(myVisionPortalBuilder, myTfodProcessor);
  // Build the VisionPortal object and assign it to a variable.
  myVisionPortal = visionPortalAccess.build(myVisionPortalBuilder);
}

/**
 * Describe this function...
 */
function do_something() {
  // Get a list containing the latest recognitions, which may be stale.
  myTfodRecognitions = JSON.parse(tensorFlowAccess.getRecognitions(myTfodProcessor));
  telemetry.addTextData('key', String(listLength(miscAccess, myTfodRecognitions)));
  for (var myTfodRecognitions_index in myTfodRecognitions) {
    myTfodRecognitions = myTfodRecognitions[myTfodRecognitions_index];
    telemetry.addLine('');
    telemetryAddTextData('key', [startBlockExecution("TfodRecognition.Label") ? endBlockExecution(myTfodRecognition.Label) : 0,'(',miscAccess.formatNumber((startBlockExecution("TfodRecognition.Confidence") ? endBlockExecution(myTfodRecognition.Confidence) : 0) * 100, 0),'% Conf. )'].join(''));
    x = ((startBlockExecution("TfodRecognition.Left") ? endBlockExecution(myTfodRecognition.Left) : 0) + (startBlockExecution("TfodRecognition.Right") ? endBlockExecution(myTfodRecognition.Right) : 0)) / 2;
    y = ((startBlockExecution("TfodRecognition.Top") ? endBlockExecution(myTfodRecognition.Top) : 0) + (startBlockExecution("TfodRecognition.Bottom") ? endBlockExecution(myTfodRecognition.Bottom) : 0)) / 2;
    telemetryAddTextData(' Position', [miscAccess.formatNumber(x, 0),',',miscAccess.formatNumber(y, 0)].join(''));
    telemetryAddTextData(' Size', [miscAccess.formatNumber(startBlockExecution("TfodRecognition.Width") ? endBlockExecution(myTfodRecognition.Width) : 0, 0),'x',miscAccess.formatNumber(startBlockExecution("TfodRecognition.Height") ? endBlockExecution(myTfodRecognition.Height) : 0, 0)].join(''));
  }
}

/**
 * Describe this function...
 */
function Control_Robot_cool_claw() {
}
