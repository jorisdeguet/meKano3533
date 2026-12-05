package org.firstinspires.ftc.vision.apriltag;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/** Les tags de la saison BIOBUZZ 2026-27 (manuel, section 9.9) : IDs 30 à 45, 3,25 po. */
public class AprilTagGameDatabase {
  private static final String[] GROUPES = {"Ruche rouge, côté opposé", "Ruche rouge, côté public",
      "Ruche bleue, côté public", "Ruche bleue, côté opposé"};

  public static AprilTagLibrary getCurrentGameTagLibrary() {
    AprilTagLibrary.Builder b = new AprilTagLibrary.Builder();
    for (int id = 30; id <= 45; id++)
      b.addTag(id, GROUPES[(id - 30) / 4] + " " + ((id - 30) % 4 + 1), 3.25, DistanceUnit.INCH);
    return b.build();
  }

  public static AprilTagLibrary getSampleTagLibrary() {
    return getCurrentGameTagLibrary();
  }
}
