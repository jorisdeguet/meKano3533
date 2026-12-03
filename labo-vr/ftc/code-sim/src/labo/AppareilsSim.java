package labo;

import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;
import java.util.ArrayList;
import java.util.List;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

/** Servo simulé : il va tout de suite à la position demandée. */
final class ServoSim implements Servo {
  final String nom;
  private volatile double position = 0;
  private volatile Direction direction = Direction.FORWARD;

  ServoSim(String nom) {
    this.nom = nom;
  }

  /** Position réelle du servo, après le sens. */
  double positionPhysique() {
    return direction == Direction.REVERSE ? 1 - position : position;
  }

  @Override
  public String getDeviceName() {
    return nom;
  }

  @Override
  public void setPosition(double p) {
    position = Range.clip(p, 0, 1);
  }

  @Override
  public double getPosition() {
    return position;
  }

  @Override
  public void setDirection(Direction d) {
    direction = d;
  }

  @Override
  public Direction getDirection() {
    return direction;
  }
}

/** IMU du Control Hub : la page donne l'angle du robot. */
final class ImuSim implements IMU {
  private volatile double lacetBrut; // degrés, positif = vers la gauche
  private volatile double origine;

  void mesurer(double lacetDegres) {
    lacetBrut = lacetDegres;
  }

  @Override
  public String getDeviceName() {
    return "imu";
  }

  @Override
  public boolean initialize(Parameters parameters) {
    return true;
  }

  @Override
  public void resetYaw() {
    origine = lacetBrut;
  }

  @Override
  public YawPitchRollAngles getRobotYawPitchRollAngles() {
    double l = lacetBrut - origine;
    l = ((l + 180) % 360 + 360) % 360 - 180;
    return new YawPitchRollAngles(AngleUnit.DEGREES, l, 0, 0, System.nanoTime());
  }
}

/** Télémétrie : les lignes sont envoyées à la page à chaque update(). */
final class TelemetrySim implements Telemetry {
  private final List<String> enCours = new ArrayList<>();
  private volatile List<String> affichees = List.of();

  private static final Item ITEM = new Item() {};

  @Override
  public synchronized Item addData(String caption, Object value) {
    enCours.add(caption + " : " + value);
    return ITEM;
  }

  @Override
  public synchronized Item addData(String caption, String format, Object... args) {
    return addData(caption, String.format(format, args));
  }

  @Override
  public synchronized void addLine(String ligne) {
    enCours.add(ligne);
  }

  @Override
  public synchronized void addLine() {
    enCours.add("");
  }

  @Override
  public synchronized void clear() {
    enCours.clear();
  }

  @Override
  public synchronized boolean update() {
    affichees = List.copyOf(enCours);
    enCours.clear();
    return true;
  }

  List<String> lignes() {
    return affichees;
  }

  void effacerTout() {
    clear();
    affichees = List.of();
  }
}
