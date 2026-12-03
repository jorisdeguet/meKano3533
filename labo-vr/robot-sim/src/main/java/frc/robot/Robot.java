package frc.robot;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.math.util.Units;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.wpilibj.Joystick;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.drive.DifferentialDrive;
import edu.wpi.first.wpilibj.simulation.DifferentialDrivetrainSim;
import edu.wpi.first.wpilibj.simulation.DriverStationSim;
import edu.wpi.first.wpilibj.smartdashboard.Field2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;

/**
 * Robot « tank » (comme HankLeTank) qui roule dans le simulateur VR du dossier labo-vr.
 *
 * <p>SIMULATION SEULEMENT : aucun moteur réel n'est créé. Sur un vrai roboRIO, ce programme ne
 * fait rien bouger.
 *
 * <p>Le lien avec la page VR passe par NetworkTables (port 5810 sur l'ordinateur) :
 * <ul>
 *   <li>le code publie la position du robot dans « Field » (Field2d) : la page VR l'affiche ;
 *   <li>la page VR publie ce que « voit » la caméra du robot dans la table « limelight » (tv, tx,
 *       ty, ta, tid), comme une vraie Limelight : le code s'en sert pour viser.
 * </ul>
 */
public class Robot extends TimedRobot {
  // Manette 0 : une F310 en mode X, ou le clavier dans la fenêtre « Sim GUI » (W/S, A/D, bouton 1 = Z).
  private final Joystick manette = new Joystick(0);

  // Sorties moteur, de −1 à 1. Sur un vrai robot, on y brancherait des SparkMax.
  private double gauche = 0;
  private double droite = 0;
  private final DifferentialDrive conduite = new DifferentialDrive(v -> gauche = v, v -> droite = v);

  // Physique d'un châssis à 4 roues, 2 NEO par côté. Valeurs approximatives.
  private final DifferentialDrivetrainSim physique =
      new DifferentialDrivetrainSim(
          DCMotor.getNEO(2), // 2 moteurs par côté
          8.45, // réduction
          6.0, // moment d'inertie (kg·m²)
          50.0, // masse (kg)
          Units.inchesToMeters(3), // rayon de roue
          0.60, // voie (m)
          null);

  private final Field2d terrain = new Field2d();
  private final NetworkTable limelight = NetworkTableInstance.getDefault().getTable("limelight");

  // Départ : côté rouge (x grand), au centre, tourné vers les bleus. Repère WPILib, en mètres.
  private static final Pose2d DEPART = new Pose2d(15.3, 4.03, Rotation2d.k180deg);

  // Réglages de l'aide à la visée.
  private static final double KP_VISEE = 0.006; // rotation par degré d'écart (trop fort = le robot oscille)
  private static final double TA_ARRET = 0.9; // surface du tag (en % de l'image) où l'on s'arrête

  // Suivi d'un point décalé du tag (bouton 2) : décalage vu de face, en mètres, et distance visée.
  private static final double OFFSET_DEVANT = 0.0;
  private static final double OFFSET_DROITE = 0.5;
  private static final double OFFSET_HAUT = 0.0;
  private static final double DISTANCE_CIBLE = 1.5;
  private static final double KP_DISTANCE = 0.4; // vitesse par mètre d'écart
  private static final double TOLERANCE_DEGRES = 1.0, TOLERANCE_METRES = 0.03;
  private static final double COMMANDE_MIN = 0.03; // en dessous, le robot ne bouge pas (frottements, deadband)

  /** Correction proportionnelle avec une commande minimale, et zéro dans la tolérance. */
  private static double corriger(double erreur, double kp, double tolerance, double max) {
    if (Math.abs(erreur) < tolerance) {
      return 0;
    }
    double c = kp * erreur;
    return Math.copySign(MathUtil.clamp(Math.abs(c), COMMANDE_MIN, max), c);
  }

  @Override
  public void robotInit() {
    SmartDashboard.putData("Field", terrain);
    conduite.setDeadband(0); // sinon DifferentialDrive ignore les commandes de moins de 0,02
    physique.setPose(DEPART);
    if (isReal()) {
      System.out.println("robot-sim : programme de SIMULATION, aucun moteur n'est commandé sur ce robot.");
    }
  }

