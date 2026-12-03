package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion;
import org.firstinspires.ftc.robotcore.external.ExportToBlocks;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

/**
 * Les modes de conduite de {@link ModesConduite}, rendus disponibles dans Blocks (« myBlocks »).
 * Une fois ce fichier et ModesConduite.java compilés dans OnBot Java, les blocs apparaissent dans
 * Blocks, catégorie « Java Classes » → ConduiteBlocks. Pour le vrai robot seulement.
 *
 * <p>Programme Blocks type : au début, « initialiser » ; dans la boucle, « conduire » avec le mode
 * en texte (TANK, ARCADE, ARCADE_DEUX_STICKS, MECANUM_ROBOT, MECANUM_TERRAIN) ; un bouton peut
 * appeler « modeSuivant » pour changer de mode.
 */
public class ConduiteBlocks extends BlocksOpModeCompanion {
  // Mêmes noms que TeleOpModesConduite : à changer pour ceux de la configuration du robot.
  static final String[] NOMS = {"avantGauche", "avantDroit", "arriereGauche", "arriereDroit"};

  @ExportToBlocks(heading = "Conduite", comment = "Sens des moteurs, freins, IMU. À appeler une fois avant START.",
      tooltip = "Les moteurs de gauche sont mis en REVERSE.")
  public static void initialiser() {
    for (int i = 0; i < 4; i++) {
      DcMotor m = hardwareMap.get(DcMotor.class, NOMS[i]);
      m.setDirection(i % 2 == 0 ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
      m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }
    IMU imu = hardwareMap.get(IMU.class, "imu");
    imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(
        RevHubOrientationOnRobot.LogoFacingDirection.UP, RevHubOrientationOnRobot.UsbFacingDirection.FORWARD)));
    imu.resetYaw();
  }

  @ExportToBlocks(heading = "Conduite", comment = "Lit gamepad1 et règle les 4 roues selon le mode.",
      tooltip = "bride : 0,3 pour un premier essai, 1 = pleine puissance", parameterLabels = {"mode", "bride"})
  public static void conduire(String mode, double bride) {
    ModesConduite.Mode m = ModesConduite.Mode.valueOf(mode.trim().toUpperCase());
    double cap = hardwareMap.get(IMU.class, "imu").getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
    double[] p = ModesConduite.puissances(m, gamepad1.left_stick_y, gamepad1.left_stick_x,
        gamepad1.right_stick_y, gamepad1.right_stick_x, cap);
    for (int i = 0; i < 4; i++) hardwareMap.get(DcMotor.class, NOMS[i]).setPower(p[i] * bride);
    telemetry.addData("Mode", m);
  }

  @ExportToBlocks(heading = "Conduite", comment = "Le mode qui suit (en boucle).", parameterLabels = {"mode"})
  public static String modeSuivant(String mode) {
    return ModesConduite.Mode.valueOf(mode.trim().toUpperCase()).voisin(+1).name();
  }
}
