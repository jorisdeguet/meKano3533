package org.firstinspires.ftc.vision.apriltag;

import java.util.Map;
import java.util.TreeMap;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/** La liste des tags connus du code (sous-ensemble du SDK FTC). */
public class AprilTagLibrary {
  private final Map<Integer, AprilTagMetadata> tags;

  private AprilTagLibrary(Map<Integer, AprilTagMetadata> tags) {
    this.tags = tags;
  }

  public AprilTagMetadata lookupTag(int id) {
    return tags.get(id);
  }

  public AprilTagMetadata[] getAllTags() {
    return tags.values().toArray(new AprilTagMetadata[0]);
  }

  public static class Builder {
    private final Map<Integer, AprilTagMetadata> tags = new TreeMap<>();
    private boolean remplacer;

    public Builder setAllowOverwrite(boolean b) {
      remplacer = b;
      return this;
    }

    public Builder addTag(AprilTagMetadata t) {
      if (tags.containsKey(t.id) && !remplacer)
        throw new IllegalArgumentException("Tag " + t.id + " déjà dans la liste (setAllowOverwrite(true) pour le remplacer)");
      tags.put(t.id, t);
      return this;
    }

    public Builder addTag(int id, String name, double size, DistanceUnit unit) {
      return addTag(new AprilTagMetadata(id, name, size, unit));
    }

    public Builder addTags(AprilTagLibrary lib) {
      for (AprilTagMetadata t : lib.getAllTags()) addTag(t);
      return this;
    }

    public AprilTagLibrary build() {
      return new AprilTagLibrary(new TreeMap<>(tags));
    }
  }
}
