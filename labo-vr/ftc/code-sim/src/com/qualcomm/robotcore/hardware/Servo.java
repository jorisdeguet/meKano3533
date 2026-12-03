package com.qualcomm.robotcore.hardware;

public interface Servo extends HardwareDevice {
  enum Direction { FORWARD, REVERSE }

  /** Position de 0 à 1. */
  void setPosition(double position);

  double getPosition();

  void setDirection(Direction direction);

  Direction getDirection();
}
