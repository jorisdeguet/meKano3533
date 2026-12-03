---
title: "Exemples de code FRC"
parent: "Organisation"
nav_order: 5
---
# Exemples de code FRC

Exemples choisis pour ce dont l'équipe a besoin : **swerve REV MAXSwerve** (Lulu), **conduite « tank »** (HankLeTank), **vision** (Limelight ou webcams : AprilTags, blobs de couleur, aide à la visée et à la navigation) et **préparation du SystemCore de Limelight**.

```bash
./exemples/recuperer.sh
```

Le script télécharge ou met à jour les exemples dans `exemples/externes/`. Ce dossier **n'est pas versionné** (`.gitignore`) : chaque dépôt garde sa licence et son historique d'origine. Pour se servir d'un fichier, on le **copie dans notre projet** en gardant l'en-tête de licence.

## Swerve (mouvement)

| Dossier dans `externes/` | Source | WPILib | Pourquoi |
|---|---|---|---|
| `rev-starterbot-2026-maxswerve` | [REV 2026 StarterBot, branche MaxSwerve](https://github.com/REVrobotics/2026-REV-ION-FRC-StarterBot/tree/MaxSwerve) | 2026 | **Le plus proche de Lulu** : MAXSwerve, Pigeon, intake et shooter. Le code de Lulu en 2026 en dérive. ⚠️ Les moteurs de propulsion y sont des `SparkMax` (NEO). Sur Lulu, ce sont des **`SparkFlex`** (Vortex) : il faut adapter `MAXSwerveModule.java` et `Configs.java`. |
| `rev-maxswerve-template` | [REV MAXSwerve Java Template](https://github.com/REVrobotics/MAXSwerve-Java-Template) | 2026 | Le swerve seul, sans mécanisme : le meilleur point de départ pour un **robot 2 ou 3**. |
| `yagsl-example` | [YAGSL Example](https://github.com/BroncBotz3481/YAGSL-Example) | 2025 (branche `2027` disponible) | Bibliothèque swerve configurée par des fichiers JSON : on change de matériel (Flex, MAX, Kraken…) sans toucher au code. A une branche 2027, utile pour le SystemCore. |

Autres références à lire en ligne, sans les télécharger :
- [WPILib SwerveBot et SwerveDrivePoseEstimator](https://docs.wpilib.org/en/stable/docs/software/examples-tutorials/wpilib-examples.html) : les exemples officiels, aussi créables depuis VS Code avec *WPILib: Create a new project → Example*.
- [Doc REV : programmer le MAXSwerve](https://docs.revrobotics.com/ion-build-system/motion/maxswerve/programming-maxswerve).
- [AdvantageKit Spark Swerve Template](https://docs.advantagekit.org/getting-started/template-projects/spark-swerve-template) : configuré avec des Vortex en propulsion et des NEO 550 en orientation, **comme Lulu**. Plus avancé : journalisation et rejeu des matchs.

## Conduite « tank » (HankLeTank)

Dans `wpilib-exemples-2026/wpilibjExamples/src/main/java/edu/wpi/first/wpilibj/examples/` (WPILib **v2026.2.2**, la version de nos roboRIO) :

| Dossier | Pourquoi |
|---|---|
| `tankdrive` | Le plus simple : un joystick par côté. Parfait pour un premier essai de HankLeTank. |
| `arcadedrive` | Un seul joystick : avant/arrière et rotation. Plus naturel pour un pilote débutant. |
| `differentialdrivebot` | Conduite en vitesse (m/s) avec encodeurs et PID : l'étape suivante. |
| `differentialdriveposeestimator` | Position sur le terrain d'un robot « tank », corrigée par la vision. |

⚠️ La branche `main` de WPILib est déjà la version 2027 (paquets `org.wpilib`) : ne pas la mélanger avec notre code 2026.

## Vision avec des webcams (PhotonVision ou roboRIO)

| Dossier | Source | Pourquoi |
|---|---|---|
| `photonvision-exemples/photonlib-java-examples/aimattarget` | [PhotonVision](https://github.com/PhotonVision/photonvision) | **Aide à la visée** : le pilote garde une touche enfoncée, le robot tourne vers l'AprilTag. |
| `…/aimandrange` | idem | Viser **et** se mettre à la bonne distance. |
| `…/poseest` | idem | **Navigation** : position sur le terrain à partir des AprilTags, avec simulation. Montre comment déclarer plusieurs caméras. |
| `wpilib-exemples-2026/…/apriltagsvision` | WPILib | Détection d'AprilTags **directement sur le roboRIO** avec une webcam USB. Lent, mais sans aucun matériel en plus. |
| `wpilib-exemples-2026/…/intermediatevision` | WPILib | Traitement OpenCV sur le roboRIO (dessin sur l'image) : base pour un **blob de couleur** fait maison. |
| `wpilib-exemples-2026/…/quickvision` | WPILib | Une ligne de code : envoyer une webcam USB au Driver Station. |

Les blobs de couleur se font sans code dans PhotonVision (pipeline « Colored Shape ») ou dans la Limelight (pipeline couleur) : on règle la teinte, puis le code lit la cible comme pour un AprilTag. Voir aussi la [note caméra](../vision/camera-driver-station.md).

## Vision (Limelight)

| Dossier | Source | Pourquoi |
|---|---|---|
| `limelight-lib-java` | [limelightlib-wpijava](https://github.com/LimelightVision/limelightlib-wpijava) | **`LimelightHelpers.java`** : le fichier unique à copier dans le projet. Avec plusieurs caméras, chacune a son nom (`limelight-oofcam`, `limelight-avant`…). |
| `limelight-examples` | [limelight-examples](https://github.com/LimelightVision/limelight-examples) | Exemples officiels Java : viser une cible et s'en approcher. Contient aussi des scripts Python « SnapScript » qui tournent sur la caméra. |
| `limelight-megatag2-tuto` | [Roobotics Tutorial_LL](https://github.com/Roobotics-FRC/Tutorial_LL) | Montre comment donner au robot sa **position sur le terrain** grâce aux AprilTags (MegaTag2) : on donne le cap du Pigeon à la Limelight, puis on lit la pose. WPILib 2025 : à mettre à jour. |

Nos propres primitives (couleur des balles, AprilTags 36h11, angles à la Limelight) sont dans [vision/](../vision/README.md) : elles servent à **comprendre et prototyper** sur Mac avant de régler la caméra.

## SystemCore de Limelight (2027)

| Dossier | Source | Pourquoi |
|---|---|---|
| `systemcore-testing` | [wpilibsuite/SystemcoreTesting](https://github.com/wpilibsuite/SystemcoreTesting) | Le dépôt des tests alpha et bêta. On y trouve la fiche technique, le câblage, l'état de chaque bibliothèque (`REV.md`, `CTR-Phoenix.md`, `LimelightVision.md`, `PathPlannerLib.md`…) et des projets de test. ⚠️ Logiciel alpha, **incompatible avec le roboRIO**. |

Pour la documentation 2027 : [docs.wpilib.org (version 2027)](https://docs.wpilib.org/en/2027/docs/software/systemcore-info/systemcore-introduction.html).

## Par où commencer, selon le profil

- **Nouveau codeur** : créer l'exemple WPILib *SwerveBot* dans VS Code et le lire, puis lire `rev-maxswerve-template`.
- **Codeur Lulu** : comparer `rev-starterbot-2026-maxswerve` au programme de test [`robots/lulu/test-moteurs`](../robots/lulu/test-moteurs/README.md), puis passer la propulsion en `SparkFlex`.
- **HankLeTank** : `tankdrive`, puis `arcadedrive`, puis `differentialdrivebot`.
- **Vision avec webcams** : `quickvision` (voir l'image), puis `aimattarget` (viser), puis `poseest` (se situer).
- **Vision Limelight** : `limelight-lib-java`, puis `limelight-examples` (viser), puis `limelight-megatag2-tuto` (position sur le terrain).
- **Préparer 2027** : `systemcore-testing/README.md`, puis les fiches `REV.md` et `LimelightVision.md`.
