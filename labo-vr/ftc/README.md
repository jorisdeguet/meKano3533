---
title: "Terrain FTC et code Java simulé"
parent: "Simulateurs 3D et VR"
nav_order: 2
---
# Labo VR : terrain FTC (BIOBUZZ 2026-27) et code Java du Control Hub

_En ligne : <https://jorisdeguet.github.io/meKano3533/labo-vr/ftc/>. À part du terrain FRC : le terrain FTC fait 3,66 m de côté (16,5 m en FRC), et le robot tourne sur un **REV Control Hub** avec le SDK FTC (pas WPILib). Ce fichier n'est pas publié._

| Fichier | Rôle |
|---|---|
| `index.html` | Le terrain : ruches, fleurs, POLLEN et NECTAR, robot mecanum avec lanceur, chronomètre et points. Casque (WebXR) ou ordinateur |
| `code-sim/` | Un Control Hub simulé : fait tourner de vrais OpModes Java sur l'ordinateur et pilote le robot de la page |
| `../humains.js` | Les 3 humains de 1,70 m (pilote et entraîneur rouges, pilote bleu), commun avec le terrain FRC |

`index.html` vient de `~/develop/quest-vr/biobuzz.html`, rapatrié ici le 2026-11-28 : **la version de référence est maintenant celle de ce dépôt**. On ne modifie plus l'ancien dossier. Les valeurs que FIRST n'a pas publiées sont marquées `[GUESS]` dans le fichier.

## 1. Ouvrir le terrain

Même serveur que le terrain FRC, à la racine du dépôt :

```bash
python3 -m http.server 8123 --bind 127.0.0.1
```

Puis ouvrir <http://localhost:8123/labo-vr/ftc/>. L'aide de la page (en anglais, comme l'original) donne les touches. En plus : **M** montre ou cache les humains.

### Le lanceur de la page (simplifié le 2026-12-05)

Le lanceur du vrai robot sera simple : **capot fixe à 64° et volant à 5,15 m/s**. La page fait pareil : plus de touches pour le capot ni pour la vitesse. On marque en se plaçant à la bonne distance de la ruche rouge, face à elle (entre 1,18 et 1,43 m de la bouche, côté public).

| Action | Clavier | Manette (Xbox / PS5) |
|---|---|---|
| Tirer | Espace | RT / R2 |
| Aide à la visée (maintenir) | F | LT / L2 |
| Ramasser | Shift | RB / R1 |
| Poser | P | A / ✕ |

L'**aide à la visée** tourne le robot vers la bouche de la ruche rouge. Le tableau affiche `HIVE 1.30 m ✓` quand la distance est bonne et le robot bien tourné, sinon « too close » ou « too far ». Ce n'est qu'une brique : sur le vrai robot, ce sera aux jeunes de la coder, par exemple avec le cap d'un AprilTag (section 5).

Ces touches ne servent que si aucun OpMode Java ne tourne. Pendant un OpMode, c'est le code qui pilote.

## 2. Faire rouler du code Java (Control Hub simulé)

Il faut Java 17 ou plus. Sur Windows, celui de WPILib convient (`C:\Users\Public\wpilib\2026\jdk\bin` dans le `PATH`). Rien à télécharger.

```bash
cd labo-vr/ftc/code-sim
./lancer.sh
```

Sur Windows : `lancer.bat`. Dans la page, le panneau **Control Hub simulé** (en haut à droite) passe à « Branché ». On y choisit l'OpMode, puis **INIT** et **▶ START**, comme sur le Driver Station.

Pour lancer un OpMode sans toucher à la page :

```bash
./lancer.sh --demarrer "Auto : tir dans la ruche"
```

INIT se fait dès que la page se branche, et START une seconde plus tard. **C'est la façon de faire dans le casque**, où le panneau INIT/START n'est pas visible. Sans OpMode lancé, les manettes pilotent la page comme d'habitude (corrigé le 2026-12-03 : avant, le robot ne bougeait plus dès que le hub était branché).

### Comment c'est fait

