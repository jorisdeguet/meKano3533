---
title: "Inventaire de Lulu"
parent: "Lulu"
grand_parent: "Robots"
nav_order: 1
---
# Inventaire matériel — Lulu (équipe 3533)

_Relevé le 2026-11-28 à l'atelier, à partir du roboRIO (Ethernet) et du code déployé `MAXSwerve-Java-Code 2026.jar`.
Rien n'a été actionné : les numéros CAN viennent du code, pas d'un scan du bus._

## Contrôleur et réseau

| Élément | Détail |
|---|---|
| Contrôleur | NI **roboRIO**, nom `roboRIO-3533-FRC`, MAC `00:80:2f:24:2b:d1` |
| Image | `FRC_roboRIO_2026_v1.2` (noyau 4.14.146-rt67) |
| Adresse roboRIO | `10.35.33.2`, ou `roborio-3533-frc.local` |
| Radio | `10.35.33.1`, MAC `ac:86:74:ba:01:95` (modèle à confirmer) |
| Limelight | Nom **`limelight-oofcam`**, en **DHCP à `10.35.33.52`** (et non `.11`). Elle s'est connectée à NetworkTables au démarrage, puis a été perdue (« connection timed out »). Elle ne répond plus. |
| Mémoire | 244 Mo, dont environ 45 Mo libres |
| Disque | **99 % plein, 4,8 Mo libres** ⚠️ |
| Services ouverts | SSH 22, web 80, NetworkTables 1735 (NT3) et 5810 (NT4), Phoenix diag 1250 |

## ⚠️ Lien réseau radio ↔ roboRIO défectueux

Mesuré le 2026-11-28 avec un ping de 1400 octets, 40 paquets par test :

| Trajet | Perte |
|---|---:|
| Mac → radio | 2,5 % |
| Mac → roboRIO, petits paquets (56 o) | 0 % |
| Mac → roboRIO, gros paquets (1400 o) | **62,5 %** |

✅ **Réglé le 2026-11-28 en changeant le câble radio ↔ roboRIO.** Après le remplacement : 0 % de perte à 56, 1400 et 1472 octets, et le `.jar` de 7,9 Mo se copie en 1 s.

Le problème venait donc **du lien entre la radio et le roboRIO** : câble, connecteur, port du switch ou port Ethernet du roboRIO. C'est sans doute aussi la cause des copies de fichiers qui bloquent, des déconnexions NetworkTables et peut-être de la Limelight perdue. **À réparer avant un match**, car c'est un risque de perte de communication sur le terrain.

## Bus CAN

**Vérifié le 2026-11-28 avec le programme de test** (`test-moteurs/`), robot désactivé. Les **8 contrôleurs des roues répondent**, tous en firmware v25.0.4, avec une tension bus d'environ 12,5 V, une température de 24 à 29 °C et aucun défaut. Déclarés en `SparkFlex`, les IDs 1 à 4 ne déclenchent plus d'alerte : ce sont bien des SPARK Flex. Le firmware date de 2025 : vérifier s'il existe une version 2026 avec REV Hardware Client.

Le roboRIO a aussi été nettoyé : les logs de mars ont été copiés dans `logs_robot/` puis supprimés, avec les 2 vieux `.jar`. Le disque est passé de 99 % à 72 % d'occupation (108 Mo libres).

**Lien réseau :** le 2026-11-28, après changement de câble, échange des ports de la radio, puis retour à 0 % de perte. Soupçon de connecteur mal enfoncé ou de contact fatigué sur un port de la radio : à surveiller.

| CAN ID | Contrôleur | Moteur (supposé) | Sous-système | Rôle |
|---:|---|---|---|---|
| 1 | **SPARK Flex** ✅ | NEO Vortex | Swerve | Propulsion arrière gauche |
| 2 | **SPARK Flex** ✅ | NEO Vortex | Swerve | Propulsion arrière droite |
| 3 | **SPARK Flex** ✅ | NEO Vortex | Swerve | Propulsion avant droite |
| 4 | **SPARK Flex** ✅ | NEO Vortex | Swerve | Propulsion avant gauche |
| 5 | SPARK MAX ✅ | NEO 550 | Swerve | Orientation arrière gauche |
| 6 | SPARK MAX ✅ | NEO 550 | Swerve | Orientation arrière droite |
| 7 | SPARK MAX ✅ | NEO 550 | Swerve | Orientation avant droite |
| 8 | SPARK MAX ✅ | NEO 550 | Swerve | Orientation avant gauche |
| 10 | — | — | Swerve | **Pigeon 2.0** (gyro CTRE, Phoenix 6) |
| 20 | **SPARK Flex ?** ⚠️ | Vortex ? | Intake | Déploiement du bras (limite 40 A) |
| 21 | **SPARK Flex ?** ⚠️ | Vortex ? | Intake | Rouleaux (limite 40 A) |
| 30 | SPARK MAX | brushless | Tir | Convoyeur (inversé, limite 40 A) |
| 31 | **SPARK Flex ?** ⚠️ | Vortex ? | Tir | Indexeur (limite 35 A) |
| 32 | **SPARK Flex ?** ⚠️ | Vortex ? | Tir | Lanceur / shooter (limite 40 A) |

