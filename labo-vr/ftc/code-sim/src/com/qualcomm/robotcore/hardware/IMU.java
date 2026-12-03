package com.qualcomm.robotcore.hardware;

import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

/** La centrale inertielle du Control Hub. Lacet positif = le robot tourne à gauche. */
public interface IMU extends HardwareDevice {
  class Parameters {
    public ImuOrientationOnRobot imuOrientationOnRobot;

    public Parameters(ImuOrientationOnRobot imuOrientationOnRobot) {
      this.imuOrientationOnRobot = imuOrientationOnRobot;
    }
  }

  boolean initialize(Parameters parameters);

  void resetYaw();

  YawPitchRollAngles getRobotYawPitchRollAngles();
}