- `src/org/firstinspires/ftc/teamcode/` : **le code de l'équipe**, écrit exactement comme dans Android Studio (`LinearOpMode`, `hardwareMap.get(...)`, `gamepad1`, `telemetry`). Il se recopie tel quel dans le `TeamCode` du vrai projet FTC. Il faut rester en **Java 8** (pas de `record`, pas de `var`), car le SDK FTC du Control Hub n'accepte que ça.
- `src/com/qualcomm/...` et `src/org/firstinspires/ftc/robotcore/...` : une petite partie du SDK FTC, refaite pour l'ordinateur. Elle contient les moteurs, l'encodeur, `RUN_TO_POSITION`, `DcMotorEx.setVelocity`, les servos, l'IMU, la manette, la télémétrie, `ElapsedTime` et `Range`. Ce qui manque fait une erreur de compilation : c'est voulu.
- `src/labo/` : le simulateur (propre au labo, ne pas recopier). Il échange avec la page environ 60 fois par seconde, en local seulement (`127.0.0.1:8124`).

### Configuration du robot simulé

Ce sont les noms à donner à `hardwareMap.get(...)`. Sur le vrai robot, ce seront ceux de la configuration choisie sur le Driver Station.

| Nom | Type | Rôle |
|---|---|---|
| `avantGauche`, `avantDroit`, `arriereGauche`, `arriereDroit` | `DcMotor` | Roues mecanum (goBILDA 312 tr/min, 537,7 ticks par tour, roues de 104 mm). Les moteurs de gauche sont montés en miroir : il faut les mettre en `REVERSE` |
| `ramasseur` | `DcMotor` | Intake : ramasse quand la puissance dépasse 0,3 |
| `lanceur` | `DcMotorEx` | Roue du lanceur (goBILDA 6000 tr/min) : 2800 ticks/s ≈ 11 m/s en sortie |
| `capot` | `Servo` | Angle de tir : 0 = 20°, 1 = 78° |
| `pousseur` | `Servo` | Passer au-dessus de 0,5 pousse **une** balle dans le lanceur, qu'il soit à la bonne vitesse ou non |
| `imu` | `IMU` | Lacet du robot, positif vers la gauche |

### OpModes d'exemple

