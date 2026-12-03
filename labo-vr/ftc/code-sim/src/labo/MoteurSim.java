package labo;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.Range;

/**
 * Un moteur goBILDA simulé avec son encodeur. La physique (vitesse du robot, lanceur) est calculée
 * par la page ; ici on ne fait que traduire puissance ↔ ticks, comme le ferait le Control Hub.
 */
final class MoteurSim implements DcMotorEx {
  final String nom;
  /** Vrai pour les roues de gauche : montées en miroir, elles tournent à l'envers des roues de droite. */
  final boolean monteEnMiroir;
  final double ticksParSecondeMax;

  private volatile Direction direction = Direction.FORWARD;
  private volatile RunMode mode = RunMode.RUN_WITHOUT_ENCODER;
  private volatile ZeroPowerBehavior arret = ZeroPowerBehavior.BRAKE;
  private volatile double puissance;
  private volatile int cible;
  private volatile double ticksArbre; // position de l'arbre (sens FORWARD), donnée par la page
  private volatile double vitesseArbre; // ticks/s
  private volatile double origine;

  MoteurSim(String nom, boolean monteEnMiroir, double ticksParSecondeMax) {
    this.nom = nom;
    this.monteEnMiroir = monteEnMiroir;
    this.ticksParSecondeMax = ticksParSecondeMax;
  }

  private int signe() {
    return direction == Direction.REVERSE ? -1 : 1;
  }

  /** La page donne ce que fait vraiment la roue (ou le lanceur), en ticks « vus de l'arbre ». */
  void mesurer(double ticksPhysiques, double ticksParSecondePhysiques) {
    int m = monteEnMiroir ? -1 : 1;
    ticksArbre = ticksPhysiques * m;
    vitesseArbre = ticksParSecondePhysiques * m;
  }

  /** Puissance réellement envoyée, dans le sens « physique » (+ = la roue pousse le robot vers l'avant). */
  double puissancePhysique() {
    double p = puissance;
    if (mode == RunMode.STOP_AND_RESET_ENCODER) {
      p = 0;
    } else if (mode == RunMode.RUN_TO_POSITION) {
      double erreur = cible - getCurrentPosition();
      double max = Math.abs(puissance);
      p = Range.clip(erreur * 0.01, -max, max); // un petit régulateur P, comme celui du hub
      if (!isBusy()) p = 0;
    }
    return p * signe() * (monteEnMiroir ? -1 : 1);
  }

  void remettreAZero() {
    puissance = 0;
    mode = RunMode.RUN_WITHOUT_ENCODER;
    direction = Direction.FORWARD;
  }

  @Override
  public String getDeviceName() {
    return nom;
  }

  @Override
  public void setDirection(Direction d) {
    direction = d;
  }

  @Override
  public Direction getDirection() {
    return direction;
  }

  @Override
  public void setPower(double p) {
    puissance = Range.clip(p, -1, 1);
  }

  @Override
  public double getPower() {
    return puissance;
  }

  @Override
  public void setMode(RunMode m) {
    if (m == RunMode.STOP_AND_RESET_ENCODER) {
      origine = ticksArbre;
      puissance = 0;
    }
    mode = m;
  }

  @Override
  public RunMode getMode() {
    return mode;
  }

  @Override
  public void setZeroPowerBehavior(ZeroPowerBehavior z) {
    arret = z;
  }

  @Override
  public ZeroPowerBehavior getZeroPowerBehavior() {
    return arret;
  }

  @Override
  public int getCurrentPosition() {
    return (int) Math.round((ticksArbre - origine) * signe());
  }

  @Override
  public void setTargetPosition(int position) {
    cible = position;
  }

  @Override
  public int getTargetPosition() {
    return cible;
  }

  @Override
  public boolean isBusy() {
    return mode == RunMode.RUN_TO_POSITION && Math.abs(cible - getCurrentPosition()) > 10;
  }

  @Override
  public void setVelocity(double ticksParSeconde) {
    puissance = Range.clip(ticksParSeconde / ticksParSecondeMax, -1, 1);
  }

  @Override
  public double getVelocity() {
    return vitesseArbre * signe();
  }
}
