package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.util.Range;

/**
 * Réglages du robot FTC. Les valeurs viennent du simulateur (labo-vr/ftc) : il faudra les mesurer
 * sur le vrai robot avant de s'y fier.
 */
public final class ConfigRobot {
  private ConfigRobot() {}

  // Roues mecanum goBILDA 104 mm, moteurs 312 tr/min (537,7 ticks par tour)
  public static final double TICKS_PAR_TOUR_ROUE = 537.7;
  public static final double DIAMETRE_ROUE_M = 0.104;
  public static final double TICKS_PAR_METRE = TICKS_PAR_TOUR_ROUE / (Math.PI * DIAMETRE_ROUE_M);

  // Lanceur : 2800 ticks/s à pleine puissance donnent environ 11 m/s en sortie (simulateur)
  public static final double TICKS_PAR_MS_LANCEUR = 2800 / 11.0;

  // Capot : le servo va de 20° (position 0) à 78° (position 1) au-dessus de l'horizontale
  public static final double CAPOT_MIN_DEG = 20;
  public static final double CAPOT_MAX_DEG = 78;

  // Pousseur : il pousse une balle dans le lanceur
  public static final double POUSSEUR_REPOS = 0.0;
  public static final double POUSSEUR_TIR = 1.0;

  /**
   * Tir trouvé avec le banc d'essai du simulateur (2026-12-05, ruche placée selon le manuel) : robot à 1,3 m de la bouche de la
   * ruche rouge, face à elle. La vitesse doit rester entre 5,05 et 5,30 m/s.
   */
  public static final double TIR_CAPOT_DEG = 64;
  public static final double TIR_VITESSE_MS = 5.15;

  public static double positionCapot(double degres) {
    return Range.clip((degres - CAPOT_MIN_DEG) / (CAPOT_MAX_DEG - CAPOT_MIN_DEG), 0, 1);
  }

  public static double ticksLanceur(double metresParSeconde) {
    return metresParSeconde * TICKS_PAR_MS_LANCEUR;
  }
}
