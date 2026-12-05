package labo;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.PiloteOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Un « Control Hub » simulé sur l'ordinateur. Il fait tourner les OpModes de
 * org.firstinspires.ftc.teamcode et échange avec la page du terrain FTC (labo-vr/ftc/) :
 *
 * <ul>
 *   <li>la page envoie la manette, la position des roues, l'angle du robot et la vitesse du lanceur ;
 *   <li>le simulateur répond avec la puissance des moteurs, la position des servos et la télémétrie.
 * </ul>
 *
 * <p>Tout reste sur l'ordinateur (127.0.0.1, port 8124). Rien n'est envoyé à un vrai robot.
 *
 * <p>Configuration du robot simulé (comme celle choisie sur le Driver Station) :
 *
 * <pre>
 *   Moteurs : avantGauche, avantDroit, arriereGauche, arriereDroit (mecanum, goBILDA 312 tr/min)
 *             ramasseur (intake), lanceur (goBILDA 6000 tr/min, DcMotorEx)
 *   Servos  : capot (0 = 20°, 1 = 78°), pousseur (au-dessus de 0,5 : pousse une balle dans le lanceur)
 *   IMU     : imu
 * </pre>
 */
public final class Simulateur {
  static final int PORT = 8124;
  /** goBILDA 312 tr/min : 537,7 ticks par tour, roue mecanum de 104 mm. */
  static final double TICKS_PAR_METRE = 537.7 / (Math.PI * 0.104);
  /** Lanceur : 6000 tr/min × 28 ticks = 2800 ticks/s à pleine puissance, soit 11 m/s en sortie. */
  static final double TICKS_PAR_MS_LANCEUR = 2800 / 11.0;

  final HardwareMap carte = new HardwareMap();
  final MoteurSim[] roues = {
    new MoteurSim("avantGauche", true, 2796),
    new MoteurSim("avantDroit", false, 2796),
    new MoteurSim("arriereGauche", true, 2796),
    new MoteurSim("arriereDroit", false, 2796),
  };
  final MoteurSim ramasseur = new MoteurSim("ramasseur", false, 2796);
  final MoteurSim lanceur = new MoteurSim("lanceur", false, 2800);
  final ServoSim capot = new ServoSim("capot");
  final ServoSim pousseur = new ServoSim("pousseur");
  final ImuSim imu = new ImuSim();
  final TelemetrySim telemetrie = new TelemetrySim();
  final Gamepad manette1 = new Gamepad();
  final Gamepad manette2 = new Gamepad();

  final Map<String, Class<? extends OpMode>> opmodes = new LinkedHashMap<>();
  final Map<String, String> types = new LinkedHashMap<>();

  private OpMode courant;
  private String nomCourant = "";
  private Thread fil;
  private volatile String etat = "ARRET";
  private volatile String erreur = "";
  private final String aDemarrer;
  private long demarrageAuto = -1;

  Simulateur(String aDemarrer) throws Exception {
    this.aDemarrer = aDemarrer;
    for (MoteurSim m : roues) carte.put(m.nom, m);
    carte.put("ramasseur", ramasseur);
    carte.put("lanceur", lanceur);
    carte.put("capot", capot);
    carte.put("pousseur", pousseur);
    carte.put("imu", imu);
    carte.put("CAM", new WebcamSim("CAM"));   // la webcam, nommée comme sur DeDe
    // Les noms de la configuration « 24698 2026-2027 » de DeDe, pour faire rouler ses programmes
    // (Blocks → Download Java) sans les renommer. Mêmes moteurs que ci-dessus ; SERVO1 ne bouge rien.
    String[] nomsDeDe = {"FRONT LEFT", "FRONT RIGHT", "BACK LEFT", "BACK RIGHT"};
    for (int k = 0; k < 4; k++) carte.put(nomsDeDe[k], roues[k]);
    carte.put("SERVO1", new ServoSim("SERVO1"));
    chercherOpModes();
  }

  public static void main(String[] args) throws Exception {
    String aDemarrer = null;
    for (int i = 0; i < args.length - 1; i++) if (args[i].equals("--demarrer")) aDemarrer = args[i + 1];
    Simulateur sim = new Simulateur(aDemarrer);
    HttpServer serveur = HttpServer.create(new InetSocketAddress("127.0.0.1", PORT), 0);
    serveur.createContext("/echange", sim::echanger);
    serveur.start();
    System.out.println("Control Hub simulé : http://127.0.0.1:" + PORT + "/echange");
    System.out.println("OpModes trouvés : " + sim.opmodes.keySet());
    System.out.println("Ouvrir la page : http://localhost:8123/labo-vr/ftc/  (Ctrl+C pour arrêter)");
    if (aDemarrer != null) System.out.println("Démarrage automatique : " + aDemarrer);
  }

