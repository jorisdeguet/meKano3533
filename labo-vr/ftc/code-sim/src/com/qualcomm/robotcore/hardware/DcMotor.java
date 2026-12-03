package com.qualcomm.robotcore.hardware;

public interface DcMotor extends DcMotorSimple {
  enum RunMode { RUN_WITHOUT_ENCODER, RUN_USING_ENCODER, RUN_TO_POSITION, STOP_AND_RESET_ENCODER }

  enum ZeroPowerBehavior { UNKNOWN, BRAKE, FLOAT }

  void setMode(RunMode mode);

  RunMode getMode();

  void setZeroPowerBehavior(ZeroPowerBehavior zeroPowerBehavior);

  ZeroPowerBehavior getZeroPowerBehavior();

  /** Position de l'encodeur, en « ticks ». */
  int getCurrentPosition();

  void setTargetPosition(int position);

  int getTargetPosition();

  /** En RUN_TO_POSITION : vrai tant que le moteur n'est pas arrivé. */
  boolean isBusy();
}