- **Téléop mecanum** (`TeleOpMecanum.java`) :
  - stick gauche = avancer et glisser, bumper gauche = rouler lentement ;
  - stick droit = viser : gauche-droite tourne le robot, haut-bas monte ou baisse le capot (25° par seconde) ;
  - bumper droit = ramasser ;
  - X = lanceur en marche ou à l'arrêt (en marche dès START), A / B = vitesse − / +, croix haut / bas = capot de 1° ;
  - gâchette droite = tirer, sans condition (changé le 2026-12-03 pour le casque). La télémétrie affiche « prêt » quand le lanceur est à moins de 2 % de sa vitesse : c'est là que le tir est bon ;
  - Y = conduite relative au terrain (avec l'IMU) ou au robot.
- **Auto : tir dans la ruche** (`AutoTirRuche.java`) : le robot va au point de tir avec les encodeurs (`RUN_TO_POSITION`), puis tire les 4 POLLEN préchargés. Avant chaque tir, il attend que le lanceur ait repris sa vitesse.
- **Téléop : modes de conduite** (`TeleOpModesConduite.java`, calculs dans `ModesConduite.java`) : tank, arcade 1 ou 2 sticks, mecanum relatif au robot ou au terrain ; croix gauche / droite (`[` / `]`) pour changer. Bridé à 30 %. Essayé le 2026-12-03 : en tank, W + K fait tourner à droite ; en mode terrain, le robot tourné de 14° avance droit sur le terrain. Pour le vrai robot : `../../ftc/README.md`.
- `CinematiqueSwerve.java` : les calculs d'une conduite swerve (pas de swerve dans le simulateur).
- `ConfigRobot.java` : les constantes (ticks par mètre, angle et vitesse de tir).

Manette 1 au clavier, quand le code est branché :

| Clavier | Manette |
|---|---|
| W / S, A / D | Stick gauche (haut = négatif, comme une vraie manette) |
| Q / E ou ← / → | Stick droit, gauche-droite |
| Espace | Gâchette droite |
| Maj | Bumper droit |
| Z | Bumper gauche |
| F, R, X, Y | A, B, X, Y |
| I / K | Stick droit, haut-bas (conduite tank) |
| T / G ou ↑ / ↓ | Croix haut / bas |
| [ / ] | Croix gauche / droite |

Une vraie manette USB ou les manettes du Quest marchent aussi. Pour le casque, voir `../README.md`, section 5 ; avec le code Java, ajouter `adb reverse tcp:8124 tcp:8124`. Par le Wi-Fi, `../serve-https.sh` relaie le simulateur Java vers le casque (voir `../../checklist-labo.md`). La page sur GitHub Pages ne peut pas le joindre : il faut l'ouvrir depuis le Mac.

### Testé le 2026-11-28

Le 2026-12-05, la ruche a été tournée pour suivre le manuel (section 4). L'autonome glisse maintenant de 0,85 m vers la droite, sans avancer. Une salve de 4 POLLEN depuis ce point fait encore basculer la ruche rouge (+20 points). Le code Java n'a pas été relancé de bout en bout ce jour-là.

- **Autonome** : le robot s'arrête à 1 cm du point de tir et tire les 4 POLLEN. La ruche rouge bascule (+20 points), et le 4e POLLEN tombe dans la nouvelle cellule du haut.
- **Téléop** : W avance, D glisse à droite, E tourne à droite (l'IMU donne un lacet négatif), X lance le lanceur, qui se stabilise à 5,15 m/s.
- Le code de l'équipe compile aussi en Java 8 (`javac --release 8`).

## 3. Est-ce qu'on arrive à rentrer du POLLEN dans une ruche ?

Oui, mais **la vitesse de sortie doit être précise**. Les essais ont été faits avec le banc d'essai de la page, 2026-11-28.

**Correction du simulateur d'abord.** Au départ, aucun tir n'entrait. La boîte de collision de la ruche avait un « couvercle » juste au-dessus de la bouche, et la balle rebondissait dessus. Au-dessus de la bouche ouverte, la balle tombe maintenant dedans (correction marquée dans `collideHive`).

Tirs vers la ruche rouge, robot face à elle, du côté rouge. Ce tableau date d'avant la ruche tournée selon le manuel (2026-12-05, section 4) : refaire les essais avant de s'y fier. La distance se mesure du lanceur à la bouche de la cellule du haut, qui est à 1,46 m du sol.

| Distance | Combinaisons qui marquent (sur 3 025 essayées) | Exemple de plage qui marche |
|---|---|---|
| 0,4 m | 0 | — (trop près) |
| 0,6 m | 39 | capot 76° : 4,50 à 5,15 m/s |
| 0,8 m | 76 | capot 72° : 4,60 à 5,10 m/s |
| 1,0 m | 110 | capot 66° : 4,75 à 5,20 m/s |
| 1,2 m | 132 | capot 64° : 4,90 à 5,35 m/s |
| 1,4 m | 145 | capot 62° : 5,00 à 5,45 m/s |

À retenir :
- **La vitesse est le réglage critique.** La plage utile ne fait qu'environ ±0,2 m/s, soit ±4 %. Le lanceur perd 15 % de vitesse à chaque tir, donc il faut attendre qu'il remonte avant de tirer de nouveau. C'est ce que font les deux OpModes.
- **La visée est tolérante.** À 1,2 m, le tir entre encore avec 20 cm d'écart sur le côté ou 10° d'erreur de cap.
- **3 POLLEN suffisent pour faire basculer** la ruche rouge au départ : la cellule du haut contient déjà 3 NECTAR, et le seuil est un `[GUESS]` du simulateur. Après la bascule, la cellule ouverte penche de l'autre côté, mais on peut encore marquer du même côté (82 combinaisons au lieu de 132).

Pour refaire les essais, dans la console du navigateur (F12) :

```js
sim.balayage({ x: -1.6, z: 0.24, capots: [40, 78, 2], vitesses: [3, 9, 0.05] })   // liste [capot, vitesse] qui marquent
sim.tirTest({ x: -1.6, z: 0.24, capot: 64, vitesse: 5.15 })                       // 'R', 'B' ou null
sim.salve({ x: -1.6, z: 0.24, capot: 64, vitesse: 5.15, n: 4 })                   // 4 vrais tirs, visibles
sim.boucheRuche(sim.hives[0])                                                     // position de la bouche rouge
```

`x` et `z` sont en mètres, avec le centre du terrain à 0 et le côté rouge vers les `x` négatifs. Depuis le 2026-12-05, la ruche rouge est à `x = −0,32`, `z = 0`, et sa bouche du haut à `z ≈ 0,20`. Le point de tir de l'autonome est `x = −1,60`, `z = 0,24` (le robot contre le mur rouge) : ça marque de 5,05 à 5,30 m/s, et de `z = 0,17` à `0,31`.

⚠️ Tout dépend des valeurs `[GUESS]` du simulateur (forme exacte des cellules, rebonds, seuil de bascule). Les chiffres servent à comparer des réglages entre eux, pas à régler le vrai lanceur.

## 4. AprilTags du terrain (ajoutés le 2026-12-05)

Placés d'après le manuel de jeu BIOBUZZ, section 9.9 (figures 9-15 à 9-17) :

- Famille **36h11**, tags de **3,25 po** (8,26 cm) de côté.
- Un autocollant de 4 tags sur la face avant de chaque cellule de ruche. Les centres sont à ±2,75 et ±6,5 po du milieu, 2,75 po au-dessus de la ligne des deux trous de repère.
- L'autocollant fait face aux tuiles, le bas vers le centre du terrain.

| IDs | Cellule | Au départ |
|---|---|---|
| 30 à 33 | Ruche rouge, côté opposé au public | en bas |
| 34 à 37 | Ruche rouge, côté public | en haut |
| 38 à 41 | Ruche bleue, côté public | en bas |
| 42 à 45 | Ruche bleue, côté opposé au public | en haut |

Les ruches ont aussi été placées comme dans le manuel : à 25,5 po l'une de l'autre (centre à centre), sur une ligne rouge-bleu. Les vrais motifs 36h11 sont dessinés : une caméra simulée pourra les lire.

Pour les voir : <http://localhost:8123/labo-vr/ftc/?vue=3>, ou dans l'encadré « Caméra du robot » (section 5). Dans la console, `sim.tags` donne la position de chaque tag sur le terrain, en mètres.

⚠️ **Limite connue.** Dans le simulateur, les deux cellules d'une ruche sont l'une au-dessus de l'autre sur le même bras. Sur le vrai terrain, elles sont côte à côte sur un bras en V, bouches vers le haut (figures 9-9 et 9-10). Le manuel met l'autocollant sur le fond de la cellule ; dans le sim, ces fonds se font face contre le pivot et seraient invisibles. **En attendant une ruche fidèle, l'autocollant est sur la face plate du bas de la cellule** (`[GUESS]` dans `orientTagStickers`). La paroi est choisie sur la cellule qui part en haut. L'autre cellule a son autocollant au même endroit, donc à l'envers au départ : quand la ruche bascule, elle passe en haut et ses tags se retrouvent en bas, comme ceux de la première. Le terrain est symétrique : la ruche bleue est la rouge tournée d'un demi-tour. Les IDs et l'écart entre les tags restent ceux du manuel.

## 5. Caméra du robot (ajoutée le 2026-12-05)

Un encadré en bas à droite montre ce que voit la webcam du robot. **O** le cache ou le montre.

- **Source** : « simulée » (une C270 posée sur le robot : 640 × 480, 36,3° en hauteur, 10 images par seconde) ou « vraie webcam » (celle de l'ordinateur, pour essayer avec de vrais tags et de vraies balles).
- **Par-dessus l'image** : les AprilTags reconnus (cadre vert et ID, même détecteur que le [testeur de caméra](../../vision/testeur-camera.md)) et les balles trouvées par leur couleur (cercle jaune, rouge ou bleu).
- **Position de la caméra** `[GUESS]` : 8 po devant le centre du robot, 10 po de haut, inclinée de 35° vers le haut (les tags des ruches sont à environ 1,1 m du sol). À remplacer par les mesures de DeDe. Dans la console : `sim.camRobot.etat.montage`, puis `sim.camRobot.placer()`.
- **Pièges visibles exprès** : le panneau BIOBUZZ en nid d'abeille a la couleur du POLLEN et donne de fausses balles jaunes ; un humain bleu peut passer pour une balle bleue (**M** cache les humains).

### Avec le code Java

Les tags vus par l'encadré partent au Control Hub simulé. Le code Java les lit avec la même API que sur le vrai robot : `VisionPortal`, `AprilTagProcessor`, `AprilTagLibrary`, `AprilTagGameDatabase` (tags BIOBUZZ 30 à 45, 3,25 po), et une webcam nommée `CAM` dans la configuration, comme sur DeDe. C'est une version réduite du SDK, dans `code-sim/src/org/firstinspires/ftc/vision/`.

Pour essayer le programme de diagnostic de DeDe sans le recopier :

```bash
./labo-vr/ftc/code-sim/lancer.sh --code ftc/teamcode/DiagnosticCameras.java --demarrer "Diagnostic caméras et AprilTags"
```

(depuis la racine du dépôt ; `--code` accepte aussi un dossier). Essayé le 2026-12-05 : les tags 34 à 37 sont listés en télémétrie, mais à **276 cm au lieu de 138 cm**. Le programme suppose des tags de 16,51 cm, alors que ceux de BIOBUZZ font 8,26 cm. C'est la même erreur que sur le vrai robot : un bon exercice pour corriger `TAILLE_TAG_CM`.

Limites : une seule caméra (le changement A / B ne fait rien), pas de « Camera Stream », et `setLensIntrinsics` est ignoré.

### Un programme Blocks dans le simulateur

Le simulateur fait rouler du Java. Un programme Blocks y passe par sa traduction en Java :

1. Dans l'éditeur Blocks (celui du robot ou l'éditeur hors ligne, voir [Fichiers Blocks](../../tutoriels/ftc-3-fichiers-blocks.md#coder-en-blocks-à-la-maison-sans-le-robot)) : ouvrir le programme, puis **Download Java**. On obtient un fichier comme `_2469820262027MECANUMMOD.java`. Garder ce nom : c'est celui de la classe.
2. Mettre le fichier dans un dossier, par exemple `~/Documents/blocks-java/`.
3. Lancer le Control Hub simulé avec ce dossier :

```bash
./labo-vr/ftc/code-sim/lancer.sh --code ~/Documents/blocks-java
```

4. Ouvrir le terrain, choisir le programme (il s'appelle « … (Blocks to Java) »), puis INIT et START. Le clavier ou la manette joue la manette 1.

Le robot simulé connaît aussi les noms de la configuration de DeDe (`FRONT LEFT`, `FRONT RIGHT`, `BACK LEFT`, `BACK RIGHT`, `SERVO1`, `imu`, `CAM`) : ses programmes marchent sans les renommer. `SERVO1` ne bouge rien dans le sim.

Essayé le 2026-12-05 avec « 24698 2026-2027 MECANUM MOD » : W avance, D glisse à droite, E tourne, et la télémétrie s'affiche. Un programme qui utilise un bloc absent du simulateur (capteur de couleur, son…) ne compile pas : le message d'erreur dit lequel.

### Manette PS5 (ou PS4) en USB

Brancher la manette, puis appuyer sur un bouton : Chrome la voit comme une manette standard. Elle conduit le robot de la page comme une manette Xbox. Dans le code Java, les noms PlayStation existent aussi, comme dans le SDK : `gamepad1.cross` (= `a`), `circle` (= `b`), `square` (= `x`), `triangle` (= `y`), `options` (= `start`), `share` (= `back`), `touchpad`.

Dans la page : **R2 tire, L2 vise** (aide à la visée), R1 ramasse, ✕ pose, L1 appelle le joueur humain. Voir la section 1.
