package org.firstinspires.ftc.vision;

import labo.VisionSim;
import org.firstinspires.ftc.robotcore.external.hardware.camera.CameraName;

/**
 * Le portail de vision du SDK FTC, version simulée. L'image vient de l'encadré « Caméra du robot » de
 * la page (rendu simulé ou vraie webcam) ; la page fait la détection et l'envoie au Control Hub simulé.
 */
public class VisionPortal {
  public enum CameraState { OPENING_CAMERA_DEVICE, CAMERA_DEVICE_READY, STARTING_STREAM, STREAMING, STOPPING_STREAM, CAMERA_DEVICE_CLOSED, ERROR }

  private boolean enPause;
  private boolean ferme;

  public static VisionPortal easyCreateWithDefaults(CameraName camera, VisionProcessor... processeurs) {
    return new VisionPortal();
  }

  public static class Builder {
    { VisionSim.pause(false); }

    public Builder setCamera(CameraName camera) {
      return this;
    }

    public Builder addProcessor(VisionProcessor p) {
      return this;
    }

    public Builder addProcessors(VisionProcessor... p) {
      return this;
    }

    public Builder enableLiveView(boolean b) {
      return this;
    }

    public Builder setAutoStopLiveView(boolean b) {
      return this;
    }

    public VisionPortal build() {
      return new VisionPortal();
    }
  }

  public CameraState getCameraState() {
    if (ferme) return CameraState.CAMERA_DEVICE_CLOSED;
    if (!VisionSim.active()) return CameraState.ERROR;     // encadré caché ou page sans caméra
    return enPause ? CameraState.CAMERA_DEVICE_READY : CameraState.STREAMING;
  }

  public float getFps() {
    return enPause || ferme ? 0 : (float) VisionSim.fps();
  }

  public void setActiveCamera(CameraName camera) {}

  public void stopStreaming() {
    enPause = true;
    VisionSim.pause(true);
  }

  public void resumeStreaming() {
    enPause = false;
    VisionSim.pause(false);
  }

  public void setProcessorEnabled(VisionProcessor p, boolean actif) {}

  public void close() {
    ferme = true;
    VisionSim.pause(true);
  }
}
