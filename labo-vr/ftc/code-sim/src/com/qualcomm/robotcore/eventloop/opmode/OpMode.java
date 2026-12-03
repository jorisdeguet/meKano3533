package com.qualcomm.robotcore.eventloop.opmode;

import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;

/**
 * OpMode « itératif » : init() une fois, init_loop() en attendant START, start(), puis loop() environ
 * 50 fois par seconde jusqu'à STOP. (Version simulée, sous-ensemble du SDK FTC.)
 */
public abstract class OpMode {
  public HardwareMap hardwareMap;
  public Gamepad gamepad1;
  public Gamepad gamepad2;
  public Telemetry telemetry;
  public double time;

  volatile boolean demarre;
  volatile boolean arretDemande;
  private long debut = System.nanoTime();

  public abstract void init();

  public void init_loop() {}

  public void start() {}

  public abstract void loop();

  public void stop() {}

  /** Secondes depuis le début de l'OpMode (remis à zéro au START). */
  public double getRuntime() {
    return (System.nanoTime() - debut) / 1e9;
  }

  public void resetRuntime() {
    debut = System.nanoTime();
  }

  void majTemps() {
    time = getRuntime();
  }
}
