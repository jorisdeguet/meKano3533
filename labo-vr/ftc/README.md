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

Le lanceur du vrai robot sera simple : **capot fixe à 54° et volant à 6,05 m/s**. La page fait pareil : plus de touches pour le capot ni pour la vitesse. On marque en se plaçant à la bonne distance de la ruche rouge, face à elle : **côté public, entre 1,05 et 2,6 m de la bouche** (la bouche regarde le public, section 3).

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

Le 2026-12-05, la ruche a pris la forme du manuel (section 3) et sa bouche regarde maintenant le public. L'autonome glisse de 1,81 m vers la droite, avance de 1,28 m (entre la ruche et la FLOWER du mur du public, qui bloquait le premier trajet), tourne de 90° à gauche avec l'IMU, recule de 0,35 m et tire à environ 1,15 m de la bouche. Relancé de bout en bout dans Chrome le 2026-12-05 : arrivée à (−0,33 ; 1,58), cap 89°, et **la ruche rouge bascule** en 8 secondes.

- **Autonome** : le robot s'arrête à 1 cm du point de tir et tire les 4 POLLEN. La ruche rouge bascule (+20 points), et le 4e POLLEN tombe dans la nouvelle cellule du haut.
- **Téléop** : W avance, D glisse à droite, E tourne à droite (l'IMU donne un lacet négatif), X lance le lanceur, qui se stabilise à la vitesse de `ConfigRobot.TIR_VITESSE_MS` (6,05 m/s depuis le 2026-12-05).
- Le code de l'équipe compile aussi en Java 8 (`javac --release 8`).

## 3. Est-ce qu'on arrive à rentrer du POLLEN dans une ruche ?

Oui. Essais du 2026-12-05 avec le banc d'essai de la page, après la correction de la forme de la ruche.

**La ruche, d'après le manuel (figures 9-9 et 9-10).** Chaque ruche est un bras qui pivote sur la barre du haut, avec une cellule à chaque bout. Au repos, **le bras penche de 30° par rapport à l'horizontale**. Chaque cellule est un tube à section en pentagone, de 12 po de long, entre 9,4 et 21,5 po du pivot. **La bouche est le bout extérieur du tube** : celle de la cellule du haut regarde vers l'extérieur, 30° au-dessus de l'horizontale. Celle du bas regarde vers le sol : elle se vide.

- La ruche rouge a sa cellule du haut **côté public**, la bleue côté opposé. La bouche rouge est à 1,51 m du sol (manuel : de 53,5 à 65,6 po, donc 1,51 m au milieu).
- On tire donc **depuis le côté public, face à la bouche**, pas depuis le mur rouge.
- Corrigé le 2026-12-05 : avant, le bras penchait de 30° par rapport à la **verticale**, et les cellules étaient 15 cm trop près du pivot. Les bouches regardaient presque vers le haut.

**Correction plus ancienne.** Le 2026-11-28, aucun tir n'entrait : la boîte de collision avait un « couvercle » devant la bouche. Devant la bouche ouverte, la balle entre maintenant (`collideHive`).

Robot face à la bouche rouge, côté public. Pour chaque capot, la vitesse qui marque sur la plus grande plage de distances :

| Capot | Vitesse | Distances qui marquent |
|---|---|---|
| 48° | 6,55 m/s | 1,25 à 2,8 m |
| 50° | 6,35 m/s | 1,2 à 2,8 m |
| 52° | 6,2 m/s | 1,1 à 2,75 m |
| **54°** | **6,05 m/s** | **1,05 à 2,6 m** |

À retenir :
- **On a choisi 54° et 6,05 m/s** pour le lanceur fixe : ça marque d'assez près pour un robot contre le mur du public (environ 1,15 m de la bouche).
- **La distance est tolérante** : plus de 1,5 m de plage. Une erreur de 10 cm sur le côté ou de 5° de cap marque encore.
- **3 POLLEN suffisent pour faire basculer** la ruche rouge au départ : la cellule du haut contient déjà 3 NECTAR, et le seuil est un `[GUESS]` du simulateur.

Pour refaire les essais, dans la console du navigateur (F12) :

```js
sim.boucheRuche(sim.hives[0])                                                       // bouche rouge : x −0,32, y 1,51, z 0,40
sim.tirTest({ x: -0.32, z: 1.55, th: -Math.PI / 2, capot: 54, vitesse: 6.05 })      // 'R', 'B' ou null
sim.salve({ x: -0.32, z: 1.55, th: -Math.PI / 2, capot: 54, vitesse: 6.05, n: 4 })  // 4 vrais tirs, visibles
sim.shotRange                                                                       // distances qui marquent avec le lanceur fixe
```

`x` et `z` sont en mètres, avec le centre du terrain à 0, le côté rouge vers les `x` négatifs et le public vers les `z` positifs. `th` est le cap du robot : `−π/2` = tourné vers la ruche, dos au public.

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

L'autocollant est sur la **face du dessous** de chaque cellule (§9.6) : la base plate du pentagone, celle qui longe le bras. Sur la cellule du haut, il regarde vers le bas et vers le public (pour la ruche rouge). Une caméra de robot doit donc viser vers le haut pour le lire. Le bas de l'autocollant va vers le pivot ; l'ordre exact des 4 tags reste à vérifier sur la figure 9-17.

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
