package org.firstinspires.ftc.teamcode;

/**
 * Les modes de conduite d'un châssis à 4 roues (mecanum ou roues fixes). Rien que des calculs :
 * ce fichier ne touche pas aux moteurs, on peut donc le réutiliser dans n'importe quel OpMode.
 *
 * <p>Toutes les fonctions rendent les puissances des 4 roues dans l'ordre {avantGauche, avantDroit,
 * arriereGauche, arriereDroit}, entre -1 et 1, avec + = la roue pousse le robot vers l'avant.
 *
 * <p>Entrées : les valeurs brutes de la manette (gamepad1.left_stick_y est négatif vers le haut).
 */
public final class ModesConduite {
  private ModesConduite() {}

  public enum Mode {
    TANK("Tank : stick gauche = roues de gauche, stick droit = roues de droite"),
    ARCADE("Arcade 1 stick : stick gauche avance et tourne"),
    ARCADE_DEUX_STICKS("Arcade 2 sticks : stick gauche avance, stick droit tourne"),
    MECANUM_ROBOT("Mecanum relatif au robot : stick gauche avance et glisse"),
    MECANUM_TERRAIN("Mecanum relatif au terrain : « avant » = loin du pilote (Y remet à zéro)");

    public final String aide;

    Mode(String aide) {
      this.aide = aide;
    }

    /** Le mode suivant (ou précédent si pas = -1), en boucle. */
    public Mode voisin(int pas) {
      Mode[] tous = values();
      return tous[((ordinal() + pas) % tous.length + tous.length) % tous.length];
    }

    /** Vrai si ce mode a besoin de roues mecanum (glisser sur le côté). */
    public boolean demandeMecanum() {
      return this == MECANUM_ROBOT || this == MECANUM_TERRAIN;
    }
  }

  /**
   * @param ly gamepad1.left_stick_y (haut = négatif)
   * @param lx gamepad1.left_stick_x
   * @param ry gamepad1.right_stick_y (haut = négatif)
   * @param rx gamepad1.right_stick_x
   * @param capRad lacet du robot en radians (IMU, positif vers la gauche) ; sert au mode terrain
   */
  public static double[] puissances(Mode mode, double ly, double lx, double ry, double rx, double capRad) {
    switch (mode) {
      case TANK:
        return differentiel(-ly, -ry);
      case ARCADE:
        return arcade(-ly, lx);
      case ARCADE_DEUX_STICKS:
        return arcade(-ly, rx);
      case MECANUM_ROBOT:
        return mecanum(-ly, lx * 1.1, rx);
      case MECANUM_TERRAIN:
      default:
        // On tourne le vecteur du stick de -cap pour l'exprimer dans le repère du robot (gm0.org).
        double y = -ly, x = lx * 1.1;
        double xr = x * Math.cos(-capRad) - y * Math.sin(-capRad);
        double yr = x * Math.sin(-capRad) + y * Math.cos(-capRad);
        return mecanum(yr, xr, rx);
    }
  }

  /** Gauche et droite séparées : c'est la conduite d'un tank (et de HankLeTank en FRC). */
  public static double[] differentiel(double gauche, double droite) {
    double g = borne(gauche), d = borne(droite);
    return new double[] {g, d, g, d};
  }

  /** Avancer + tourner (tourner positif = vers la droite). */
  public static double[] arcade(double avance, double tourne) {
    double g = avance + tourne, d = avance - tourne;
    double max = Math.max(1, Math.max(Math.abs(g), Math.abs(d)));
    return differentiel(g / max, d / max);
  }

  /** Mecanum : y = avancer, x = glisser à droite, rx = tourner à droite. */
  public static double[] mecanum(double y, double x, double rx) {
    double d = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
    return new double[] {(y + x + rx) / d, (y - x - rx) / d, (y - x + rx) / d, (y + x - rx) / d};
  }

  private static double borne(double v) {
    return Math.max(-1, Math.min(1, v));
  }
}
