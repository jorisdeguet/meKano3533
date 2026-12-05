package labo;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;

/** La webcam de la configuration simulée (nommée « CAM », comme sur DeDe). */
final class WebcamSim implements WebcamName {
  private final String nom;

  WebcamSim(String nom) {
    this.nom = nom;
  }

  @Override
  public String getDeviceName() {
    return nom;
  }
}
