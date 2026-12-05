package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * Autonome : part de la position de départ du simulateur (côté rouge, contre le mur), glisse sur
 * sa droite jusqu'en face de la ruche rouge (à environ 1,3 m), et tire les 4 POLLEN préchargés.
 */
@Autonomous(name = "Auto : tir dans la ruche", group = "Labo")
public class AutoTirRuche extends LinearOpMode {
  private DcMotor[] roues; // avant gauche, avant droit, arrière gauche, arrière droit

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

    telemetry.addLine("Autonome prêt : 4 POLLEN chargés.");
    telemetry.update();
    waitForStart();

    // 1. Lancer le lanceur tout de suite : il lui faut environ une seconde pour prendre sa vitesse.
    double cible = ConfigRobot.ticksLanceur(ConfigRobot.TIR_VITESSE_MS);
    lanceur.setVelocity(cible);
    capot.setPosition(ConfigRobot.positionCapot(ConfigRobot.TIR_CAPOT_DEG));

    // 2. Aller au point de tir : 0,85 m vers la droite, sans avancer.
    deplacer(0, 0.85, 0.5);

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
