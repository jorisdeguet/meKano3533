---
title: La boucle du robot
parent: Notions de base
nav_order: 1
---

# La boucle du robot : lire, calculer, commander

Un programme de robot n'est pas une recette qu'on exécute une fois. C'est **une boucle** qui tourne sans arrêt, environ **50 fois par seconde**, tant que le robot est actif. À chaque tour, il fait trois choses, toujours dans le même ordre.

```mermaid
flowchart LR
  L["① LIRE (capteurs)<br/>manette, encodeurs, IMU,<br/>caméra (AprilTags), fins de course"]
  C["② CALCULER (décider)<br/>mode de conduite, mecanum,<br/>viser le tag, limiter à 30 %"]
  M["③ COMMANDER (actionneurs)<br/>puissance des moteurs,<br/>position des servos, télémétrie"]
  L --> C --> M
  M -- "le robot a bougé : on recommence<br/>≈ 50 fois par seconde (20 ms)" --> L
```

Rien dans la boucle ne doit attendre longtemps : pas de long `sleep`, pas de boucle cachée.

| Étape | Question | Exemples | En FTC (Java) |
|---|---|---|---|
| **① Lire** | Qu'est-ce que le robot sait, **maintenant** ? | Sticks et boutons de la manette, encodeurs des roues, angle de l'IMU, tags vus par la caméra, fins de course | `gamepad1.left_stick_y`, `imu.getRobotYawPitchRollAngles()`, `aprilTag.getDetections()` |
| **② Calculer** | Qu'est-ce qu'il doit faire ? | Mélanger les sticks pour une roue mecanum, viser un tag, limiter la puissance à 30 % | Des calculs ordinaires : `+`, `*`, `if`, `Math.max`… |
| **③ Commander** | On l'envoie aux actionneurs | Puissance de chaque moteur, position d'un servo, et la télémétrie pour le Driver Hub | `moteur.setPower(p)`, `servo.setPosition(x)`, `telemetry.update()` |

Puis le tour recommence : les moteurs ont fait bouger le robot un tout petit peu, les capteurs le voient, on recalcule. C'est comme ça qu'un robot « réagit » : il ne prévoit pas tout d'avance, il **corrige 50 fois par seconde**.

## Un exemple FTC, ligne par ligne

```java
waitForStart();                                   // on attend START

while (opModeIsActive()) {                        // la boucle : tant que l'OpMode tourne
  // ① LIRE
  double avance = -gamepad1.left_stick_y;         // stick vers le haut = négatif, on inverse
  double tourne = gamepad1.right_stick_x;

  // ② CALCULER
  double gauche = avance + tourne;
  double droite = avance - tourne;
  gauche = Math.max(-0.3, Math.min(0.3, gauche)); // bridé à 30 % pour les essais
  droite = Math.max(-0.3, Math.min(0.3, droite));

  // ③ COMMANDER
  moteurGauche.setPower(gauche);
  moteurDroit.setPower(droite);
  telemetry.addData("Gauche / droite", "%.2f / %.2f", gauche, droite);
  telemetry.update();
}                                                 // … et on recommence
```

En **Blocks**, c'est le bloc `repeat while opModeIsActive` : tout ce qui est dedans est un tour de boucle.

Avant la boucle, on fait ce qui ne se fait **qu'une fois** : trouver les moteurs dans la configuration, régler leur sens, ouvrir la caméra.

## En FRC (WPILib)

C'est la même idée, mais WPILib tient la boucle pour nous. `TimedRobot` appelle nos méthodes **toutes les 20 ms** :

| Méthode | Quand |
|---|---|
| `robotInit()` | Une fois, au démarrage (ce qui se fait une seule fois) |
| `teleopPeriodic()` | Toutes les 20 ms en téléopéré : lire, calculer, commander |
| `autonomousPeriodic()` | Toutes les 20 ms en autonome |
| `robotPeriodic()` | Toutes les 20 ms, quel que soit le mode (télémétrie, odométrie) |

Avec le style « commandes » (command-based), le **CommandScheduler** fait tourner chaque sous-système et chaque commande une fois par tour, dans `robotPeriodic()`.

## Pourquoi c'est important

Chaque point ci-dessous a un exemple de code, faux puis corrigé, dans [Erreurs classiques](erreurs-classiques.md).


- **Le robot réagit vite** seulement si chaque tour est court. 50 tours par seconde, c'est 20 ms par tour.
- **On n'attend jamais dans la boucle.** Un `sleep(1000)` dans la boucle, c'est un robot aveugle et sourd pendant une seconde : il ne lit plus la manette et ne peut pas s'arrêter.
- **Une seule boucle.** Une deuxième boucle `while` cachée dans la première bloque tout le reste (et, en FTC, le bouton STOP).
- **Les capteurs ne disent que le présent.** Pour savoir si on avance, on compare la mesure d'**avant** à celle de **maintenant** : on garde la valeur précédente dans une variable.

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Le robot réagit en retard, par à-coups | Un `sleep` ou un calcul long dans la boucle | Enlever les `sleep` longs ; mesurer le temps d'un tour (`getRuntime()` avant et après) |
| STOP ne répond plus, ou « stuck in stop » | Une boucle `while` qui ne vérifie pas `opModeIsActive()` | Chaque boucle doit vérifier `opModeIsActive()` |
| La télémétrie ne change pas | `telemetry.update()` oublié | L'appeler une fois par tour, à la fin |
| Le moteur continue après avoir lâché le stick | On ne commande le moteur que dans un `if` | Commander **à chaque tour**, même 0 |
| FRC : « Loop time of 0.02s overrun » | `teleopPeriodic()` prend plus de 20 ms | Chercher ce qui attend : `Thread.sleep`, fichier, réseau |
| Le robot tremble ou oscille autour d'une cible | La correction est trop forte à chaque tour | Réduire le gain (le nombre qui multiplie l'erreur) |

</details>

Pour essayer sans robot : le [terrain FTC simulé](../simulateurs/index.md) fait tourner de vrais OpModes Java, avec la même boucle.
