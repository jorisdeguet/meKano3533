package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

/**
 * Téléop d'un robot mecanum avec un lanceur. Manette 1 :
 *
 * <pre>
 *   stick gauche   avancer / glisser
 *   stick droit    viser : gauche-droite = tourner le robot, haut-bas = angle du capot
 *   gâchette droite  tirer (sans attendre que le lanceur soit à la bonne vitesse)
 *   bumper droit   ramasser                 bumper gauche  rouler lentement
 *   X              lanceur marche / arrêt (en marche au départ)   A / B   vitesse du lanceur − / +
 *   croix haut/bas capot + / − (1° par appui)              Y              conduite relative au terrain ↔ au robot
 * </pre>
 */
@TeleOp(name = "Téléop mecanum", group = "Labo")
public class TeleOpMecanum extends LinearOpMode {
  @Override
  public void runOpMode() {
    DcMotor avantGauche = hardwareMap.get(DcMotor.class, "avantGauche");
    DcMotor avantDroit = hardwareMap.get(DcMotor.class, "avantDroit");
    DcMotor arriereGauche = hardwareMap.get(DcMotor.class, "arriereGauche");
    DcMotor arriereDroit = hardwareMap.get(DcMotor.class, "arriereDroit");
    DcMotor ramasseur = hardwareMap.get(DcMotor.class, "ramasseur");
    DcMotorEx lanceur = hardwareMap.get(DcMotorEx.class, "lanceur");
    Servo capot = hardwareMap.get(Servo.class, "capot");
    Servo pousseur = hardwareMap.get(Servo.class, "pousseur");
    IMU imu = hardwareMap.get(IMU.class, "imu");

    // Les moteurs de gauche sont montés en miroir : sans ça, le robot tourne sur place au lieu d'avancer.
    avantGauche.setDirection(DcMotorSimple.Direction.REVERSE);
    arriereGauche.setDirection(DcMotorSimple.Direction.REVERSE);
    lanceur.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(
        RevHubOrientationOnRobot.LogoFacingDirection.UP, RevHubOrientationOnRobot.UsbFacingDirection.FORWARD)));

    double vitesseLanceur = ConfigRobot.TIR_VITESSE_MS;
    double capotDeg = ConfigRobot.TIR_CAPOT_DEG;
    boolean lanceurEnMarche = true; // prêt à tirer dès START
    final double CAPOT_DEG_PAR_S = 25; // vitesse du capot au stick droit
    ElapsedTime boucle = new ElapsedTime();
    boolean relatifTerrain = false;
    Boutons avant = new Boutons();
    ElapsedTime depuisTir = new ElapsedTime();
    pousseur.setPosition(ConfigRobot.POUSSEUR_REPOS);

    telemetry.addLine("Prêt. Appuyer sur START.");
    telemetry.update();
    waitForStart();
    imu.resetYaw();

    while (opModeIsActive()) {
      Boutons b = new Boutons(gamepad1.a, gamepad1.b, gamepad1.x, gamepad1.y, gamepad1.dpad_up, gamepad1.dpad_down);
      if (b.x && !avant.x) lanceurEnMarche = !lanceurEnMarche;
      if (b.a && !avant.a) vitesseLanceur -= 0.05;
      if (b.b && !avant.b) vitesseLanceur += 0.05;
      if (b.haut && !avant.haut) capotDeg += 1;
      if (b.bas && !avant.bas) capotDeg -= 1;
      if (b.y && !avant.y) {
        relatifTerrain = !relatifTerrain;
        imu.resetYaw();
      }
      avant = b;
      // Stick droit haut / bas : le capot monte ou descend en continu (haut = négatif sur la manette).
      double dt = boucle.seconds();
      boucle.reset();
      capotDeg -= gamepad1.right_stick_y * CAPOT_DEG_PAR_S * dt;
      capotDeg = Math.max(ConfigRobot.CAPOT_MIN_DEG, Math.min(ConfigRobot.CAPOT_MAX_DEG, capotDeg));

      // --- Conduite mecanum (formule de gm0.org) ---
      double y = -gamepad1.left_stick_y; // vers le haut = négatif sur la manette
      double x = gamepad1.left_stick_x * 1.1; // les roues mecanum glissent un peu moins vite
      double rx = gamepad1.right_stick_x;
      if (relatifTerrain) {
        double cap = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
        double rotX = x * Math.cos(-cap) - y * Math.sin(-cap);
        double rotY = x * Math.sin(-cap) + y * Math.cos(-cap);
        x = rotX;
        y = rotY;
      }
      double lent = gamepad1.left_bumper ? 0.4 : 1.0;
      double d = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
      avantGauche.setPower((y + x + rx) / d * lent);
      arriereGauche.setPower((y - x + rx) / d * lent);
      avantDroit.setPower((y - x - rx) / d * lent);
      arriereDroit.setPower((y + x - rx) / d * lent);

      // --- Ramasseur, capot, lanceur ---
      ramasseur.setPower(gamepad1.right_bumper ? 1 : 0);
      capot.setPosition(ConfigRobot.positionCapot(capotDeg));
      double cible = lanceurEnMarche ? ConfigRobot.ticksLanceur(vitesseLanceur) : 0;
      lanceur.setVelocity(cible);
      boolean pret = lanceurEnMarche && Math.abs(lanceur.getVelocity() - cible) < 0.02 * cible;

      // --- Tir : le pousseur monte 0,15 s, puis redescend ; au plus un tir toutes les 0,3 s.
      // Pas de condition sur la vitesse du lanceur : « prêt » s'affiche pour savoir quand le tir sera bon.
      if (gamepad1.right_trigger > 0.5 && depuisTir.seconds() > 0.3) depuisTir.reset();
      pousseur.setPosition(depuisTir.seconds() < 0.15 ? ConfigRobot.POUSSEUR_TIR : ConfigRobot.POUSSEUR_REPOS);

      telemetry.addData("Conduite", relatifTerrain ? "relative au terrain" : "relative au robot");
      telemetry.addData("Lanceur", "%s, visé %.2f m/s, mesuré %.2f m/s %s", lanceurEnMarche ? "marche" : "arrêt",
          vitesseLanceur, lanceur.getVelocity() / ConfigRobot.TICKS_PAR_MS_LANCEUR, pret ? "(prêt)" : "");
      telemetry.addData("Capot", "%.0f°", capotDeg);
      telemetry.addData("Lacet", "%.1f°", imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));
      telemetry.update();
    }
  }

  /**
   * L'état de quelques boutons, pour réagir seulement au moment où on appuie. (Pas de « record » :
   * le SDK FTC sur le Control Hub n'accepte que du Java 8.)
   */
  private static final class Boutons {
    final boolean a, b, x, y, haut, bas;

    Boutons() {
      this(false, false, false, false, false, false);
    }

    Boutons(boolean a, boolean b, boolean x, boolean y, boolean haut, boolean bas) {
      this.a = a;
      this.b = b;
      this.x = x;
      this.y = y;
      this.haut = haut;
      this.bas = bas;
    }
  }
}
