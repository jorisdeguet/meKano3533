---
title: Erreurs classiques
parent: Notions de base
nav_order: 1.5
---

# Erreurs classiques dans la boucle du robot

Des erreurs que **tout le monde** fait au début. Chacune est montrée avec le code ❌ qui pose problème, ce qu'on voit sur le robot, et le code ✅ qui marche. Les exemples sont en Java FTC ; l'idée est la même en Blocks et en FRC. À lire après [La boucle du robot](boucle-robot.md).

## La règle d'or

{: .astuce }
**À chaque tour de boucle, chaque moteur et chaque servo reçoit UNE seule valeur.** On la calcule d'abord (en combinant les sticks, les boutons, les capteurs), puis on l'envoie **une seule fois**, à **un seul endroit** du code, à la fin du tour.

Le gabarit qui évite presque toutes les erreurs de cette page :

```java
while (opModeIsActive()) {
  // ① LIRE : tout ce dont on a besoin, une fois
  double avance = -gamepad1.left_stick_y;
  double tourne = gamepad1.right_stick_x;
  boolean pince = gamepad1.a;

  // ② CALCULER : une valeur par actionneur, dans des variables
  double gauche = limiter(avance + tourne, 0.3);
  double droite = limiter(avance - tourne, 0.3);
  double positionPince = pince ? 0.8 : 0.2;

  // ③ COMMANDER : chaque actionneur une fois, à la fin, à CHAQUE tour
  moteurGauche.setPower(gauche);
  moteurDroit.setPower(droite);
  servoPince.setPosition(positionPince);
  telemetry.addData("Gauche / droite", "%.2f / %.2f", gauche, droite);
  telemetry.update();
}
```

Avec, en bas de la classe :

```java
static double limiter(double v, double max) {   // bride entre -max et +max
  return Math.max(-max, Math.min(max, v));
}
```

---

## 1. Un `sleep` dans la boucle

❌ **Le code**

```java
while (opModeIsActive()) {
  moteur.setPower(-gamepad1.left_stick_y * 0.3);
  if (gamepad1.a) {
    servo.setPosition(0.8);
    sleep(1000);                 // « on attend que le servo arrive »
    servo.setPosition(0.2);
  }
}
```

**Ce qu'on voit** : pendant 1 seconde, le robot est **aveugle et sourd**. Le moteur garde sa dernière puissance : si le pilote lâche le stick, le robot continue de rouler. STOP répond en retard.

✅ **La correction** : on ne s'arrête pas, on **note l'heure** et on regarde à chaque tour si le temps est passé.

```java
ElapsedTime minuterie = new ElapsedTime();
boolean pinceOuverte = false;

while (opModeIsActive()) {
  if (gamepad1.a && !pinceOuverte) {   // on ouvre et on lance la minuterie
    pinceOuverte = true;
    minuterie.reset();
  }
  if (pinceOuverte && minuterie.seconds() > 1.0) {
    pinceOuverte = false;              // 1 seconde plus tard, on referme
  }

  moteur.setPower(-gamepad1.left_stick_y * 0.3);   // le stick répond toujours
  servo.setPosition(pinceOuverte ? 0.8 : 0.2);
}
```

En FRC, c'est pareil : pas de `Thread.sleep` dans `teleopPeriodic()`. On utilise un `Timer`, ou une commande `WaitCommand` dans le style « commandes ».

## 2. Deux sticks pour le même moteur

❌ **Le code** : on veut que le bras monte avec le stick droit **ou** les gâchettes.

```java
while (opModeIsActive()) {
  bras.setPower(-gamepad1.right_stick_y * 0.3);
  bras.setPower((gamepad1.right_trigger - gamepad1.left_trigger) * 0.3);
}
```

**Ce qu'on voit** : le stick droit **ne fait rien**. Le moteur ne garde que la **dernière** valeur reçue, donc les gâchettes écrasent toujours le stick (même à 0).

❌ **Pire, avec des `if`** :

```java
if (Math.abs(gamepad1.right_stick_y) > 0.05) bras.setPower(-gamepad1.right_stick_y * 0.3);
if (gamepad1.right_trigger > 0.05)           bras.setPower(gamepad1.right_trigger * 0.3);
```

**Ce qu'on voit** : si les deux sont touchés, le moteur reçoit deux ordres différents dans le même tour : il **hésite et tremble**. Si aucun n'est touché, personne ne l'arrête : il **continue tout seul** (voir l'erreur 3).

✅ **La correction** : décider **une** valeur, puis l'envoyer une fois. Deux façons de décider :

```java
// a) Additionner, puis brider
double p = -gamepad1.right_stick_y + (gamepad1.right_trigger - gamepad1.left_trigger);
bras.setPower(limiter(p, 0.3));

// b) Une priorité claire : les gâchettes gagnent si on les touche
double p;
if (gamepad1.right_trigger > 0.05 || gamepad1.left_trigger > 0.05) {
  p = gamepad1.right_trigger - gamepad1.left_trigger;
} else {
  p = -gamepad1.right_stick_y;
}
bras.setPower(limiter(p, 0.3));
```

Même chose avec **deux pilotes** (`gamepad1` et `gamepad2`) qui commandent le même moteur : il faut choisir qui a la priorité, ou additionner.

## 3. Le moteur commandé seulement dans un `if`

❌ **Le code**

```java
while (opModeIsActive()) {
  if (gamepad1.right_bumper) {
    lanceur.setPower(0.3);
  }
}
```

**Ce qu'on voit** : on appuie, le lanceur part… et ne **s'arrête jamais**. Un moteur garde la dernière valeur reçue tant qu'on ne lui en donne pas une autre.

