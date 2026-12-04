---
title: Le code des robots
parent: Notions de base
nav_order: 0
---

# Le code des robots : FTC et FRC, ce qui se ressemble

**À lire en premier si on code.** Nos robots se programment tous en **Java** (ou en Blocks pour FTC). La langue est la même ; ce qui change, c'est la **bibliothèque** fournie par chaque compétition.

| | **FTC (REV)** : DeDe | **FRC aujourd'hui** : Lulu | **FRC bientôt** : SystemCore de Limelight |
|---|---|---|---|
| Contrôleur | Control Hub (Android) | roboRIO | SystemCore de Limelight |
| Bibliothèque | **FTC SDK** (12.0 sur DeDe) | **WPILib 2026** | **WPILib 2027** |
| Langages | **Blocks**, Java | Java (aussi C++, Python) | Java (aussi C++, Python) |
| Où on écrit | Dans le navigateur (console du robot) : Blocks ou OnBot Java. Ou Android Studio | VS Code de WPILib, sur l'ordinateur | VS Code de WPILib 2027 |
| Comment on l'envoie | **Build** dans la console, ou Android Studio | **Deploy** dans VS Code (Gradle) | Deploy, comme aujourd'hui (à confirmer) |
| Un programme = | Un **OpMode** (on en a plusieurs, on choisit sur le Driver Hub) | **Un seul programme**, avec des modes : autonome, téléop, test | Un seul programme (`TimedRobot`, modes autonome, téléop, *utility*), **ou des OpModes** (`@Teleop`) comme en FTC |
| La boucle | On l'écrit soi-même : `while (opModeIsActive())` | WPILib l'appelle pour nous toutes les 20 ms : `teleopPeriodic()` | Pareil : `teleopPeriodic()`, ou `periodic()` dans un OpMode |
| Trouver un moteur | Par son **nom** dans la configuration : `hardwareMap.get(DcMotor.class, "avantGauche")` | Par son **numéro CAN** : `new SparkMax(3, MotorType.kBrushless)` | Pareil |
| Donner une puissance | `moteur.setPower(0.3)` (de −1 à 1) | `moteur.set(0.3)` (de −1 à 1) | `moteur.setThrottle(0.3)` (de −1 à 1) |
| La manette | `gamepad1.left_stick_y` | `new Joystick(0).getRawAxis(1)` | `new Gamepad(0).getLeftY()` |
| Afficher une valeur | `telemetry.addData("x", x)` → Driver Hub | `SmartDashboard.putNumber("x", x)` → Driver Station, Elastic | À confirmer |
| Les `import` commencent par | `com.qualcomm.robotcore…` | `edu.wpi.first…` | `org.wpilib…` |
| **Exemple minimal** | [Blocks](#ftc-en-blocks-dede), [Java](#ftc-en-java-dede) | [Java](#frc-en-java-roborio-wpilib-2026) | [Java](#frc-avec-le-systemcore-wpilib-2027) |

Avant d'écrire sa première boucle : [Erreurs classiques](erreurs-classiques.md) (`sleep`, deux sticks pour un moteur…).

{: .astuce }
Ce qui se transfère d'un robot à l'autre : la **boucle** (lire, calculer, commander), les **calculs** (modes de conduite, mecanum, swerve), le **bridage** de la puissance. Ce qui change : le nom des classes. Voir [La boucle du robot](boucle-robot.md) et [Châssis et modes de conduite](modes-de-conduite.md).

## L'exemple minimal : le stick gauche sur un moteur

Le plus petit programme utile : **le stick gauche (haut / bas) donne la puissance d'un moteur**, bridée à 30 %. Les fichiers sont **complets**, avec les `import` : on peut les copier tels quels.

En une ligne, la seule qui compte vraiment :

| | La ligne qui fait tourner le moteur |
|---|---|
| FTC (Java) | `moteur.setPower(-gamepad1.left_stick_y * 0.3);` |
| FTC (Blocks) | `set moteur.Power to ( − gamepad1.LeftStickY ) × 0.3` |
| roboRIO, WPILib 2026 | `moteur.set(-manette.getRawAxis(1) * 0.3);` |
| SystemCore, WPILib 2027 | `moteur.setThrottle(-manette.getLeftY() * 0.3);` |

Le `-` est là partout : **stick vers le haut = valeur négative**. Le `* 0.3` est le bridage des essais.

{: .attention }
Aucun de ces programmes ne fait bouger le robot tout seul : c'est un humain qui fait START (FTC) ou Enable (FRC), **robot sur cales**.

### FTC en Java (DeDe)

Fichier `EssaiUnMoteur.java`, dans OnBot Java. Dans la configuration du robot, le moteur s'appelle `moteur`.

```java
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name = "Essai un moteur")
public class EssaiUnMoteur extends LinearOpMode {
  @Override
  public void runOpMode() {
    DcMotor moteur = hardwareMap.get(DcMotor.class, "moteur");  // nom dans la configuration
    waitForStart();                                              // on attend START
    while (opModeIsActive()) {                                   // la boucle, écrite par nous
      moteur.setPower(-gamepad1.left_stick_y * 0.3);
    }
  }
}
```

### FTC en Blocks (DeDe)

Nouveau programme Blocks, puis ces blocs (le moteur s'appelle `moteur` dans la configuration) :

```text
runOpMode
  call waitForStart
  repeat while  call opModeIsActive
    set moteur.Power to  ( − gamepad1.LeftStickY ) × 0.3
```

- `set moteur.Power` : dans **Actuators → DcMotor**.
- `gamepad1.LeftStickY` : dans **Gamepad**.
- Le `−` et le `×` : dans **Math**.

Les noms sont **ceux du Java** : passer de Blocks à Java, c'est surtout apprendre à taper ce qu'on glissait. Le format des fichiers Blocks : [tutoriel FTC 3](../tutoriels/ftc-3-fichiers-blocks.md).

### FRC en Java (roboRIO, WPILib 2026)

Fichier `Robot.java` d'un projet WPILib (modèle « Timed Robot »), avec REVLib installée. Un SPARK MAX au numéro CAN 1, une manette F310 en mode D sur le port 0.

```java
package frc.robot;

import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import edu.wpi.first.wpilibj.Joystick;
import edu.wpi.first.wpilibj.TimedRobot;

public class Robot extends TimedRobot {
  private final SparkMax moteur = new SparkMax(1, MotorType.kBrushless);  // numéro CAN 1
  private final Joystick manette = new Joystick(0);                        // port 0 du Driver Station

  @Override
  public void teleopPeriodic() {                    // WPILib l'appelle toutes les 20 ms
    moteur.set(-manette.getRawAxis(1) * 0.3);       // axe 1 = stick gauche, haut / bas
  }
}
```

Pas de `while` : c'est WPILib qui fait la boucle.

### FRC avec le SystemCore (WPILib 2027)

{: .note }
Écrit d'après les exemples officiels de **WPILib 2027 alpha 8** (octobre 2026), **pas encore essayé** chez nous : des noms peuvent encore changer avant la saison.

Même idée qu'en 2026, avec trois changements : les `import` commencent par `org.wpilib`, la manette est un `Gamepad` (avec `getLeftY()`), et la puissance se donne avec `setThrottle`. L'exemple utilise un moteur sur un port PWM (classe fournie par WPILib) ; pour un SPARK sur CAN, la classe viendra de REVLib 2027.

```java
package frc.robot;

import org.wpilib.driverstation.Gamepad;
import org.wpilib.drivers.motor.PWMSparkMax;
import org.wpilib.framework.TimedRobot;

public class Robot extends TimedRobot {
  private final PWMSparkMax moteur = new PWMSparkMax(0);   // port PWM 0
  private final Gamepad manette = new Gamepad(0);          // port 0 du Driver Station

  @Override
  public void teleopPeriodic() {                           // toutes les 20 ms
    moteur.setThrottle(-manette.getLeftY() * 0.3);
  }
}
```

**Nouveau en 2027 : des OpModes, comme en FTC.** WPILib 2027 propose aussi un modèle « OpMode » : le robot hérite de `OpModeRobot`, et chaque programme est une classe marquée `@Teleop` ou `@Autonomous`, qu'on choisit dans le Driver Station. Sa méthode `periodic()` est appelée à chaque tour, comme `teleopPeriodic()`. Les codeurs FTC s'y retrouveront. Modèle officiel : [templates/opmode](https://github.com/wpilibsuite/allwpilib/tree/main/wpilibjExamples/src/main/java/org/wpilib/templates/opmode).

## Et les gros programmes ?

- **FRC** : on range le code en **sous-systèmes** et **commandes** (style « command-based »). Lulu est écrit comme ça.
- **FTC** : un OpMode par usage (téléop, autonome, diagnostic). On peut partager le code en mettant les calculs dans une classe à part, comme [`ModesConduite.java`](https://github.com/jorisdeguet/meKano3533/blob/main/labo-vr/ftc/code-sim/src/org/firstinspires/ftc/teamcode/ModesConduite.java).

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| FTC : `hardwareMap` ne trouve pas le moteur | Le nom ne correspond pas à la configuration **active** (majuscules comprises) | Comparer avec Configure Robot sur le Driver Hub |
| FRC : le moteur ne répond pas | Mauvais numéro CAN | Le lire dans REV Hardware Client (SPARK) |
| Stick vers le haut, le moteur recule | Le stick vers le haut donne une valeur **négative** | Mettre un `-` devant, comme dans les exemples |
| Exemple FRC copié sur FTC (ou l'inverse) : erreurs partout | Les deux bibliothèques n'ont pas les mêmes classes | Garder l'idée, changer les noms (tableau ci-dessus) |
| FTC : le programme n'est pas dans la liste du Driver Hub | `@TeleOp` oublié, ou la compilation a échoué | Regarder le résultat de **Build** dans la console |

</details>
