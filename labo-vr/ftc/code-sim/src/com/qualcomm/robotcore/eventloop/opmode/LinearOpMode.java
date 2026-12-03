package com.qualcomm.robotcore.eventloop.opmode;

/**
 * OpMode « linéaire » : tout se passe dans runOpMode(), écrit de haut en bas. waitForStart() attend
 * le bouton START du Driver Station. (Version simulée, sous-ensemble du SDK FTC.)
 */
public abstract class LinearOpMode extends OpMode {
  public abstract void runOpMode() throws InterruptedException;

  public void waitForStart() {
    while (!demarre && !arretDemande) {
      sleep(5);
    }
  }

  /** Vrai entre START et STOP. */
  public final boolean opModeIsActive() {
    Thread.yield();
    return demarre && !arretDemande;
  }

  /** Vrai entre INIT et START. */
  public final boolean opModeInInit() {
    return !demarre && !arretDemande;
  }

  public final boolean isStarted() {
    return demarre;
  }

  public final boolean isStopRequested() {
    return arretDemande;
  }

  public final void sleep(long millisecondes) {
    try {
      Thread.sleep(millisecondes);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  public final void idle() {
    Thread.yield();
  }

  @Override
  public final void init() {}

  @Override
  public final void loop() {}
}