  // --- Liste des OpModes (comme la liste déroulante du Driver Station) ---------------------------
  @SuppressWarnings("unchecked")
  private void chercherOpModes() throws Exception {
    Path racine = Path.of(Simulateur.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    Path equipe = racine.resolve("org/firstinspires/ftc/teamcode");
    if (!Files.isDirectory(equipe)) return;
    List<Path> fichiers;
    try (Stream<Path> s = Files.walk(equipe)) {
      fichiers = s.filter(p -> p.toString().endsWith(".class") && !p.toString().contains("$")).sorted(Comparator.naturalOrder()).toList();
    }
    for (Path p : fichiers) {
      String nomClasse = racine.relativize(p).toString().replace(java.io.File.separatorChar, '.').replaceAll("\\.class$", "");
      Class<?> c = Class.forName(nomClasse);
      if (!OpMode.class.isAssignableFrom(c) || Modifier.isAbstract(c.getModifiers()) || c.isAnnotationPresent(Disabled.class)) continue;
      TeleOp t = c.getAnnotation(TeleOp.class);
      Autonomous a = c.getAnnotation(Autonomous.class);
      if (t == null && a == null) continue;
      String nom = t != null ? t.name() : a.name();
      if (nom.isEmpty()) nom = c.getSimpleName();
      opmodes.put(nom, (Class<? extends OpMode>) c);
      types.put(nom, t != null ? "TeleOp" : "Autonomous");
    }
  }

  // --- INIT, START, STOP (les boutons du Driver Station) ----------------------------------------
  private synchronized void init(String nom) {
    arreter();
    Class<? extends OpMode> c = opmodes.get(nom);
    if (c == null) {
      erreur = "OpMode inconnu : " + nom;
      return;
    }
    try {
      for (MoteurSim m : roues) m.remettreAZero();
      ramasseur.remettreAZero();
      lanceur.remettreAZero();
      telemetrie.effacerTout();
      OpMode op = c.getDeclaredConstructor().newInstance();
      op.hardwareMap = carte;
      op.gamepad1 = manette1;
      op.gamepad2 = manette2;
      op.telemetry = telemetrie;
      courant = op;
      nomCourant = nom;
      erreur = "";
      etat = "INIT";
      fil = new Thread(() -> executer(op), "OpMode " + nom);
      fil.setDaemon(true);
      fil.start();
      System.out.println("INIT  " + nom);
    } catch (ReflectiveOperationException e) {
      erreur = e.toString();
    }
  }

  private void executer(OpMode op) {
    try {
      if (op instanceof LinearOpMode lin) {
        lin.runOpMode();
      } else {
        op.init();
        telemetrie.update();
        while (!PiloteOpMode.demarre(op) && !PiloteOpMode.arretDemande(op)) {
          op.init_loop();
          telemetrie.update();
          Thread.sleep(20);
        }
        if (!PiloteOpMode.arretDemande(op)) {
          op.start();
          while (!PiloteOpMode.arretDemande(op)) {
            PiloteOpMode.majTemps(op);
            op.loop();
            telemetrie.update();
            Thread.sleep(20);
          }
        }
        op.stop();
      }
    } catch (InterruptedException e) {
      // arrêt demandé
    } catch (Throwable e) {
      erreur = e.toString();
      System.out.println("Erreur dans l'OpMode :");
      e.printStackTrace(System.out);
    } finally {
      synchronized (this) {
        if (courant == op) {
          etat = "ARRET";
          toutCouper();
          System.out.println("FIN   " + nomCourant);
        }
      }
    }
  }

  private synchronized void start() {
    if (courant != null && etat.equals("INIT")) {
      PiloteOpMode.demarrer(courant);
      etat = "EN_COURS";
      System.out.println("START " + nomCourant);
    }
  }

  private synchronized void arreter() {
    if (courant == null) return;
    OpMode op = courant;
    PiloteOpMode.arreter(op);
    Thread f = fil;
    courant = null;
    etat = "ARRET";
    toutCouper();
    if (f != null) {
      try {
        f.join(500);
      } catch (InterruptedException ignore) {
        Thread.currentThread().interrupt();
      }
      if (f.isAlive()) f.interrupt(); // un OpMode qui ne regarde pas opModeIsActive()
    }
    System.out.println("STOP  " + nomCourant);
  }

  private void toutCouper() {
    for (MoteurSim m : roues) m.setPower(0);
    ramasseur.setPower(0);
    lanceur.setPower(0);
  }

  // --- Échange avec la page (lignes « clé=valeur ») -------------------------------------------
  private void echanger(HttpExchange ex) throws IOException {
    String corps = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    StringBuilder rep = new StringBuilder();
    try {
      for (String ligne : corps.split("\n")) {
        int i = ligne.indexOf('=');
        if (i > 0) lire(ligne.substring(0, i), ligne.substring(i + 1));
      }
      demarrerSiDemande();
      repondre(rep);
    } catch (RuntimeException e) {
      rep.append("erreur=").append(e).append('\n');
    }
    byte[] b = rep.toString().getBytes(StandardCharsets.UTF_8);
    ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
    ex.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
    ex.sendResponseHeaders(200, b.length);
    try (OutputStream o = ex.getResponseBody()) {
      o.write(b);
    }
  }

  private void lire(String cle, String valeur) {
    switch (cle) {
      case "roues" -> {
        String[] d = valeur.split(",");
        for (int k = 0; k < 4; k++) roues[k].mesurer(Double.parseDouble(d[k]) * TICKS_PAR_METRE, Double.parseDouble(d[k + 4]) * TICKS_PAR_METRE);
      }
      case "lacet" -> imu.mesurer(Double.parseDouble(valeur));
      case "vision" -> VisionSim.lire(valeur);
      case "lanceur" -> lanceur.mesurer(0, Double.parseDouble(valeur) * TICKS_PAR_MS_LANCEUR);
      case "cmd" -> {
        if (valeur.startsWith("init:")) init(valeur.substring(5));
        else if (valeur.equals("start")) start();
        else if (valeur.equals("stop")) arreter();
      }
      default -> {
        if (cle.startsWith("gp1.")) manette(manette1, cle.substring(4), valeur);
        if (cle.startsWith("gp2.")) manette(manette2, cle.substring(4), valeur);
      }
    }
  }

  private static void manette(Gamepad g, String champ, String valeur) {
    try {
      Field f = Gamepad.class.getField(champ);
      if (f.getType() == float.class) f.setFloat(g, Float.parseFloat(valeur));
      else f.setBoolean(g, valeur.equals("1"));
    } catch (ReflectiveOperationException ignore) {
      // champ inconnu : ignoré
    }
  }

  /** --demarrer "Nom" : INIT dès que la page est là, puis START une seconde plus tard. */
  private void demarrerSiDemande() {
    if (aDemarrer == null) return;
    long t = System.currentTimeMillis();
    if (demarrageAuto < 0) {
      demarrageAuto = t;
      init(aDemarrer);
    } else if (demarrageAuto > 0 && t - demarrageAuto > 1000) {
      demarrageAuto = 0;
      start();
    }
  }

  private void repondre(StringBuilder r) {
    r.append("etat=").append(etat).append('\n');
    r.append("opmode=").append(nomCourant).append('\n');
    List<String> liste = new ArrayList<>();
    opmodes.keySet().forEach(n -> liste.add(types.get(n) + "|" + n));
    r.append("opmodes=").append(String.join(";", liste)).append('\n');
    for (MoteurSim m : roues) r.append("p.").append(m.nom).append('=').append(fmt(m.puissancePhysique())).append('\n');
    r.append("p.ramasseur=").append(fmt(ramasseur.puissancePhysique())).append('\n');
    r.append("p.lanceur=").append(fmt(lanceur.puissancePhysique())).append('\n');
    r.append("s.capot=").append(fmt(capot.positionPhysique())).append('\n');
    r.append("s.pousseur=").append(fmt(pousseur.positionPhysique())).append('\n');
    if (!erreur.isEmpty()) r.append("erreur=").append(erreur.replace('\n', ' ')).append('\n');
    for (String l : telemetrie.lignes()) r.append("tel=").append(l.replace('\n', ' ')).append('\n');
  }

  private static String fmt(double v) {
    return String.format(java.util.Locale.ROOT, "%.4f", v);
  }
}
