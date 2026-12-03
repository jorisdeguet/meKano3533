package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import java.util.List;
import org.firstinspires.ftc.robotcore.external.ClassFactory;
import org.firstinspires.ftc.robotcore.external.hardware.camera.CameraName;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagGameDatabase;
import org.firstinspires.ftc.vision.apriltag.AprilTagLibrary;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

/**
 * Diagnostic d'une ou deux webcams USB sur le Control Hub, avec détection d'AprilTags (famille
 * 36h11, celle de FTC et de FRC). Écrit pour le SDK FTC 12.0. Pour le vrai robot : à coller dans OnBot Java ou Android Studio.
 * Ne marche pas dans le simulateur du labo VR (pas de caméra).
 *
 * <p>Configuration du robot (Driver Hub → Configure Robot → Scan) : les webcams apparaissent sous
 * le Control Hub, à nommer « Webcam 1 » et « Webcam 2 ». Une seule webcam suffit.
 *
 * <pre>
 *   A / B      webcam 1 / webcam 2 (il n'y a qu'une image à la fois : c'est une caméra « commutable »)
 *   croix haut / bas    arrêter / reprendre l'image (économise le processeur)
 * </pre>
 *
 * Image en direct : sur le Driver Hub, pendant INIT, menu ⋮ → Camera Stream (toucher l'image pour
 * la rafraîchir). Les tags trouvés y sont encadrés, avec leurs axes.
 */
@TeleOp(name = "Diagnostic caméras et AprilTags", group = "Labo")
public class DiagnosticCameras extends LinearOpMode {
  /**
   * Côté du carré noir des tags imprimés, bord extérieur, en centimètres. À MESURER à la règle : la
   * distance calculée en dépend directement. (16,51 cm = tags FRC officiels de 6,5 po.)
   */
  static final double TAILLE_TAG_CM = 16.51;

  /** Les numéros de tags qu'on reconnaît à notre taille (un tag hors de la liste est vu, mais sans distance). */
  static final int PREMIER_ID = 0, DERNIER_ID = 586; // toute la famille 36h11

  @Override
  public void runOpMode() {
    // Les webcams de la configuration active, quel que soit leur nom (« CAM », « Webcam 1 »…).
    List<WebcamName> webcams = hardwareMap.getAll(WebcamName.class);
    WebcamName webcam1 = webcams.size() > 0 ? webcams.get(0) : null;
    WebcamName webcam2 = webcams.size() > 1 ? webcams.get(1) : null;
    if (webcam1 == null) {
      telemetry.addLine("Aucune webcam dans la configuration active du robot.");
      telemetry.addLine("Driver Hub → Configure Robot → Scan, puis sauvegarder et activer la configuration.");
      telemetry.update();
      waitForStart();
      return;
    }

    // Les tags de la saison (taille officielle), plus nos tags imprimés à leur taille mesurée.
    AprilTagLibrary.Builder bibli = new AprilTagLibrary.Builder()
        .setAllowOverwrite(true)
        .addTags(AprilTagGameDatabase.getCurrentGameTagLibrary());
    for (int id = PREMIER_ID; id <= DERNIER_ID; id++) {
      bibli.addTag(id, "Imprimé " + id, TAILLE_TAG_CM, DistanceUnit.CM);
    }

    AprilTagProcessor aprilTag = new AprilTagProcessor.Builder()
        .setTagLibrary(bibli.build())
        .setDrawTagOutline(true)
        .setDrawAxes(true)
        .setOutputUnits(DistanceUnit.CM, AngleUnit.DEGREES)
        .build();

    CameraName camera = webcam2 == null
        ? webcam1
        : ClassFactory.getInstance().getCameraManager().nameForSwitchableCamera(webcam1, webcam2);
    VisionPortal portail = new VisionPortal.Builder()
        .setCamera(camera)
        .addProcessor(aprilTag)
        .build();

    String active = "Webcam 1 (" + hardwareMap.getNamesOf(webcam1).iterator().next() + ")";
    while (!isStarted() && !isStopRequested()) {
      active = boutons(portail, webcam1, webcam2, active);
      afficher(portail, aprilTag, active, webcam2 != null);
      sleep(50);
    }
    while (opModeIsActive()) {
      active = boutons(portail, webcam1, webcam2, active);
      afficher(portail, aprilTag, active, webcam2 != null);
      sleep(50);
    }
    portail.close();
  }

  private String boutons(VisionPortal portail, WebcamName w1, WebcamName w2, String active) {
    if (w2 != null && gamepad1.a && !active.startsWith("Webcam 1")) {
      portail.setActiveCamera(w1);
      active = "Webcam 1 (" + hardwareMap.getNamesOf(w1).iterator().next() + ")";
    }
    if (w2 != null && gamepad1.b && !active.startsWith("Webcam 2")) {
      portail.setActiveCamera(w2);
      active = "Webcam 2 (" + hardwareMap.getNamesOf(w2).iterator().next() + ")";
    }
    if (gamepad1.dpad_up) portail.stopStreaming();
    if (gamepad1.dpad_down) portail.resumeStreaming();
    return active;
  }

  private void afficher(VisionPortal portail, AprilTagProcessor aprilTag, String active, boolean deux) {
    telemetry.addData("Caméra", "%s  (%s)%s", active, portail.getCameraState(),
        deux ? "   A / B pour changer" : "");
    telemetry.addData("Images par seconde", "%.1f", portail.getFps());
    telemetry.addData("Taille des tags", "%.2f cm (à vérifier à la règle)", TAILLE_TAG_CM);

    List<AprilTagDetection> vus = aprilTag.getDetections();
    telemetry.addData("Tags vus", vus.size());
    for (AprilTagDetection vu : vus) {
      // SDK 12 : un tag seul est une AprilTagSingleDetection (id, metadata, center) ; il existe aussi
      // des « grappes » de tags (AprilTagClusterDetection), qu'on ignore ici.
      if (!(vu instanceof AprilTagSingleDetection)) continue;
      AprilTagSingleDetection d = (AprilTagSingleDetection) vu;
      if (d.metadata != null) {
        telemetry.addLine(String.format("ID %d (%s) : distance %.1f cm, cap %.1f°, hauteur %.1f°",
            d.id, d.metadata.name, d.ftcPose.range, d.ftcPose.bearing, d.ftcPose.elevation));
        telemetry.addLine(String.format("    x %.1f  y %.1f  z %.1f cm   lacet %.1f°",
            d.ftcPose.x, d.ftcPose.y, d.ftcPose.z, d.ftcPose.yaw));
      } else {
        telemetry.addLine(String.format("ID %d : inconnu (pas dans la liste), centre à (%.0f, %.0f) px",
            d.id, d.center.x, d.center.y));
      }
    }
    telemetry.addLine();
    telemetry.addLine("cap = vers la gauche +, hauteur = vers le haut +, y = distance devant la caméra");
    telemetry.update();
  }
}
