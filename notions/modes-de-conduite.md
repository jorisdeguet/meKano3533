---
title: Châssis et modes de conduite
parent: Notions de base
nav_order: 2
---

# Châssis et modes de conduite

Deux choses différentes, qu'on mélange souvent :
- **le châssis** : la mécanique, c'est-à-dire les roues et la façon dont elles sont montées. Il décide de ce que le robot **peut** faire ;
- **le mode de conduite** : la façon dont les sticks de la manette deviennent des puissances de moteurs. C'est **du code**, on le change en une ligne.

Un châssis capable de tout (mecanum, swerve) peut être piloté dans un mode simple (tank, arcade). L'inverse est impossible : aucun code ne fait glisser de côté un robot à roues fixes.

## Les châssis : ce que chacun peut faire

| Châssis | Roues | Avancer, reculer | Tourner sur place | **Glisser de côté** | Avancer de côté **en tournant** | Pousser, tenir sa place | Nos robots |
|---|---|:-:|:-:|:-:|:-:|---|---|
| **Roues fixes** (« tank », différentiel) | 4 ou 6 roues ordinaires, ou chenilles | ✅ | ✅ | ❌ | ❌ | ⭐⭐⭐ très fort, dur à pousser de côté | [HankLeTank](../robots/hankletank/index.md) (démonté le 2026-12-03) |
| **Mecanum** | 4 roues à rouleaux à 45° | ✅ | ✅ | ✅ | ✅ | ⭐ facile à pousser, glisse un peu | [DeDe](../robots/dede/index.md) (programmes « MECANUM ») |
| **Omni en X** (X-drive) | 4 roues omni montées en diagonale | ✅ | ✅ | ✅ | ✅ | ⭐ facile à pousser | — |
| **H-drive** | Roues omni + 1 roue au milieu, en travers | ✅ | ✅ | ✅ (plus lent) | ✅ | ⭐⭐ | — |
| **Swerve** (roues orientables) | 4 modules : chacun un moteur de roue et un moteur qui l'oriente | ✅ | ✅ | ✅ | ✅ | ⭐⭐⭐ fort, et rapide dans toutes les directions | [Lulu](../robots/lulu/index.md) |

- **Holonome** veut dire « peut aller dans toutes les directions sans tourner » : mecanum, omni, H-drive et swerve le sont ; les roues fixes, non.
- Le **swerve** fait tout, et bien, mais il est cher et compliqué : 8 moteurs, des encodeurs absolus, et du code pour orienter chaque roue.

## Les modes de conduite (le code)

| Mode | Sticks | Pour qui | Châssis possibles |
|---|---|---|---|
| **Tank** | Stick gauche = côté gauche, stick droit = côté droit | Simple à coder, demande de l'habitude | Tous |
| **Arcade, 1 stick** | Un stick : haut = avancer, côté = tourner | Débutants, jeux vidéo | Tous |
| **Arcade, 2 sticks** (« split arcade ») | Stick gauche avance, stick droit tourne | Le plus courant en compétition pour un châssis fixe | Tous |
| **Relatif au robot** (robot-centric) | Stick gauche avance **et glisse**, stick droit tourne. « Haut » = l'avant du robot | Pilote qui « se met dans » le robot | Holonomes seulement |
| **Relatif au terrain** (field-centric) | Pareil, mais « haut » = loin du pilote, **quel que soit l'angle du robot** (il faut l'IMU ou le gyro) | Le plus facile une fois réglé ; le plus utilisé en mecanum et en swerve | Holonomes seulement |

### Ce que chaque châssis peut utiliser

| Mode ↓ / châssis → | Roues fixes | Mecanum | Omni en X | Swerve |
|---|:-:|:-:|:-:|:-:|
| Tank | ✅ | ✅ | ✅ | ✅ |
| Arcade 1 stick | ✅ | ✅ | ✅ | ✅ |
| Arcade 2 sticks | ✅ | ✅ | ✅ | ✅ |
| Relatif au robot | ❌ | ✅ | ✅ | ✅ |
| Relatif au terrain | ❌ | ✅ (avec IMU) | ✅ (avec IMU) | ✅ (avec gyro) |

## Le code dans ce dépôt