  @Override
  public void robotPeriodic() {
    if (isDisabled()) {
      conduite.stopMotor(); // à l'arrêt quand le robot est désactivé
    }
    SmartDashboard.putNumber("Sim/Gauche", gauche);
    SmartDashboard.putNumber("Sim/Droite", droite);
    SmartDashboard.putBoolean("Sim/Tag vu", tagVu());
    SmartDashboard.putNumber("Sim/tx", tx());
    SmartDashboard.putNumber("Sim/tid", limelight.getEntry("tid").getDouble(-1));
  }

  private boolean tagVu() {
    return limelight.getEntry("tv").getDouble(0) >= 1;
  }

  private double tx() {
    return limelight.getEntry("tx").getDouble(0);
  }

  /** Rotation pour centrer le tag : tx > 0 = tag à droite, donc tourner à droite (rotation négative). */
  private double rotationVisee() {
    return MathUtil.clamp(-KP_VISEE * tx(), -0.15, 0.15);
  }

  @Override
  public void teleopPeriodic() {
    double avance = -MathUtil.applyDeadband(manette.getRawAxis(1), 0.1);
    double rotation = -MathUtil.applyDeadband(manette.getRawAxis(0), 0.1);
    if (manette.getRawButton(1) && tagVu()) {
      rotation = rotationVisee(); // aide à la visée tant que le bouton 1 est maintenu
    }
    if (manette.getRawButton(2) && tagVu()) {
      // suivre un point décalé du tag, et s'en approcher jusqu'à DISTANCE_CIBLE
      double[] pose = limelight.getEntry("targetpose_cameraspace").getDoubleArray(new double[6]);
      SuiviTag.Cible c = SuiviTag.pointDecale(pose, OFFSET_DEVANT, OFFSET_DROITE, OFFSET_HAUT);
      SmartDashboard.putNumber("Sim/point tx", c.txDegres());
      SmartDashboard.putNumber("Sim/point distance", c.distance());
      rotation = corriger(-c.txDegres(), KP_VISEE, TOLERANCE_DEGRES, 0.15);
      avance = Math.abs(c.txDegres()) < 8
          ? corriger(c.distance() - DISTANCE_CIBLE, KP_DISTANCE, TOLERANCE_METRES, 0.3) : 0;
      conduite.arcadeDrive(avance, rotation, false);
      return;
    }
    conduite.arcadeDrive(avance * 0.8, rotation * 0.6);
  }

  /** Autonome : chercher un tag en tournant, le centrer, puis s'en approcher. */
  @Override
  public void autonomousPeriodic() {
    if (!limelight.containsKey("tv")) {
      conduite.stopMotor(); // la page VR (la « caméra ») n'est pas encore connectée : on attend
      return;
    }
    if (!tagVu()) {
      conduite.arcadeDrive(0, 0.12); // tourner doucement sur place pour chercher
      return;
    }
    double ta = limelight.getEntry("ta").getDouble(0);
    double avance = (Math.abs(tx()) < 5 && ta < TA_ARRET) ? 0.35 : 0;
    conduite.arcadeDrive(avance, rotationVisee(), false);
  }

  @Override
  public void simulationInit() {
    // Pour un essai sans fenêtre : SIM_AUTONOME=1 ./gradlew simulateJava active l'autonome tout seul.
    if (System.getenv("SIM_SUIVI") != null) { // essai : téléop, bouton 2 maintenu (suivi du point décalé)
      DriverStationSim.setAutonomous(false);
      DriverStationSim.setEnabled(true);
      DriverStationSim.notifyNewData();
    }
    if (System.getenv("SIM_AUTONOME") != null) {
      DriverStationSim.setAutonomous(true);
      DriverStationSim.setEnabled(true);
      DriverStationSim.notifyNewData();
    }
  }

  @Override
  public void simulationPeriodic() {
    if (System.getenv("SIM_SUIVI") != null) {
      DriverStationSim.setJoystickButtonCount(0, 4);
      DriverStationSim.setJoystickButton(0, 2, true);
      DriverStationSim.notifyNewData();
    }
    double v = RobotController.getBatteryVoltage();
    physique.setInputs(gauche * v, droite * v);
    physique.update(0.02);
    terrain.setRobotPose(physique.getPose());
  }
}
