package org.firstinspires.ftc.robotcore.external;

import org.firstinspires.ftc.robotcore.external.hardware.camera.CameraName;

/** Sous-ensemble du SDK FTC : seulement de quoi nommer une « caméra commutable ». */
public class ClassFactory {
  private static final ClassFactory INSTANCE = new ClassFactory();

  public static ClassFactory getInstance() {
    return INSTANCE;
  }

  public CameraManager getCameraManager() {
    return new CameraManager();
  }

  public static class CameraManager {
    /** Dans le simulateur, il n'y a qu'une caméra : on garde la première. */
    public CameraName nameForSwitchableCamera(CameraName... cameras) {
      return cameras[0];
    }
  }
}
