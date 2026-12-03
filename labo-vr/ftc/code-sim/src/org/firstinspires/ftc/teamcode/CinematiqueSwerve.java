package org.firstinspires.ftc.teamcode;

/**
 * Le calcul d'une conduite swerve à 4 modules : pour un mouvement voulu du robot, l'angle et la
 * vitesse de chaque roue. Rien que des calculs (pas de matériel), comme {@link ModesConduite}.
 *
 * <p>Un robot swerve FTC a, par module, un moteur pour la roue et un servo continu (souvent un Axon)
 * pour l'orienter, avec un encodeur absolu branché sur une entrée analogique du Control Hub. Le code
 * qui lit ces encodeurs et règle les servos dépend du robot : à écrire quand on en aura un. Le
 * simulateur ne montre qu'un robot mecanum, donc ce fichier n'y est pas essayé.
 *
 * <p>Repère : x vers l'avant, y vers la gauche, rotation positive vers la gauche (comme WPILib).
 */
public final class CinematiqueSwerve {
  /** Distance entre les roues avant et arrière, et entre gauche et droite (mètres). À mesurer. */
  private final double empattement, voie;

  public CinematiqueSwerve(double empattementM, double voieM) {
    this.empattement = empattementM;
    this.voie = voieM;
  }

  /** L'ordre d'un module : angle de la roue (radians, 0 = vers l'avant) et vitesse (-1 à 1). */
  public static final class Module {
    public final double angle, vitesse;

    Module(double angle, double vitesse) {
      this.angle = angle;
      this.vitesse = vitesse;
    }
  }

  /**
   * @param vx avancer (-1 à 1)
   * @param vy glisser à gauche (-1 à 1)
   * @param omega tourner à gauche (-1 à 1)
   * @param capRad lacet du robot, pour la conduite relative au terrain (0 = relative au robot)
   * @return 4 modules : avant gauche, avant droit, arrière gauche, arrière droit
   */
  public Module[] calculer(double vx, double vy, double omega, double capRad) {
    double c = Math.cos(-capRad), s = Math.sin(-capRad);
    double x = vx * c - vy * s, y = vx * s + vy * c;
    double r = Math.hypot(empattement, voie);
    double a = empattement / r, b = voie / r; // part de la rotation sur chaque axe
    double[][] pos = {{+a, +b}, {+a, -b}, {-a, +b}, {-a, -b}}; // AvG, AvD, ArG, ArD
    double[] vitesses = new double[4], angles = new double[4];
    double max = 1;
    for (int i = 0; i < 4; i++) {
      // vitesse d'un point du robot = translation + omega × position
      double mx = x - omega * pos[i][1];
      double my = y + omega * pos[i][0];
      vitesses[i] = Math.hypot(mx, my);
      angles[i] = Math.atan2(my, mx);
      max = Math.max(max, vitesses[i]);
    }
    Module[] m = new Module[4];
    for (int i = 0; i < 4; i++) m[i] = new Module(angles[i], vitesses[i] / max);
    return m;
  }

  /**
   * Ne jamais faire tourner un module de plus de 90° : on vise l'angle opposé et on inverse la roue.
   *
   * @param angleActuel angle mesuré du module (radians)
   */
  public static Module optimiser(Module voulu, double angleActuel) {
    double ecart = normaliser(voulu.angle - angleActuel);
    if (Math.abs(ecart) > Math.PI / 2) {
      return new Module(normaliser(voulu.angle + Math.PI), -voulu.vitesse);
    }
    return voulu;
  }

  public static double normaliser(double a) {
    return Math.atan2(Math.sin(a), Math.cos(a));
  }
}
