package com.qualcomm.robotcore.eventloop.opmode;

/**
 * Propre au simulateur (n'existe pas dans le vrai SDK) : c'est le « Driver Station » qui démarre et
 * arrête un OpMode. À ne pas utiliser dans le code de l'équipe.
 */
public final class PiloteOpMode {
  private PiloteOpMode() {}

  public static void demarrer(OpMode op) {
    op.resetRuntime();
    op.demarre = true;
  }

  public static void arreter(OpMode op) {
    op.arretDemande = true;
  }

  public static boolean demarre(OpMode op) {
    return op.demarre;
  }

  public static boolean arretDemande(OpMode op) {
    return op.arretDemande;
  }

  public static void majTemps(OpMode op) {
    op.majTemps();
  }
}
