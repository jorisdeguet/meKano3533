package frc.robot;

/**
 * Primitives de suivi d'AprilTag, à partir des valeurs d'une Limelight (ou du simulateur VR, qui
 * publie les mêmes). Pensées pour être recopiées telles quelles dans le code de Lulu.
 *
 * <p>{@code targetpose_cameraspace} = position du tag dans le repère de la caméra :
 * [x (droite), y (bas), z (devant), tangage, lacet, roulis], en mètres et degrés. Lacet = 0 quand
 * le tag fait face à la caméra. ⚠️ Convention du simulateur : à comparer avec une vraie Limelight
 * avant de s'y fier sur le robot.
 */
public final class SuiviTag {
  private SuiviTag() {}

  /**
   * Une cible pour la visée : angle horizontal (°, positif = à droite), angle vertical (°, positif =
   * en haut) et distance au sol (m).
   */
  public record Cible(double txDegres, double tyDegres, double distance) {
    static Cible depuis(double x, double y, double z) {
      double sol = Math.hypot(x, z);
      return new Cible(Math.toDegrees(Math.atan2(x, z)), Math.toDegrees(Math.atan2(-y, sol)), sol);
    }
  }

  /** Le tag lui-même. */
  public static Cible tag(double[] pose) {
    return Cible.depuis(pose[0], pose[1], pose[2]);
  }

  /**
   * Un point décalé par rapport au tag, décrit comme on le voit en se tenant face au tag : {@code
   * devant} (vers nous), {@code droite}, {@code haut}, en mètres. Exemple : le centre d'un panier
   * 0,6 m derrière le tag → devant = −0,6.
   */
  public static Cible pointDecale(double[] pose, double devant, double droite, double haut) {
    double lacet = Math.toRadians(pose[4]);
    // vecteurs du tag dans le repère caméra (x droite, y bas, z devant)
    double[] versNous = {Math.sin(lacet), 0, -Math.cos(lacet)};
    double[] aDroite = {Math.cos(lacet), 0, Math.sin(lacet)};
    double x = pose[0] + versNous[0] * devant + aDroite[0] * droite;
    double y = pose[1] - haut;
    double z = pose[2] + versNous[2] * devant + aDroite[2] * droite;
    return Cible.depuis(x, y, z);
  }
}
