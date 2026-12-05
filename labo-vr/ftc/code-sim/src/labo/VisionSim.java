package labo;

import java.util.ArrayList;
import java.util.List;

/** Les tags vus par l'encadré « Caméra du robot » de la page, reçus par la ligne « vision=… ». */
public final class VisionSim {
  /** Pose par mètre de tag, repère caméra (x droite, y bas, z devant), centre en pixels, lacet en degrés. */
  public record Tag(int id, double cx, double cy, double x, double y, double z, double lacet) {}

  private static volatile List<Tag> tags = List.of();
  private static volatile double fps;
  private static volatile boolean active;
  private static volatile boolean enPause;

  private VisionSim() {}

  /** « source;ips;id,cx,cy,x,y,z,lacet;… » ou « off ». */
  static void lire(String v) {
    if (v.equals("off")) {
      active = false;
      tags = List.of();
      return;
    }
    String[] p = v.split(";");
    active = true;
    fps = p.length > 1 ? Double.parseDouble(p[1]) : 0;
    List<Tag> l = new ArrayList<>();
    for (int i = 2; i < p.length; i++) {
      if (p[i].isEmpty()) continue;
      String[] d = p[i].split(",");
      l.add(new Tag(Integer.parseInt(d[0]), Double.parseDouble(d[1]), Double.parseDouble(d[2]),
          Double.parseDouble(d[3]), Double.parseDouble(d[4]), Double.parseDouble(d[5]), Double.parseDouble(d[6])));
    }
    tags = List.copyOf(l);
  }

  public static boolean active() {
    return active;
  }

  public static double fps() {
    return fps;
  }

  public static List<Tag> tags() {
    return enPause || !active ? List.of() : tags;
  }

  public static void pause(boolean p) {
    enPause = p;
  }
}