✅ **La correction** : une valeur **à chaque tour**, même quand c'est 0.

```java
lanceur.setPower(gamepad1.right_bumper ? 0.3 : 0.0);
```

## 4. Une boucle cachée dans la boucle

❌ **Le code**

```java
while (opModeIsActive()) {
  while (gamepad1.b) {           // « tant qu'on appuie, on tourne la tourelle »
    tourelle.setPower(0.3);
  }
  tourelle.setPower(0);
  roues.setPower(-gamepad1.left_stick_y * 0.3);
}
```

**Ce qu'on voit** : tant que B est enfoncé, **plus rien d'autre ne marche** : les roues gardent leur ancienne puissance, la télémétrie se fige, et STOP peut donner « stuck in stop ».

✅ **La correction** : un `if`, pas un `while`. La grande boucle repasse de toute façon 50 fois par seconde.

```java
tourelle.setPower(gamepad1.b ? 0.3 : 0.0);
roues.setPower(-gamepad1.left_stick_y * 0.3);
```

## 5. Un bouton qui « clignote » (changer de mode)

❌ **Le code** : la croix droite doit passer au mode de conduite suivant.

```java
if (gamepad1.dpad_right) {
  mode = mode + 1;
}
```

**Ce qu'on voit** : un appui dure environ 0,2 seconde, soit **une dizaine de tours** de boucle : le mode saute de 10 cases, on ne sait jamais où on tombe.

✅ **La correction** : réagir seulement au moment où le bouton **vient d'être enfoncé** (il ne l'était pas au tour d'avant).

```java
boolean droitAvant = false;          // avant la boucle

while (opModeIsActive()) {
  boolean droit = gamepad1.dpad_right;
  if (droit && !droitAvant) {        // « front montant » : vient d'être enfoncé
    mode = (mode + 1) % 5;
  }
  droitAvant = droit;                // on se souvient pour le tour suivant
  // …
}
```

C'est ce que fait [`TeleOpModesConduite.java`](https://github.com/jorisdeguet/meKano3533/blob/main/labo-vr/ftc/code-sim/src/org/firstinspires/ftc/teamcode/TeleOpModesConduite.java). En FRC, `getRawButtonPressed(n)` le fait pour nous.

## 6. Additionner sans limiter

❌ **Le code**

```java
gauche.setPower(avance + tourne);
droite.setPower(avance - tourne);
```

**Ce qu'on voit** : stick à fond en avant **et** à fond sur le côté : `avance + tourne = 2`. Le moteur coupe à 1, l'autre côté est à 0 : le robot tourne **moins** que prévu et la trajectoire est fausse. Et on n'est plus bridé à 30 %.

✅ **La correction** : diviser par la plus grande valeur si elle dépasse 1 (on garde les proportions), **puis** brider.

```java
double g = avance + tourne, d = avance - tourne;
double max = Math.max(1.0, Math.max(Math.abs(g), Math.abs(d)));
gauche.setPower(g / max * 0.3);
droite.setPower(d / max * 0.3);
```

## 7. FRC : deux commandes pour le même sous-système

❌ **Le code** (style « commandes ») : une commande de conduite par défaut, et un bouton qui lance un alignement sur la Limelight. Les deux appellent `drive.arcade(…)`, mais l'alignement **n'a pas déclaré** qu'il utilise le châssis.

```java
public AlignerSurTag(Drive drive, Limelight ll) {
  this.drive = drive; this.ll = ll;
  // addRequirements(drive);  ← oublié
}
```

**Ce qu'on voit** : pendant l'alignement, le robot **tremble** : à chaque tour, la conduite au stick et l'alignement envoient chacun leur valeur aux mêmes moteurs. C'est l'erreur 2, cachée dans deux fichiers.

✅ **La correction** : `addRequirements(drive);`. Le CommandScheduler garantit alors **une seule commande par sous-système** : la conduite par défaut est mise en pause pendant l'alignement.

## En Blocks

Les mêmes erreurs se voient **à l'œil** dans l'éditeur Blocks :
- deux blocs `set … Power` pour le **même** moteur dans `repeat while opModeIsActive` → erreur 2 ;
- un bloc `sleep` dans la boucle → erreur 1 ;
- un bloc `repeat while` dans un autre `repeat while` → erreur 4 ;
- un `set … Power` seul dans un `if` sans `else` → erreur 3.

<details markdown="block">
<summary>😕 Ça marche pas ? (symptôme → erreur)</summary>

| Ce que je vois | Erreur probable | Quoi faire |
|---|---|---|
| Le robot ne répond plus pendant un moment | 1. `sleep` dans la boucle, ou 4. boucle cachée | Minuterie (`ElapsedTime`) ; `if` au lieu de `while` |
| Un stick ou un bouton ne fait rien | 2. Une autre ligne écrase la valeur plus bas | Chercher **tous** les `setPower` de ce moteur : il n'en faut qu'un |
| Le moteur tremble, hésite | 2. ou 7. Deux valeurs différentes dans le même tour | Combiner en une valeur ; FRC : `addRequirements` |
| Le moteur ne s'arrête pas quand on lâche | 3. Commandé seulement dans un `if` | Donner une valeur à chaque tour, même 0 |
| Le mode saute plusieurs crans | 5. On lit « enfoncé » au lieu de « vient d'être enfoncé » | Garder l'état du tour d'avant |
| Le robot tourne mal à pleine vitesse | 6. Valeurs au-dessus de 1 | Normaliser puis brider |
| « stuck in stop » | 4. Boucle sans `opModeIsActive()` | Pas de `while` dans la boucle |

</details>