⚠️ **Écart entre le code et le matériel** : au démarrage, REVLib signale que les IDs **1, 2, 3, 4, 20, 21, 31 et 32** ne sont **pas des SPARK MAX** (« CANSparkMax object created for CAN ID x, which is not a SPARK MAX »). Ce sont très probablement des **SPARK Flex** avec des moteurs Vortex, alors que le code les déclare en `SparkMax`. Il faut le confirmer avec REV Hardware Client, puis passer ces moteurs en `SparkFlex` dans le code.
Seuls 5, 6, 7, 8 (orientation swerve) et 30 (convoyeur) sont acceptés comme SPARK MAX.

**Lecture NetworkTables** (robot désactivé, rien n'a bougé) :

| CAN | Valeurs publiées | Interprétation |
|---|---|---|
| 20, 21 (intake), 31 (indexeur), 32 (shooter) | Toutes identiques et absurdes : courant −3,28e-6 A, sortie −7,3e-12, **température 219 °C**, position 2,5e-43 | ❌ **Aucune donnée réelle.** Ces contrôleurs ne répondent probablement pas. Ce sont les mêmes IDs que ceux marqués « pas un SPARK MAX ». |
| 30 (convoyeur) | 0,0 partout, propre | ✅ Probablement présent |
| 1–8 (swerve) | Pas de télémétrie par moteur. L'odométrie bouge à peine (X −0,001 m). | ❓ Impossible à confirmer sans scan REV |
| DIO 0 et 1 (fins de course) | Les deux à « faux » | ❓ Bras entre les deux fins de course, ou capteurs débranchés |

**Pigeon 2 (CAN 10) confirmé sur le bus** par Phoenix : « Pigeon 2 vers. S », firmware 26.1.0.0 (Phoenix 6), matériel 2.2, fabriqué en juin 2023.

Au total, selon le code : 13 contrôleurs REV et 1 Pigeon 2. Les modules swerve sont des REV MAXSwerve : pignon 13 dents, roues de 3", rapport 5,08:1, encodeur absolu branché sur le SPARK d'orientation.

Les offsets angulaires des modules, en radians : AvG −4,241, AvD −4,185, ArG −5,271, ArD −5,937.

## Capteurs

| Port | Type | Rôle |
|---|---|---|
| DIO 0 | Fin de course (inversé) | Intake rangé |
| DIO 1 | Fin de course (inversé) | Intake déployé |
| CAN 10 | Pigeon 2 | Cap du robot |
| Ethernet | Limelight `limelight-oofcam` (le code lit la table NT `limelight`, voir plus bas) | Lit `tv`, `tx`, `ty`, `ta`, `tid` et le pipeline. Sert à l'alignement et au tir automatique. |

## Manette pilote (port 0, Xbox / Logitech F310 en mode X)

| Commande | Action (lue dans le code compilé, **à confirmer**) |
|---|---|
| Joysticks | Conduite swerve, deadband 0,08, vitesse ×0,3 |
| Back | Remise à zéro du cap |
| Start | Roues en X (frein) |
| X (maintenu) | Rouleaux de l'intake |
| Y | Déployer l'intake |
| A (maintenu / relâché) | Action combinée intake + convoyeur |
| B (maintenu / relâché) | Action combinée intake + convoyeur |
| Clic joystick gauche | Ranger l'intake |
| Bumper droit (maintenu) | Tir pleine puissance (`ShootMaxCommand`) |

## Autonome (PathPlanner)

- Sélecteur « Auto Chooser » : `Do Nothing` ou `Auto Path_P1`
- Trajectoires : `Start_to_BallZone`, `BallZone_to_Shoot`, `Shoot_to_Shoot`

## Fichiers sur le roboRIO (`/home/lvuser`)

| Fichier | État |
|---|---|
| `MAXSwerve-Java-Code 2026.jar` (11 avril 2026) | **Programme actif** |
| `MAXSwerve-Java-Template.jar` | Ancien, peut être supprimé |
| `FRC2026A-Imported.jar` | Ancien, peut être supprimé |
| `logs/` (119 dossiers) | À nettoyer pour libérer de l'espace |

## À vérifier

- [ ] **Il manque un port Ethernet** sur le switch du robot : la Limelight et un portable ne peuvent pas être branchés en même temps. Il faut un switch avec plus de ports. Ensuite, rebrancher la Limelight et vérifier `http://10.35.33.52:5801`.
- [ ] ⚠️ Le code lit la table NT **`limelight`**, mais la caméra s'appelle **`limelight-oofcam`**. La vision ne recevra rien tant que l'un des deux n'est pas changé. Soit on renomme la caméra en `limelight` dans son interface, soit on met `limelight-oofcam` dans `VisionSubsystem`.
- [ ] Mettre une IP fixe à la Limelight (`10.35.33.11`) pour éviter le DHCP en match.
- [ ] Confirmer le type des contrôleurs 1–4, 20, 21, 31, 32 (SPARK Flex ?) et corriger le code.
- [ ] Faire un vrai scan CAN, robot sur cales, avec REV Hardware Client (USB sur un SPARK) ou Phoenix Tuner X. Il faut confirmer que les 14 appareils sont présents et que leur firmware est à jour.
- [ ] Libérer de l'espace disque sur le roboRIO.
- [ ] Noter le modèle de la radio.
