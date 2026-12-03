package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

/**
 * Téléop qui change de mode de conduite pendant qu'on roule. Il n'utilise que les 4 moteurs des
 * roues et l'IMU : il marche sur n'importe quel châssis à 4 moteurs (mecanum ou roues fixes).
 *
 * <pre>
 *   croix gauche / droite   mode précédent / suivant (affiché sur le Driver Hub)
 *   bumper gauche           rouler lentement (40 %)
 *   Y                       remettre le lacet à zéro (mode terrain : le robot doit regarder « loin du pilote »)
 * </pre>
 *
 * Pour un autre robot : changer les 4 noms ci-dessous (ceux de la configuration du Driver Hub) et
 * le sens des moteurs. Premier essai : robot sur cales, PUISSANCE_MAX à 0,3.
 */
@TeleOp(name = "Téléop : modes de conduite", group = "Labo")
public class TeleOpModesConduite extends LinearOpMode {
  // Noms dans la configuration du robot (Driver Hub → Configure Robot)
  static final String AVANT_GAUCHE = "avantGauche";
  static final String AVANT_DROIT = "avantDroit";
  static final String ARRIERE_GAUCHE = "arriereGauche";
  static final String ARRIERE_DROIT = "arriereDroit";

  /** Bride pour les premiers essais. Monter jusqu'à 1,0 une fois que tout tourne dans le bon sens. */
  static final double PUISSANCE_MAX = 0.3;

  @Override
  public void runOpMode() {
    DcMotor[] roues = {
      hardwareMap.get(DcMotor.class, AVANT_GAUCHE),
      hardwareMap.get(DcMotor.class, AVANT_DROIT),
      hardwareMap.get(DcMotor.class, ARRIERE_GAUCHE),
      hardwareMap.get(DcMotor.class, ARRIERE_DROIT),
    };
    // Les moteurs de gauche sont montés en miroir. Si le robot tourne sur place quand on veut
    // avancer, c'est ici qu'il faut changer.
    roues[0].setDirection(DcMotorSimple.Direction.REVERSE);
    roues[2].setDirection(DcMotorSimple.Direction.REVERSE);
    for (DcMotor m : roues) m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

    IMU imu = hardwareMap.get(IMU.class, "imu");
    imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(
        RevHubOrientationOnRobot.LogoFacingDirection.UP, RevHubOrientationOnRobot.UsbFacingDirection.FORWARD)));

    ModesConduite.Mode mode = ModesConduite.Mode.MECANUM_ROBOT;
    boolean gaucheAvant = false, droiteAvant = false, yAvant = false;

    while (opModeInInit()) {
      telemetry.addLine("Croix gauche / droite : changer de mode. Puis START.");
      telemetry.addData("Mode", mode);
      telemetry.update();
      idle();
    }
    imu.resetYaw();

    while (opModeIsActive()) {
      if (gamepad1.dpad_right && !droiteAvant) mode = mode.voisin(+1);
      if (gamepad1.dpad_left && !gaucheAvant) mode = mode.voisin(-1);
      if (gamepad1.y && !yAvant) imu.resetYaw();
      droiteAvant = gamepad1.dpad_right;
      gaucheAvant = gamepad1.dpad_left;
      yAvant = gamepad1.y;

      double cap = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
      double[] p = ModesConduite.puissances(mode, gamepad1.left_stick_y, gamepad1.left_stick_x,
          gamepad1.right_stick_y, gamepad1.right_stick_x, cap);
      double bride = PUISSANCE_MAX * (gamepad1.left_bumper ? 0.4 : 1.0);
      for (int i = 0; i < 4; i++) roues[i].setPower(p[i] * bride);

      telemetry.addData("Mode", mode);
      telemetry.addLine(mode.aide);
      telemetry.addData("Puissances", "AvG %.2f  AvD %.2f  ArG %.2f  ArD %.2f",
          p[0] * bride, p[1] * bride, p[2] * bride, p[3] * bride);
      telemetry.addData("Lacet", "%.1f°", Math.toDegrees(cap));
      telemetry.update();
    }
    for (DcMotor m : roues) m.setPower(0);
  }
}
