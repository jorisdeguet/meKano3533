---
title: "Code FTC du dépôt"
parent: "Tutoriels FTC"
nav_order: 10
---
# FTC : code et diagnostic sur le REV Control Hub

_Le code de ce dossier est pour le **vrai** Control Hub (SDK FTC, Java 8). Pour l'essayer sans robot, il y a le [simulateur FTC](../labo-vr/ftc/README.md)._

{: .astuce }
Pour débuter, suivre plutôt les tutoriels : [1. Premier programme](../tutoriels/ftc-1-premier-programme.md), [2. Caméra et AprilTag](../tutoriels/ftc-2-camera-apriltag.md), [3. Les fichiers Blocks](../tutoriels/ftc-3-fichiers-blocks.md). Cette page est la référence du code.

| Fichier | Rôle | Essayé dans le simulateur ? |
|---|---|---|
| `teamcode/VideoCameras.java` | Le plus simple : la vidéo d'une ou deux webcams USB (A / B), et X pour une photo | Non (pas de caméra simulée) |
| `teamcode/DiagnosticCameras.java` | Une ou deux webcams USB, détection des AprilTags, distance et angle de chaque tag | Non (pas de caméra simulée) |
| `blocks/DiagnosticCameras.blk` | Le même diagnostic d'AprilTags, en **Blocks** | Non |
| `teamcode/ConduiteBlocks.java` | Les modes de conduite sous forme de blocs, pour un programme **Blocks** | Non (Blocks n'existe que sur le Control Hub) |
| `../labo-vr/ftc/code-sim/src/org/firstinspires/ftc/teamcode/ModesConduite.java` | Les calculs des modes de conduite : tank, arcade (1 ou 2 sticks), mecanum relatif au robot ou au terrain | ✅ 2026-12-03 |
| `../labo-vr/ftc/code-sim/src/org/firstinspires/ftc/teamcode/TeleOpModesConduite.java` | Téléop qui change de mode avec la croix gauche / droite | ✅ 2026-12-03 |
| `../labo-vr/ftc/code-sim/src/org/firstinspires/ftc/teamcode/CinematiqueSwerve.java` | Les calculs d'une conduite swerve (angle et vitesse de chaque module) | Calculs vérifiés, pas de swerve dans le simulateur |

Les trois derniers fichiers restent dans le simulateur pour qu'on puisse les essayer. On les recopie tels quels sur le robot.

`VideoCameras.java` et `DiagnosticCameras.java` compilent sur le SDK 12.0 (DeDe, 2026-12-03), et `DiagnosticCameras` a détecté 4 tags. `ConduiteBlocks.java` n'a **pas encore été compilé**.

## Le matériel REV des équipes FTC

D'après les pages de REV, lues le 2026-12-03.

| | **Control Hub** ([REV-31-1595](https://www.revrobotics.com/rev-31-1595/)) | **Driver Hub** ([REV-31-1596](https://www.revrobotics.com/rev-31-1596/)) |
|---|---|---|
| Rôle | Le **contrôleur du robot**, posé sur le robot (comme le roboRIO en FRC). Fait tourner les OpModes | Le **poste de pilotage** (comme le Driver Station en FRC) : on y choisit l'OpMode, INIT et START, et on y lit la télémétrie |
| Système | Android, application Robot Controller (v5.0 ou plus) | Android, application Driver Station. Écran tactile de 5 po (800 × 480) |
| Programmation | Blocks, OnBot Java, Java (Android Studio) | — |
| Ports | 4 moteurs à courant continu avec encodeur, 6 servos, 8 entrées-sorties numériques, 4 entrées analogiques, 4 bus I2C, 2 RS485 (pour un Expansion Hub, REV-31-1153) | **3 USB-A pour les manettes**, 1 USB-C (recharge et mise à jour) |
| Capteur intégré | IMU à 6 axes | — |
| Wi-Fi | Crée le réseau du robot (adresse `192.168.43.1`) | Bi-bande 2,4 et 5 GHz, se connecte au Control Hub |
| Alimentation | Batterie 12 V du robot (câble XT30) | Batterie Li-ion 5040 mAh amovible (rechange : REV-31-1876) |
| Prix sur la page | 375 $ US | 275 $ US |

- **Les manettes** se branchent sur le Driver Hub, pas sur le Control Hub. Il accepte beaucoup de manettes USB du commerce.
- **Les webcams** se branchent sur le Control Hub. La page de REV ne donne pas le nombre de ports USB : à vérifier sur la boîte.
- **Mises à jour** : avec le **REV Hardware Client 2**, vérifié le 2026-12-03 sur [docs.revrobotics.com](https://docs.revrobotics.com/rev-hardware-client-2/rhc2/overview).
  - Ce logiciel s'installe et tourne **sur Mac** (macOS 15 ou plus), sur Windows et sur Linux. Il n'y a pas de version web.
  - Il met à jour le Control Hub (système, firmware, application Robot Controller) et le Driver Hub (système, application Driver Station).
  - L'ancien REV Hardware Client (version 1) est pour Windows seulement et n'est plus maintenu.
  - Pour le firmware du Control Hub, l'application Robot Controller doit d'abord être en version 5.5 ou plus. Après la mise à jour, il faut éteindre et rallumer le hub.
  - On peut aussi mettre à jour le système du Control Hub depuis le navigateur : <http://192.168.43.1:8080> → **Manage**.
  - **Installé sur le Mac le 2026-12-03** : version 1.5.0 (Apple Silicon), dans Applications, signée et notarisée par REV Robotics LLC. Téléchargement : <https://rhc2.revrobotics.com/download/download.html>.
  - REV propose des « offline firmware packs » (version 1.4.4 et plus) : les télécharger à la maison, pour mettre à jour sans Internet au labo.

## 1. Se brancher au Control Hub avec le Mac

Le Control Hub crée son propre Wi-Fi (nom `FTC-…` ou celui choisi par l'équipe ; mot de passe sur l'étiquette ou dans le Driver Hub : ⋮ → Program & Manage). Pas besoin d'Internet.

1. Allumer le robot. Sur le Mac, se connecter au Wi-Fi du Control Hub. (Le Mac quitte alors le routeur du labo : le casque perd le simulateur pendant ce temps.)
2. Ouvrir <http://192.168.43.1:8080> : c'est la **Robot Controller Console**.
   - **OnBot Java** : écrire ou coller du Java, puis compiler (la clé à molette). Aucune installation.
   - **Blocks** : les programmes en blocs.
   - **Manage** : version du logiciel, nom et mot de passe du Wi-Fi, journaux (`robotControllerLog.txt`) pour les erreurs.
3. Le Driver Hub reste connecté en même temps : c'est lui qui lance les OpModes (INIT, START), avec la manette.
4. Facultatif : `adb connect 192.168.43.1:5555` (le `adb` du Mac est déjà installé), puis `adb logcat` pour voir les erreurs en direct.

Si le code d'une équipe est dans un projet Android Studio, y recopier les fichiers dans `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/`. On peut aussi les coller dans OnBot Java. ⚠️ OnBot Java et Android Studio ne se mélangent pas bien : un déploiement depuis Android Studio peut remplacer le code d'OnBot Java. On choisit l'un ou l'autre.

## 2. Les modes de conduite

`TeleOpModesConduite` ne se sert que des 4 moteurs des roues et de l'IMU. Il marche donc sur un robot mecanum comme [DeDe](../robots/dede/index.md) sans toucher au reste.

1. Changer les 4 noms en haut du fichier pour ceux de la configuration du robot (Driver Hub → Configure Robot). Recopier aussi `ModesConduite.java`.
2. Premier essai **robot sur cales**, `PUISSANCE_MAX = 0.3`. Pousser le stick gauche vers le haut : les 4 roues doivent tourner vers l'avant. Sinon, changer les `REVERSE`.
3. Croix gauche / droite pour changer de mode ; le mode et son aide s'affichent sur le Driver Hub.

| Mode | Sticks | Pour quel robot |
|---|---|---|
| Tank | Gauche = roues de gauche, droit = roues de droite | Tous |
| Arcade 1 stick | Gauche : avancer et tourner | Tous |
| Arcade 2 sticks | Gauche avance, droit tourne | Tous |
| Mecanum robot | Gauche avance et glisse, droit tourne | Mecanum |
| Mecanum terrain | Pareil, mais « haut » = loin du pilote quel que soit l'angle du robot (Y remet l'angle à zéro) | Mecanum avec IMU |

**En Blocks** : compiler `ModesConduite.java` et `ConduiteBlocks.java` dans OnBot Java. Les blocs « initialiser », « conduire(mode, bride) » et « modeSuivant » apparaissent alors dans Blocks, catégorie *Java Classes* (ce sont des « myBlocks » : [doc FTC](https://ftc-docs.firstinspires.org/programming_resources/shared/myblocks/simple_example/simple-example.html)).

**Swerve** : c'est un autre robot, pas un mode de conduite. Chaque module a un moteur de roue et un servo pour l'orienter, avec un encodeur absolu. `CinematiqueSwerve.java` donne l'angle et la vitesse de chaque module. Il reste à écrire la lecture des encodeurs et la commande des servos, selon le matériel choisi.

## 3. Webcams et AprilTags

**Guide pas à pas avec copies d'écran du Driver Hub** : [tutoriel FTC 2](../tutoriels/ftc-2-camera-apriltag.md).

**Juste voir la vidéo** : `VideoCameras.java` (ajouté le 2026-12-03). Le coller dans OnBot Java, compiler, le choisir sur le Driver Hub, **INIT**, puis ⋮ → **Camera Stream**. A / B change de webcam, X prend une photo (`/sdcard/VisionPortal-photo1.png` sur le Control Hub, à récupérer avec `adb pull`).

**D'abord les exemples de FIRST**, qui sont déjà sur le Control Hub : dans OnBot Java (*New File* → choisir un *sample*) ou dans Blocks (*Create New OpMode* → *Sample*).
- `ConceptAprilTagEasy` : une webcam, le plus simple ;
- `ConceptAprilTagSwitchableCameras` : deux webcams.

**Ensuite `DiagnosticCameras`**, qui ajoute nos tags imprimés à leur taille :

1. Brancher les webcams sur les ports USB du Control Hub (sans doute un USB 2.0 et un USB 3.0, à vérifier sur la boîte).
2. Driver Hub → Configure Robot → la configuration active → **Scan**. Les webcams apparaissent : les nommer `Webcam 1` et `Webcam 2`, puis sauvegarder.
3. **Mesurer à la règle** le côté du carré noir d'un tag imprimé (bord extérieur), et le mettre dans `TAILLE_TAG_CM`. La distance calculée en dépend.
4. Coller `DiagnosticCameras.java` dans OnBot Java, compiler, puis le choisir sur le Driver Hub et faire **INIT** (pas besoin de START, et aucun moteur n'est utilisé).
5. Image en direct : sur le Driver Hub, pendant INIT, ⋮ → **Camera Stream**. Toucher l'image pour la rafraîchir. Les tags reconnus sont encadrés.
6. A / B pour passer d'une webcam à l'autre.

À vérifier et à noter :
- `Caméra … (STREAMING)` : la webcam marche ;
- les images par seconde ;
- l'ID de chaque tag montré à la caméra ;
- **la distance** : poser un tag à 50 cm puis à 100 cm (au ruban à mesurer), face à la caméra, et comparer avec la distance affichée.

Si la distance est fausse alors que la taille est bonne, la webcam n'a sans doute pas de calibration connue du SDK. Les Logitech C270 et C920 en ont une ; pour une autre, le journal le signale. Les numéros des tags restent justes, seule la distance est fausse.

Les tags FRC et FTC sont de la même famille (36h11) : les tags imprimés pour le terrain FRC marchent aussi.

**Voir l'écran du Control Hub sur le Mac** (facultatif) : `scrcpy` montre l'application du Control Hub, avec l'image de la caméra. Installé sur le Mac le 2026-12-03 (`brew install scrcpy`, version 5.0.1 ; il utilise le `adb` déjà présent). Sur le Wi-Fi du Control Hub : `adb connect 192.168.43.1:5555` puis `scrcpy`.

## 4. Sur DeDe

Ce qu'on a trouvé et changé sur le Control Hub de DeDe le 2026-12-03 est sur [la page de DeDe](../robots/dede/index.md).