| Fichier | Ce qu'il fait | Programme |
|---|---|---|
| [`ModesConduite.java`](https://github.com/jorisdeguet/meKano3533/blob/main/labo-vr/ftc/code-sim/src/org/firstinspires/ftc/teamcode/ModesConduite.java) | Les calculs des 5 modes (tank, arcade 1 et 2 sticks, mecanum robot et terrain) pour 4 roues. Rien que des calculs : réutilisable partout | FTC |
| [`TeleOpModesConduite.java`](https://github.com/jorisdeguet/meKano3533/blob/main/labo-vr/ftc/code-sim/src/org/firstinspires/ftc/teamcode/TeleOpModesConduite.java) | Un téléop qui **change de mode avec la croix gauche / droite**, bridé à 30 %. Essayé dans le simulateur le 2026-12-03 | FTC |
| [`ConduiteBlocks.java`](https://github.com/jorisdeguet/meKano3533/blob/main/ftc/teamcode/ConduiteBlocks.java) | Les mêmes modes en **blocs** pour Blocks (« myBlocks ») : initialiser, conduire(mode, bride), modeSuivant | FTC |
| [`CinematiqueSwerve.java`](https://github.com/jorisdeguet/meKano3533/blob/main/labo-vr/ftc/code-sim/src/org/firstinspires/ftc/teamcode/CinematiqueSwerve.java) | Les calculs du swerve : angle et vitesse de chaque module, en relatif au robot ou au terrain, et « ne jamais tourner de plus de 90° » | FTC |
| [`labo-vr/robot-sim`](https://github.com/jorisdeguet/meKano3533/tree/main/labo-vr/robot-sim) | Un robot tank WPILib (`DifferentialDrive`) en simulation | FRC |
| [Lulu](../robots/lulu/index.md) | Swerve REV MAXSwerve (WPILib `SwerveDriveKinematics`) | FRC |

En FRC, WPILib a ses propres classes : `DifferentialDrive` (tank et arcade), `MecanumDrive`, et `SwerveDriveKinematics` avec `SwerveModuleState`.

Mode d'emploi de `TeleOpModesConduite` sur un vrai robot : [code FTC](../ftc/README.md#2-les-modes-de-conduite). Pour l'essayer sans robot : le [terrain FTC simulé](../simulateurs/index.md) → OpMode « Téléop : modes de conduite », touches `[` et `]`.

## Les formules, en bref

Avec `avance` (stick vers le haut), `glisse` (stick vers la droite) et `tourne` (rotation vers la droite) :

```text
Tank       : gauche = stick gauche          droite = stick droit
Arcade     : gauche = avance + tourne       droite = avance − tourne
Mecanum    : avant gauche   = avance + glisse + tourne
             avant droit    = avance − glisse − tourne
             arrière gauche = avance − glisse + tourne
             arrière droit  = avance + glisse − tourne
Terrain    : on tourne d'abord (avance, glisse) de −(angle du robot), puis la formule mecanum
```

On divise ensuite par la plus grande valeur si elle dépasse 1, pour garder les proportions.

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Stick vers le haut : le robot recule | `gamepad1.left_stick_y` est **négatif** vers le haut | Inverser : `avance = -gamepad1.left_stick_y` |
| Le robot tourne en rond au lieu d'avancer | Un côté est à l'envers | Mettre les moteurs d'**un** côté en `REVERSE` |
| Mecanum : il ne glisse pas, il tourne ou zigzague | Roues mecanum mal montées (les rouleaux doivent former un **X** vu de dessus) ou moteurs mal nommés | Vérifier le X ; faire tourner chaque roue seule, sur cales |
| Mode terrain : « haut » n'est pas loin du pilote | L'IMU n'a pas été remise à zéro face au terrain | Bouton de remise à zéro (Y dans `TeleOpModesConduite`) avec le robot face au terrain |
| Mode terrain : tout tourne de 90° | Mauvaise orientation du Control Hub déclarée à l'IMU | Corriger `RevHubOrientationOnRobot` (logo et ports USB) |
| Glisser de côté sur un robot à roues fixes | Impossible mécaniquement | Utiliser tank ou arcade |

</details>
