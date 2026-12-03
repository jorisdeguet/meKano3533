package org.firstinspires.ftc.teamcode;

import android.util.Size;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import java.util.List;
import org.firstinspires.ftc.robotcore.external.ClassFactory;
import org.firstinspires.ftc.robotcore.external.hardware.camera.CameraName;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;

/**
 * Le plus simple possible : afficher la vidéo d'une ou deux webcams USB et prendre des photos.
 * Pas d'AprilTag, pas de moteur. Pour le vrai Control Hub (OnBot Java ou Android Studio).
 *
 * <p>Configuration du robot (Driver Hub → Configure Robot → Scan) : nommer les webcams
 * « Webcam 1 » et « Webcam 2 ». Une seule suffit.
 *
 * <pre>
 *   A / B   webcam 1 / webcam 2
 *   X       photo : enregistrée sur le Control Hub, /sdcard/VisionPortal-photoN.png
 * </pre>
 *
 * Voir la vidéo : sur le Driver Hub, pendant INIT, menu ⋮ → Camera Stream (toucher l'image pour
 * la rafraîchir). Récupérer les photos sur le Mac (Wi-Fi du Control Hub) :
 * {@code adb connect 192.168.43.1:5555} puis {@code adb pull /sdcard/VisionPortal-photo1.png}.
 */
@TeleOp(name = "Vidéo des caméras", group = "Labo")
public class VideoCameras extends LinearOpMode {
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

    // Deux webcams : une seule image à la fois, on passe de l'une à l'autre (caméra « commutable »).
    CameraName camera = webcam2 == null
        ? webcam1
        : ClassFactory.getInstance().getCameraManager().nameForSwitchableCamera(webcam1, webcam2);
    VisionPortal portail = new VisionPortal.Builder()
        .setCamera(camera)
        .setCameraResolution(new Size(640, 480))
        .enableLiveView(true)
        .build();

    String active = "Webcam 1 (" + hardwareMap.getNamesOf(webcam1).iterator().next() + ")";
    int photos = 0;
    boolean xAvant = false;
    while (!isStopRequested()) { // marche pendant INIT et après START
      if (webcam2 != null && gamepad1.a && !active.startsWith("Webcam 1")) {
        portail.setActiveCamera(webcam1);
        active = "Webcam 1 (" + hardwareMap.getNamesOf(webcam1).iterator().next() + ")";
      }
      if (webcam2 != null && gamepad1.b && !active.startsWith("Webcam 2")) {
        portail.setActiveCamera(webcam2);
        active = "Webcam 2 (" + hardwareMap.getNamesOf(webcam2).iterator().next() + ")";
      }
      if (gamepad1.x && !xAvant) {
        photos++;
        portail.saveNextFrameRaw("photo" + photos);
      }
      xAvant = gamepad1.x;

      telemetry.addData("Caméra", "%s  (%s)", active, portail.getCameraState());
      telemetry.addData("Images par seconde", "%.1f", portail.getFps());
      telemetry.addData("Photos prises", "%d  (X pour une photo)", photos);
      if (webcam2 != null) telemetry.addLine("A / B pour changer de webcam");
      telemetry.addLine("Vidéo : ⋮ → Camera Stream, pendant INIT");
      telemetry.update();
      sleep(50);
    }
    portail.close();
  }
}
