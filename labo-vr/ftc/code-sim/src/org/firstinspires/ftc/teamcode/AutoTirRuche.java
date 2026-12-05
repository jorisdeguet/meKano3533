package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

/**
 * Autonome : part de la position de départ du simulateur (côté rouge, contre le mur), glisse sur
 * sa droite, avance jusqu'en face de la ruche rouge, tourne de 90° à gauche (la bouche de la ruche
 * regarde le public), recule vers le public et tire les 4 POLLEN préchargés, à environ 1,15 m.
 */
@Autonomous(name = "Auto : tir dans la ruche", group = "Labo")
public class AutoTirRuche extends LinearOpMode {
  private DcMotor[] roues; // avant gauche, avant droit, arrière gauche, arrière droit
  private IMU imu;

  @Override
  public void runOpMode() {
    roues = new DcMotor[] {
      hardwareMap.get(DcMotor.class, "avantGauche"),
      hardwareMap.get(DcMotor.class, "avantDroit"),
      hardwareMap.get(DcMotor.class, "arriereGauche"),
      hardwareMap.get(DcMotor.class, "arriereDroit"),
    };
    roues[0].setDirection(DcMotorSimple.Direction.REVERSE);
    roues[2].setDirection(DcMotorSimple.Direction.REVERSE);
    for (DcMotor m : roues) {
      m.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
      m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }
    DcMotorEx lanceur = hardwareMap.get(DcMotorEx.class, "lanceur");
    Servo capot = hardwareMap.get(Servo.class, "capot");
    Servo pousseur = hardwareMap.get(Servo.class, "pousseur");
    pousseur.setPosition(ConfigRobot.POUSSEUR_REPOS);
    imu = hardwareMap.get(IMU.class, "imu");
    imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(
        RevHubOrientationOnRobot.LogoFacingDirection.UP, RevHubOrientationOnRobot.UsbFacingDirection.FORWARD)));
    imu.resetYaw();

    telemetry.addLine("Autonome prêt : 4 POLLEN chargés.");
    telemetry.update();
    waitForStart();

    // 1. Lancer le lanceur tout de suite : il lui faut environ une seconde pour prendre sa vitesse.
    double cible = ConfigRobot.ticksLanceur(ConfigRobot.TIR_VITESSE_MS);
    lanceur.setVelocity(cible);
    capot.setPosition(ConfigRobot.positionCapot(ConfigRobot.TIR_CAPOT_DEG));

    // 2. Aller au point de tir : 1,81 m vers la droite (le long du mur rouge), 1,28 m devant (on passe
    //    entre la ruche et la FLOWER du mur du public), un quart de tour à gauche pour faire face à la
    //    ruche, puis 0,35 m en arrière pour être à 1,15 m de sa bouche.
    deplacer(0, 1.81, 0.5);
    deplacer(1.28, 0, 0.5);
    tournerVers(90);
    deplacer(-0.35, 0, 0.4);

    // 3. Tirer 4 fois, en attendant à chaque fois que le lanceur ait repris sa vitesse.
    for (int tir = 1; tir <= 4 && opModeIsActive(); tir++) {
      ElapsedTime attente = new ElapsedTime();
      while (opModeIsActive() && Math.abs(lanceur.getVelocity() - cible) > 0.02 * cible && attente.seconds() < 3) {
        telemetry.addData("Tir", "%d : le lanceur reprend sa vitesse (%.2f m/s)", tir,
            lanceur.getVelocity() / ConfigRobot.TICKS_PAR_MS_LANCEUR);
        telemetry.update();
      }
      pousseur.setPosition(ConfigRobot.POUSSEUR_TIR);
      sleep(150);
      pousseur.setPosition(ConfigRobot.POUSSEUR_REPOS);
      sleep(250);
      telemetry.addData("Tir", "%d envoyé", tir);
      telemetry.update();
    }
    lanceur.setVelocity(0);
    telemetry.addLine("Fini.");
    telemetry.update();
    while (opModeIsActive()) idle();
  }

  /** Tourne sur place jusqu'au cap demandé (degrés, positif = à gauche), avec l'IMU. */
  private void tournerVers(double capDeg) {
    for (DcMotor m : roues) m.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    ElapsedTime chrono = new ElapsedTime();
    while (opModeIsActive() && chrono.seconds() < 3) {
      double erreur = capDeg - imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
      if (Math.abs(erreur) < 1) break;
      double p = Math.max(-0.4, Math.min(0.4, erreur * 0.02));
      // à gauche : roues de gauche en arrière, roues de droite en avant
      roues[0].setPower(-p); roues[2].setPower(-p);
      roues[1].setPower(p);  roues[3].setPower(p);
      telemetry.addData("Cap", "%.1f° (cible %.0f°)", capDeg - erreur, capDeg);
      telemetry.update();
    }
    for (DcMotor m : roues) m.setPower(0);
  }

  /** Déplacement en mètres (devant, droite) avec les encodeurs (RUN_TO_POSITION). */
  private void deplacer(double devant, double droite, double puissance) {
    double t = ConfigRobot.TICKS_PAR_METRE;
    int[] delta = {
      (int) Math.round((devant + droite) * t),
      (int) Math.round((devant - droite) * t),
      (int) Math.round((devant - droite) * t),
      (int) Math.round((devant + droite) * t),
    };
    for (int i = 0; i < 4; i++) {
      roues[i].setTargetPosition(roues[i].getCurrentPosition() + delta[i]);
      roues[i].setMode(DcMotor.RunMode.RUN_TO_POSITION);
      roues[i].setPower(puissance);
    }
    ElapsedTime chrono = new ElapsedTime();
    while (opModeIsActive() && chrono.seconds() < 4
        && (roues[0].isBusy() || roues[1].isBusy() || roues[2].isBusy() || roues[3].isBusy())) {
      telemetry.addData("Déplacement", "AVG %d / %d", roues[0].getCurrentPosition(), roues[0].getTargetPosition());
      telemetry.update();
    }
    for (DcMotor m : roues) {
      m.setPower(0);
      m.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }
  }
}
