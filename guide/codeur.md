---
title: "Guide codeur"
parent: "Guides"
nav_order: 3
---
# Guide codeur

[← Accueil](../index.md)

{: .astuce }
Avant tout : [Le code des robots](../notions/code-des-robots.md) montre ce qui se ressemble entre FTC (Blocks, Java), le roboRIO et le SystemCore. Puis [La boucle du robot](../notions/boucle-robot.md) et les [connexions](../notions/connexions.md).

## 1. Installer et apprendre le cycle

Le **[workflow](../WORKFLOW.md)** décrit tout le cycle, avec une colonne Windows et une colonne Mac : installer, cloner, créer une branche, coder, compiler, déployer, tester, committer, puis faire une pull request.

- Sous **Windows**, c'est le chemin normal : WPILib, VS Code et le Driver Station officiel.
- Sous **Mac**, ça marche avec des détours : OpenDS et deux permissions macOS. Voir le [manuel Mac](../robots/lulu/test-moteurs/MANUEL_MAC.md).

## 2. Premier programme : le test moteurs

Le plus simple pour commencer : [`robots/lulu/test-moteurs`](../robots/lulu/test-moteurs/README.md). Environ 100 lignes, **un bouton = un moteur**.
- On y voit comment créer un `SparkFlex` et un `SparkMax`, régler une limite de courant et lire la manette.
- On y voit aussi comment publier des valeurs dans `SmartDashboard`.
- Exercice : ajouter le contrôle de la vitesse par la gâchette au lieu d'une vitesse fixe.

## 3. Le swerve

- Les exemples sont dans [exemples/](../exemples/README.md#swerve-mouvement). Le plus proche de Lulu est `rev-starterbot-2026-maxswerve`.
- ⚠️ Sur Lulu, la propulsion (CAN 1 à 4) utilise des **`SparkFlex`** (moteurs Vortex), pas des `SparkMax`.
- Les IDs CAN, les offsets des modules et les rapports de réduction sont dans l'[inventaire](../robots/lulu/inventaire.md#bus-can).

## Vision

- **Prototyper sur l'ordinateur** : [vision/](../vision/README.md) (Python et OpenCV) détecte les balles par leur couleur, ainsi que les AprilTags 36h11.
- **Sur le robot** : `LimelightHelpers.java` sert à viser, et MegaTag2 à connaître la position du robot. Voir les [exemples vision](../exemples/README.md#vision-limelight).
- **Voir la caméra dans le Driver Station, ou utiliser plusieurs webcams** : [note caméra](../vision/camera-driver-station.md) (débit, PhotonVision, plan d'essai).
- ⚠️ La caméra de Lulu s'appelle `limelight-oofcam`, mais le code 2026 lit `limelight`. Il faut aligner les deux.

## HankLeTank, le robot « tank »

- Commencer par les exemples WPILib `tankdrive` et `arcadedrive`, voir [exemples](../exemples/README.md#conduite--tank--hankletank).
- Matériel et IDs CAN supposés : [inventaire de HankLeTank](../robots/hankletank/inventaire.md).

## 4. Tester sans se faire mal

- Toujours commencer à **10 %** de puissance, robot sur cales.
- Pour voir ce que le robot reçoit (activation, boutons, moteurs) : Shuffleboard, AdvantageScope, ou `outils/suivre_test_moteurs.py`. Voir le [manuel Mac §4](../robots/lulu/test-moteurs/MANUEL_MAC.md#4-voir-ce-que-reçoit-le-robot-facultatif).

## 5. Préparer 2027 : le SystemCore de Limelight

- La doc WPILib 2027 : [introduction au Systemcore](https://docs.wpilib.org/en/2027/docs/software/systemcore-info/systemcore-introduction.html).
- L'état de compatibilité des bibliothèques (REV, CTRE, Limelight, PathPlanner) : `exemples/externes/systemcore-testing/`, voir [exemples](../exemples/README.md#systemcore-de-limelight-2027).
