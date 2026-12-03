package com.qualcomm.robotcore.hardware;

public interface DcMotorEx extends DcMotor {
  /** Vitesse visée, en ticks par seconde. */
  void setVelocity(double angularRate);

  /** Vitesse mesurée par l'encodeur, en ticks par seconde. */
  double getVelocity();
}
