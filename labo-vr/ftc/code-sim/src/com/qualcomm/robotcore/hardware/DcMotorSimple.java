package com.qualcomm.robotcore.hardware;

public interface DcMotorSimple extends HardwareDevice {
  enum Direction { FORWARD, REVERSE }

  void setDirection(Direction direction);

  Direction getDirection();

  /** Puissance de −1 à 1. */
  void setPower(double power);

  double getPower();
}
