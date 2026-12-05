package org.firstinspires.ftc.vision.apriltag;

import java.util.ArrayList;
import java.util.List;
import labo.VisionSim;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.vision.VisionProcessor;
import org.opencv.core.Point;

/**
 * Détecteur d'AprilTags, version simulée. La page détecte les tags (bibliothèque officielle) et envoie
 * une pose « par mètre de tag » ; ici, on la multiplie par la taille connue du tag, comme le vrai SDK.
 * Un tag hors de la liste est vu, mais sans distance (metadata et ftcPose à null).
 */
public class AprilTagProcessor implements VisionProcessor {
  private final AprilTagLibrary bibli;
  private final DistanceUnit unite;
  private final AngleUnit angles;

  private AprilTagProcessor(AprilTagLibrary bibli, DistanceUnit unite, AngleUnit angles) {
    this.bibli = bibli;
    this.unite = unite;
    this.angles = angles;
  }

  public static AprilTagProcessor easyCreateWithDefaults() {
    return new Builder().build();
  }

  public static class Builder {
    private AprilTagLibrary bibli = AprilTagGameDatabase.getCurrentGameTagLibrary();
    private DistanceUnit unite = DistanceUnit.INCH;
    private AngleUnit angles = AngleUnit.DEGREES;

    public Builder setTagLibrary(AprilTagLibrary b) {
      bibli = b;
      return this;
    }

    public Builder setOutputUnits(DistanceUnit d, AngleUnit a) {
      unite = d;
      angles = a;
      return this;
    }

    public Builder setDrawTagOutline(boolean b) {
      return this;
    }

    public Builder setDrawAxes(boolean b) {
      return this;
    }

    public Builder setDrawCubeProjection(boolean b) {
      return this;
    }

    public Builder setDrawTagID(boolean b) {
      return this;
    }

    /** Ignoré : la page utilise la focale de la caméra simulée (ou 747 px pour la webcam). */
    public Builder setLensIntrinsics(double fx, double fy, double cx, double cy) {
      return this;
    }

    public AprilTagProcessor build() {
      return new AprilTagProcessor(bibli, unite, angles);
    }
  }

  public List<AprilTagDetection> getDetections() {
    List<AprilTagDetection> vus = new ArrayList<>();
    for (VisionSim.Tag t : VisionSim.tags()) {
      AprilTagMetadata m = bibli.lookupTag(t.id());
      AprilTagPoseFtc pose = null;
      if (m != null) {
        double s = m.distanceUnit.toMeters(m.tagsize);            // pose par mètre de tag × vraie taille
        double x = t.x() * s, y = t.z() * s, z = -t.y() * s;      // caméra (x droite, y bas, z devant) -> FTC
        pose = new AprilTagPoseFtc(unite.fromMeters(x), unite.fromMeters(y), unite.fromMeters(z),
            angles.fromDegrees(t.lacet()), 0, 0, unite.fromMeters(Math.hypot(x, y)),
            angles.fromDegrees(Math.toDegrees(-Math.atan2(x, y))), angles.fromDegrees(Math.toDegrees(Math.atan2(z, y))));
      }
      vus.add(new AprilTagSingleDetection(t.id(), m, pose, new Point(t.cx(), t.cy()), System.nanoTime()));
    }
    return vus;
  }

  public List<AprilTagDetection> getFreshDetections() {
    return getDetections();
  }
}
